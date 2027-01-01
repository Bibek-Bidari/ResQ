package com.example.resq

import com.example.resq.model.ResqUiStateStore
import com.example.resq.model.SupervisorOfficerVerificationItem
import com.example.resq.model.SupervisorOfficerVerificationModel
import com.example.resq.model.SupervisorSettingsModel
import com.example.resq.repository.DispatchCandidate
import com.example.resq.repository.OFFICER_VERIFICATION_PENDING_MESSAGE
import com.example.resq.repository.OFFICER_VERIFICATION_REJECTED_MESSAGE
import com.example.resq.repository.SupervisorOfficerVerificationRepo
import com.example.resq.repository.SupervisorOfficerVerificationRepoImpl
import com.example.resq.repository.SupervisorSettingsRepo
import com.example.resq.repository.evaluateOfficerVerificationAccess
import com.example.resq.repository.selectNextDispatchCandidate
import com.example.resq.viewmodel.SupervisorOfficerVerificationViewModel
import com.example.resq.viewmodel.SupervisorSettingsViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SupervisorVerificationUnitTest {

    private lateinit var originalVerifications: List<SupervisorOfficerVerificationItem>

    @Before
    fun saveVerificationStore() {
        originalVerifications = ResqUiStateStore.supervisorVerifications.toList()
    }

    @After
    fun restoreVerificationStore() {
        ResqUiStateStore.supervisorVerifications.clear()
        ResqUiStateStore.supervisorVerifications.addAll(originalVerifications)
    }

    @Test
    fun verificationRepoImpl_approveAndRejectLocalApplications_updatesStateStore() {
        val repo = SupervisorOfficerVerificationRepoImpl()

        var approveOk = false
        var approveMsg = ""
        repo.updateOfficerStatus("VER-01", "Approved") { ok, msg ->
            approveOk = ok
            approveMsg = msg
        }
        assertTrue(approveOk)
        assertTrue(approveMsg.contains("Approved for login & dispatch"))
        assertEquals(
            "Approved",
            ResqUiStateStore.supervisorVerifications.first { it.id == "VER-01" }.status
        )

        var rejectOk = false
        var rejectMsg = ""
        repo.updateOfficerStatus("VER-02", "Rejected") { ok, msg ->
            rejectOk = ok
            rejectMsg = msg
        }
        assertTrue(rejectOk)
        assertTrue(rejectMsg.contains("Rejected"))
        assertEquals(
            "Rejected",
            ResqUiStateStore.supervisorVerifications.first { it.id == "VER-02" }.status
        )
    }

    @Test
    fun verificationViewModel_loadsApplicationsAndUpdatesCountsOnApprovalOrRejection() {
        val backingList = mutableListOf(
            SupervisorOfficerVerificationItem(
                id = "APP-1",
                officerName = "SI Priya Rai",
                badgeId = "NP-2708",
                rangeOrStation = "Kathmandu Metropolitan HQ",
                appliedDate = "2026-12-30",
                phone = "+977-9841-662310",
                email = "priya.rai@nepalpolice.gov.np",
                address = "Maharajgunj, Kathmandu",
                status = "Pending"
            ),
            SupervisorOfficerVerificationItem(
                id = "APP-2",
                officerName = "ASI Bikram Magar",
                badgeId = "NP-2614",
                rangeOrStation = "Lalitpur Range",
                appliedDate = "2026-12-30",
                phone = "+977-9849-118204",
                email = "bikram.magar@nepalpolice.gov.np",
                address = "Jawalakhel, Lalitpur",
                status = "Pending"
            ),
            SupervisorOfficerVerificationItem(
                id = "APP-3",
                officerName = "Insp. Ramesh Thapa",
                badgeId = "NP-2041",
                rangeOrStation = "Lazimpat Circle",
                appliedDate = "2026-11-18",
                phone = "+977-9851-334455",
                email = "ramesh.thapa@nepalpolice.gov.np",
                address = "Lazimpat, Kathmandu",
                status = "Approved"
            )
        )

        val fakeRepo = object : SupervisorOfficerVerificationRepo {
            override fun getApplications(
                callback: (Boolean, SupervisorOfficerVerificationModel, String) -> Unit
            ) {
                callback(
                    true,
                    SupervisorOfficerVerificationModel(
                        applications = backingList.toList(),
                        pendingCount = backingList.count { it.status == "Pending" },
                        approvedCount = backingList.count { it.status == "Approved" },
                        rejectedCount = backingList.count { it.status == "Rejected" }
                    ),
                    "Synced"
                )
            }

            override fun updateOfficerStatus(
                applicationId: String,
                newStatus: String,
                callback: (Boolean, String) -> Unit
            ) {
                val idx = backingList.indexOfFirst { it.id == applicationId }
                if (idx < 0) {
                    callback(false, "Application not found")
                    return
                }
                backingList[idx] = backingList[idx].copy(status = newStatus)
                callback(true, "${backingList[idx].officerName} $newStatus")
            }
        }

        val vm = SupervisorOfficerVerificationViewModel(fakeRepo)

        var initialModel: SupervisorOfficerVerificationModel? = null
        vm.getApplications { ok, model, _ ->
            assertTrue(ok)
            initialModel = model
        }
        assertEquals(2, initialModel?.pendingCount)
        assertEquals(1, initialModel?.approvedCount)
        assertEquals(0, initialModel?.rejectedCount)

        vm.updateOfficerStatus("APP-1", "Approved") { ok, _ -> assertTrue(ok) }
        vm.updateOfficerStatus("APP-2", "Rejected") { ok, _ -> assertTrue(ok) }

        var updatedModel: SupervisorOfficerVerificationModel? = null
        vm.getApplications { ok, model, _ ->
            assertTrue(ok)
            updatedModel = model
        }
        assertEquals(0, updatedModel?.pendingCount)
        assertEquals(2, updatedModel?.approvedCount)
        assertEquals(1, updatedModel?.rejectedCount)
    }

    @Test
    fun officerVerificationStatus_governsBothLoginAccessAndAutoDispatchEligibility() {
        val now = 1_750_000_000_000L

        assertEquals(
            OFFICER_VERIFICATION_PENDING_MESSAGE,
            evaluateOfficerVerificationAccess(isVerified = false, verificationStatus = "Pending")
        )
        assertEquals(
            OFFICER_VERIFICATION_REJECTED_MESSAGE,
            evaluateOfficerVerificationAccess(isVerified = false, verificationStatus = "Rejected")
        )
        assertNull(
            evaluateOfficerVerificationAccess(isVerified = true, verificationStatus = "Approved")
        )

        val pendingOfficer = DispatchCandidate(
            uid = "officer-1",
            fullName = "SI Priya Rai",
            badgeId = "NP-2708",
            station = "Kathmandu Metropolitan HQ",
            isVerified = false,
            verificationStatus = "Pending",
            isOnDuty = true,
            isAvailable = true,
            latitude = 27.7154,
            longitude = 85.3123,
            locationUpdatedAtMillis = now - 5_000L
        )
        val deniedResult = selectNextDispatchCandidate(
            incidentLat = 27.7154,
            incidentLng = 85.3123,
            candidates = listOf(pendingOfficer),
            nowMillis = now
        )
        assertNull(deniedResult.selectedCandidate)

        val approvedOfficer = pendingOfficer.copy(isVerified = true, verificationStatus = "Approved")
        val approvedResult = selectNextDispatchCandidate(
            incidentLat = 27.7154,
            incidentLng = 85.3123,
            candidates = listOf(approvedOfficer),
            nowMillis = now
        )
        assertNotNull(approvedResult.selectedCandidate)
        assertEquals("officer-1", approvedResult.selectedCandidate?.uid)
    }

    @Test
    fun supervisorSettingsViewModel_delegatesSettingsProfilePasswordAndSignOut() {
        var currentModel = SupervisorSettingsModel()
        var signedOut = false
        val fakeRepo = object : SupervisorSettingsRepo {
            override fun getSettings(callback: (Boolean, SupervisorSettingsModel, String) -> Unit) {
                callback(true, currentModel, "Loaded")
            }

            override fun updateProfile(fullName: String, phone: String, callback: (Boolean, String) -> Unit) {
                currentModel = currentModel.copy(fullName = fullName, phone = phone)
                callback(true, "Supervisor profile updated")
            }

            override fun updatePassword(
                currentPassword: String,
                newPassword: String,
                callback: (Boolean, String) -> Unit
            ) {
                callback(currentPassword == "oldpass123" && newPassword.length >= 6, "Checked")
            }

            override fun signOut(callback: (Boolean, String) -> Unit) {
                signedOut = true
                callback(true, "Logged out")
            }
        }

        val vm = SupervisorSettingsViewModel(fakeRepo)

        vm.getSettings { ok, model, _ ->
            assertTrue(ok)
            assertEquals("SUP-NP-014", model.supervisorId)
        }
        vm.updateProfile("Bibek Adhikari Updated", "+977-98511-00000") { ok, _ ->
            assertTrue(ok)
        }
        vm.getSettings { ok, model, _ ->
            assertTrue(ok)
            assertEquals("Bibek Adhikari Updated", model.fullName)
            assertEquals("+977-98511-00000", model.phone)
        }
        vm.updatePassword("oldpass123", "newpass123") { ok, _ -> assertTrue(ok) }
        vm.signOut { ok, msg ->
            assertTrue(ok)
            assertEquals("Logged out", msg)
        }
        assertTrue(signedOut)
    }
}
