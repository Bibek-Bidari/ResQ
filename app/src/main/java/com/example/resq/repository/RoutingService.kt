package com.example.resq.repository

import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.Executors
import kotlin.math.ceil

data class RoadRouteResult(
    val success: Boolean,
    val routePoints: List<Pair<Double, Double>> = emptyList(),
    val distanceKm: Double = 0.0,
    val etaMinutes: Int = 0,
    val errorMessage: String = ""
)

object RoutingService {
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    /**
     * Queries public OSRM road-routing service for a real turn-by-turn road polyline.
     * Never substitutes a straight-line fallback when the road route is unavailable.
     */
    fun fetchDrivingRoute(
        originLat: Double,
        originLng: Double,
        destLat: Double,
        destLng: Double,
        callback: (RoadRouteResult) -> Unit
    ) {
        executor.execute {
            val result = try {
                val urlStr = String.format(
                    Locale.US,
                    "https://router.project-osrm.org/route/v1/driving/%.6f,%.6f;%.6f,%.6f?overview=full&geometries=geojson",
                    originLng, originLat, destLng, destLat
                )
                val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 7000
                    readTimeout = 7000
                    setRequestProperty("User-Agent", "ResQ-Android/1.0")
                }
                val code = conn.responseCode
                if (code !in 200..299) {
                    RoadRouteResult(
                        success = false,
                        errorMessage = "Road routing server unavailable (HTTP $code). Use Google Maps fallback."
                    )
                } else {
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    parseOsrmResponse(body)
                }
            } catch (ex: Exception) {
                RoadRouteResult(
                    success = false,
                    errorMessage = "Road route unavailable offline (${ex.localizedMessage ?: "network error"})."
                )
            }
            mainHandler.post { callback(result) }
        }
    }

    internal fun parseOsrmResponse(jsonText: String): RoadRouteResult {
        val root = JSONObject(jsonText)
        if (root.optString("code") != "Ok") {
            return RoadRouteResult(
                success = false,
                errorMessage = "No drivable road route returned by OSRM."
            )
        }
        val routes = root.optJSONArray("routes")
        if (routes == null || routes.length() == 0) {
            return RoadRouteResult(success = false, errorMessage = "No route geometry available.")
        }
        val first = routes.getJSONObject(0)
        val distanceMeters = first.optDouble("distance", 0.0)
        val durationSeconds = first.optDouble("duration", 0.0)
        val coords = first.getJSONObject("geometry").getJSONArray("coordinates")
        val points = ArrayList<Pair<Double, Double>>(coords.length())
        for (i in 0 until coords.length()) {
            val pt = coords.getJSONArray(i)
            val lng = pt.getDouble(0)
            val lat = pt.getDouble(1)
            points.add(lat to lng)
        }
        if (points.size < 2) {
            return RoadRouteResult(success = false, errorMessage = "Insufficient road waypoints returned.")
        }
        return RoadRouteResult(
            success = true,
            routePoints = points,
            distanceKm = distanceMeters / 1000.0,
            etaMinutes = ceil(durationSeconds / 60.0).toInt().coerceAtLeast(1)
        )
    }
}
