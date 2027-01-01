package com.example.resq

import com.example.resq.model.ResqUiStateStore
import com.example.resq.repository.DispatchCandidate
import com.example.resq.repository.SupervisorIncidentMonitorRepoImpl
import com.example.resq.repository.selectNextDispatchCandidate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartDispatchUnitTest {

    @Test
    fun dispatchSelector_excludesUnverifiedOffDutyStaleAndExcludedOfficers_andPicksNearest() {
        val now = 1_750_000_000_000L
        val candidates = listOf(
            DispatchCandidate(
                uid = "unverified-near",
                fullName = "Unverified Officer",
                badgeId = "NP-1001",
                station = "Thamel",
                isVerified = false,
                verificationStatus = "Pending",
                isOnDuty = true,
                isAvailable = true,
                latitude = 27.7155,
                longitude = 85.3125,
                locationUpdatedAtMillis = now - 10_000L
            ),
            DispatchCandidate(
                uid = "offduty-near",
                fullName = "OffDuty Officer",
                badgeId = "NP-1002",
                station = "Thamel",
                isVerified = true,
                verificationStatus = "Approved",
                isOnDuty = false,
                isAvailable = true,
                latitude = 27.7156,
                longitude = 85.3126,
                locationUpdatedAtMillis = now - 10_000L
            ),
            DispatchCandidate(
                uid = "stale-gps",
                fullName = "Stale GPS Officer",
                badgeId = "NP-1003",
                station = "Thamel",
                isVerified = true,
                verificationStatus = "Approved",
                isOnDuty = true,
                isAvailable = true,
                latitude = 27.7152,
                longitude = 85.3121,
                locationUpdatedAtMillis = now - (10 * 60_000L)
            ),
            DispatchCandidate(
                uid = "rejected-previously",
                fullName = "Previously Rejected",
                badgeId = "NP-1004",
                station = "Lainchaur",
                isVerified = true,
                verificationStatus = "Approved",
                isOnDuty = true,
                isAvailable = true,
                latitude = 27.7175,
                longitude = 85.3145,
                locationUpdatedAtMillis = now - 15_000L
            ),
            DispatchCandidate(
                uid = "eligible-far",
                fullName = "Far Verified Officer",
                badgeId = "NP-1005",
                station = "Patan",
                isVerified = true,
                verificationStatus = "Approved",
                isOnDuty = true,
                isAvailable = true,
                latitude = 27.6740,
                longitude = 85.3160,
                locationUpdatedAtMillis = now - 20_000L
            ),
            DispatchCandidate(
                uid = "eligible-best",
                fullName = "SI Bikram Thapa",
                badgeId = "NP-2041",
                station = "Durbar Marg",
                isVerified = true,
                verificationStatus = "Approved",
                isOnDuty = true,
                isAvailable = true,
                latitude = 27.7126,
                longitude = 85.3176,
                locationUpdatedAtMillis = now - 15_000L
            )
        )

        val result = selectNextDispatchCandidate(
            incidentLat = 27.7154,
            incidentLng = 85.3123,
            candidates = candidates,
            excludedOfficerUids = setOf("rejected-previously"),
            nowMillis = now
        )

        assertNotNull(result.selectedCandidate)
        assertEquals("eligible-best", result.selectedCandidate?.uid)
        assertNull(result.escalationReason)
    }

    @Test
    fun dispatchSelector_escalatesWhenNoEligibleVerifiedOfficerRemains() {
        val now = 1_750_000_000_000L
        val result = selectNextDispatchCandidate(
            incidentLat = 27.7154,
            incidentLng = 85.3123,
            candidates = emptyList(),
            nowMillis = now
        )

        assertNull(result.selectedCandidate)
        assertNotNull(result.escalationReason)
    }

    @Test
    fun supervisorMonitor_supportingOfficerPreservesPrimary_andReassignRequiresReason() {
        val repo = SupervisorIncidentMonitorRepoImpl()
        val originalPrimary = ResqUiStateStore.supervisorIncidents.first { it.incidentId == "INC-4821" }.assignedOfficer

        var supportOk = false
        repo.assignSupportingOfficer("INC-4821", "SI Kiran Adhikari", "NP-3102") { ok, _ ->
            supportOk = ok
        }
        assertTrue(supportOk)
        val afterSupport = ResqUiStateStore.supervisorIncidents.first { it.incidentId == "INC-4821" }
        assertEquals(originalPrimary, afterSupport.assignedOfficer)
        assertTrue(afterSupport.supportingOfficers.any { it.contains("SI Kiran Adhikari") })

        var blankReasonOk = true
        repo.reassignPrimaryOfficer("INC-4821", "Insp. Nabin KC", "NP-2299", "") { ok, _ ->
            blankReasonOk = ok
        }
        assertFalse(blankReasonOk)

        var reassignOk = false
        repo.reassignPrimaryOfficer("INC-4821", "Insp. Nabin KC", "NP-2299", "Previous unit delayed") { ok, _ ->
            reassignOk = ok
        }
        assertTrue(reassignOk)
        val afterReassign = ResqUiStateStore.supervisorIncidents.first { it.incidentId == "INC-4821" }
        assertEquals("Insp. Nabin KC", afterReassign.assignedOfficer)
        assertEquals("NP-2299", afterReassign.officerBadge)
    }
}
