package com.example.resq.repository

import android.location.Location
import com.example.resq.model.MapMarkerItem
import com.example.resq.model.MapStateModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlin.math.roundToInt

class MapRepositoryImpl : MapRepository {
    private val dbUrl = "https://resq-4afb2-default-rtdb.firebaseio.com"
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val database: FirebaseDatabase by lazy {
        try {
            FirebaseDatabase.getInstance(dbUrl)
        } catch (_: Exception) {
            FirebaseDatabase.getInstance()
        }
    }
    private val markersRef: DatabaseReference by lazy { database.getReference("map_markers") }
    private var activeMarkersListener: ValueEventListener? = null

    private fun defaultMarkers(): List<MapMarkerItem> = listOf(
        MapMarkerItem(
            id = "p1",
            name = "Kathmandu District Police HQ",
            category = "Police",
            address = "Hanumandhoka, Kathmandu",
            distanceKm = 1.2,
            phone = "100",
            latitude = 27.7050,
            longitude = 85.3080
        ),
        MapMarkerItem(
            id = "p2",
            name = "Lalitpur Police Range HQ",
            category = "Police",
            address = "Jawalakhel, Lalitpur",
            distanceKm = 3.5,
            phone = "100",
            latitude = 27.6740,
            longitude = 85.3160
        ),
        MapMarkerItem(
            id = "p3",
            name = "Durbar Marg Police Station",
            category = "Police",
            address = "Durbar Marg, Kathmandu",
            distanceKm = 0.5,
            phone = "100",
            latitude = 27.7126,
            longitude = 85.3176
        ),
        MapMarkerItem(
            id = "p4",
            name = "Ason Police Booth",
            category = "Police",
            address = "Ason Chowk, Kathmandu",
            distanceKm = 0.8,
            phone = "100",
            latitude = 27.7076,
            longitude = 85.3114
        ),
        MapMarkerItem(
            id = "a1",
            name = "Bir Hospital ALS Unit",
            category = "Ambulance",
            address = "Kantipath, Kathmandu",
            distanceKm = 1.8,
            phone = "102",
            latitude = 27.7065,
            longitude = 85.3140
        ),
        MapMarkerItem(
            id = "a2",
            name = "Red Cross Emergency Ambulance",
            category = "Ambulance",
            address = "Red Cross Marg, Balkhu",
            distanceKm = 2.9,
            phone = "102",
            latitude = 27.6850,
            longitude = 85.2980
        ),
        MapMarkerItem(
            id = "a3",
            name = "Norvic Mobile ICU Unit",
            category = "Ambulance",
            address = "Thapathali, Kathmandu",
            distanceKm = 3.1,
            phone = "102",
            latitude = 27.6910,
            longitude = 85.3210
        ),
        MapMarkerItem(
            id = "h1",
            name = "Bir Hospital",
            category = "Hospital",
            address = "Kantipath, Kathmandu",
            distanceKm = 2.4,
            phone = "01-4221988",
            latitude = 27.7048,
            longitude = 85.3136
        ),
        MapMarkerItem(
            id = "h2",
            name = "Grande City Hospital",
            category = "Hospital",
            address = "Kanti Path, Jamal, Kathmandu",
            distanceKm = 1.4,
            phone = "01-4163500",
            latitude = 27.7109,
            longitude = 85.3156
        ),
        MapMarkerItem(
            id = "h3",
            name = "Kathmandu Model Hospital",
            category = "Hospital",
            address = "Exhibition Road, Kathmandu",
            distanceKm = 2.1,
            phone = "01-4240805",
            latitude = 27.7029,
            longitude = 85.3198
        ),
        MapMarkerItem(
            id = "h4",
            name = "TU Teaching Hospital (TUTH)",
            category = "Hospital",
            address = "Maharajgunj, Kathmandu",
            distanceKm = 3.8,
            phone = "01-4412404",
            latitude = 27.7360,
            longitude = 85.3300
        ),
        MapMarkerItem(
            id = "al1",
            name = "Kanti Path Traffic Alert",
            category = "Alert",
            address = "Kanti Path, Near Rani Pokhari",
            distanceKm = 0.6,
            phone = "103",
            latitude = 27.7091,
            longitude = 85.3149
        )
    )

    override fun getMapData(
        callback: (Boolean, MapStateModel, String) -> Unit,
    ) {
        val fallbackMarkers = defaultMarkers()
        val defaultState = MapStateModel(
            userLocationName = "Durbar Marg, Kathmandu",
            userLatitude = 27.7078,
            userLongitude = 85.3153,
            markers = fallbackMarkers,
            selectedMarkerId = "a1"
        )

        // Emit built-in Kathmandu emergency markers immediately so the Map renders without waiting on network/Firebase.
        callback(true, defaultState, "Map data loaded successfully")

        // Sync live map markers from Firebase RTDB when a user is signed in.
        if (auth.currentUser != null) {
            clearListeners()
            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists() && snapshot.childrenCount > 0) {
                        val firebaseMarkers = snapshot.children.mapNotNull { child ->
                            val item = child.getValue(MapMarkerItem::class.java)
                            if (item != null && item.id.isBlank()) {
                                item.copy(id = child.key.orEmpty())
                            } else {
                                item
                            }
                        }
                        if (firebaseMarkers.isNotEmpty()) {
                            callback(
                                true,
                                defaultState.copy(
                                    markers = firebaseMarkers,
                                    selectedMarkerId = firebaseMarkers.firstOrNull {
                                        it.category.equals("Ambulance", ignoreCase = true)
                                    }?.id ?: firebaseMarkers.first().id
                                ),
                                "Live markers loaded from Firebase"
                            )
                        } else {
                            callback(
                                true,
                                defaultState,
                                "No live Firebase markers found; showing default emergency services"
                            )
                        }
                    } else {
                        callback(
                            true,
                            defaultState,
                            "No live Firebase markers found; showing default emergency services"
                        )
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    callback(true, defaultState, "Using offline markers (${error.message})")
                }
            }
            activeMarkersListener = listener
            markersRef.addValueEventListener(listener)
        }
    }

    override fun clearListeners() {
        activeMarkersListener?.let { listener ->
            markersRef.removeEventListener(listener)
        }
        activeMarkersListener = null
    }

    override fun recalculateMarkerDistances(
        userLat: Double,
        userLng: Double,
        markers: List<MapMarkerItem>,
    ): List<MapMarkerItem> {
        val results = FloatArray(1)
        return markers.map { marker ->
            Location.distanceBetween(userLat, userLng, marker.latitude, marker.longitude, results)
            val km = ((results[0] / 1000.0) * 10.0).roundToInt() / 10.0
            marker.copy(distanceKm = km)
        }
    }
}
