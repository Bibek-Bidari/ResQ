package com.example.resq

import com.example.resq.model.DashboardModel
import com.example.resq.model.PoliceRegistrationModel
import com.example.resq.model.ResqCreateAccountModel
import com.example.resq.model.ResqLoginModel
import com.example.resq.model.ResqUserProfile
import com.example.resq.model.SuperAdminHistoryItem
import com.example.resq.repository.DashboardRepo
import com.example.resq.repository.OFFICER_VERIFICATION_PENDING_MESSAGE
import com.example.resq.repository.OFFICER_VERIFICATION_REJECTED_MESSAGE
import com.example.resq.repository.PoliceRegistrationRepo
import com.example.resq.repository.ResqCreateAccountRepo
import com.example.resq.repository.ResqLoginRepo
import com.example.resq.repository.evaluateOfficerVerificationAccess
import com.example.resq.viewmodel.DashboardViewModel
import com.example.resq.viewmodel.PoliceRegistrationViewModel
import com.example.resq.viewmodel.ResqCreateAccountViewModel
import com.example.resq.viewmodel.ResqLoginViewModel
import com.example.resq.viewmodel.filterSuperAdminHistory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthAndSyncUnitTest {

    @Test
    fun citizenRegistration_rejectsInvalidInputs_andReturnsExactSuccessMessage() {
        var repoCalls = 0
        val fakeRepo = object : ResqCreateAccountRepo {
            override fun createAccount(model: ResqCreateAccountModel, callback: (Boolean, String) -> Unit) {
                repoCalls++
                callback(true, "Registration Successful!")
            }
        }
        val vm = ResqCreateAccountViewModel(fakeRepo)

        // Blank fields
        vm.createAccount(ResqCreateAccountModel()) { ok, _ -> assertFalse(ok) }
        // Invalid email
        vm.createAccount(
            ResqCreateAccountModel(
                fullName = "Aarav Shrestha",
                phoneNumber = "9841234567",
                email = "invalid-email",
                password = "password123",
                agreedToTerms = true
            )
        ) { ok, msg ->
            assertFalse(ok)
            assertTrue(msg.contains("valid email", ignoreCase = true))
        }
        // Short password
        vm.createAccount(
            ResqCreateAccountModel(
                fullName = "Aarav Shrestha",
                phoneNumber = "9841234567",
                email = "aarav@example.com",
                password = "123",
                agreedToTerms = true
            )
        ) { ok, msg ->
            assertFalse(ok)
            assertTrue(msg.contains("6 characters", ignoreCase = true))
        }
        assertEquals(0, repoCalls)

        // Valid input
        vm.createAccount(
            ResqCreateAccountModel(
                fullName = "Aarav Shrestha",
                phoneNumber = "9841234567",
                email = "aarav@example.com",
                password = "password123",
                agreedToTerms = true
            )
        ) { ok, msg ->
            assertTrue(ok)
            assertEquals("Registration Successful!", msg)
        }
        assertEquals(1, repoCalls)
    }

    @Test
    fun policeRegistration_validatesAndDelegates() {
        var repoCalls = 0
        val fakeRepo = object : PoliceRegistrationRepo {
            override fun registerPoliceOfficer(model: PoliceRegistrationModel, callback: (Boolean, String) -> Unit) {
                repoCalls++
                callback(true, "Registration Successful!")
            }
        }
        val vm = PoliceRegistrationViewModel(fakeRepo)

        vm.registerPoliceOfficer(
            PoliceRegistrationModel(
                fullName = "Ramesh Thapa",
                badgeId = "",
                phoneNumber = "9841234567",
                email = "officer@nepalpolice.gov.np",
                password = "password123"
            )
        ) { ok, _ -> assertFalse(ok) }
        assertEquals(0, repoCalls)

        vm.registerPoliceOfficer(
            PoliceRegistrationModel(
                fullName = "Ramesh Thapa",
                badgeId = "NP-2041",
                phoneNumber = "9841234567",
                email = "officer@nepalpolice.gov.np",
                password = "password123",
                agreedToTerms = true
            )
        ) { ok, msg ->
            assertTrue(ok)
            assertEquals("Registration Successful!", msg)
        }
        assertEquals(1, repoCalls)
    }

    @Test
    fun loginViewModel_returnsProfileAndRejectsInvalidInputs() {
        val fakeRepo = object : ResqLoginRepo {
            override fun login(model: ResqLoginModel, callback: (Boolean, String) -> Unit) {
                callback(true, "Welcome back!")
            }

            override fun loginWithProfile(
                model: ResqLoginModel,
                callback: (Boolean, String, ResqUserProfile?) -> Unit
            ) {
                if (model.password == "wrong") {
                    callback(false, "Invalid credentials", null)
                } else {
                    callback(
                        true,
                        "Welcome back, Aarav!",
                        ResqUserProfile(
                            uid = "uid-123",
                            fullName = "Aarav Shrestha",
                            email = model.email,
                            role = model.role
                        )
                    )
                }
            }

            override fun forgetPassword(email: String, callback: (Boolean, String) -> Unit) {
                callback(true, "Sent")
            }
        }
        val vm = ResqLoginViewModel(fakeRepo)

        vm.loginWithProfile("bad-email", "pass123", "Citizen", false) { ok, _, profile ->
            assertFalse(ok)
            assertNull(profile)
        }

        vm.loginWithProfile("aarav@example.com", "wrong", "Citizen", false) { ok, _, profile ->
            assertFalse(ok)
            assertNull(profile)
        }

        vm.loginWithProfile("aarav@example.com", "pass123", "Citizen", true) { ok, _, profile ->
            assertTrue(ok)
            assertNotNull(profile)
            assertEquals("uid-123", profile?.uid)
            assertEquals("Citizen", profile?.role)
        }
    }

    @Test
    fun dashboardViewModel_observesAndSignsOutCleanly() {
        var cleared = false
        var signedOut = false
        val fakeRepo = object : DashboardRepo {
            override fun getDashboardData(callback: (Boolean, DashboardModel, String) -> Unit) {
                observeDashboardData(null, callback)
            }

            override fun observeDashboardData(
                roleHint: String?,
                callback: (Boolean, DashboardModel, String) -> Unit
            ) {
                callback(
                    true,
                    DashboardModel(userName = "Aarav Shrestha", userRole = roleHint ?: "Citizen"),
                    "Synced"
                )
            }

            override fun clearListeners() {
                cleared = true
            }

            override fun signOut() {
                cleared = true
                signedOut = true
            }
        }
        val vm = DashboardViewModel(fakeRepo)

        var observedName = ""
        vm.observeDashboardData("Citizen") { ok, model, _ ->
            assertTrue(ok)
            observedName = model.userName
        }
        assertEquals("Aarav Shrestha", observedName)

        vm.signOut()
        assertTrue(cleared)
        assertTrue(signedOut)
    }

    @Test
    fun policeOfficerLogin_blocksPendingOrRejectedAndAllowsVerified() {
        assertEquals(
            OFFICER_VERIFICATION_PENDING_MESSAGE,
            evaluateOfficerVerificationAccess(isVerified = false, verificationStatus = "Pending")
        )
        assertEquals(
            OFFICER_VERIFICATION_PENDING_MESSAGE,
            evaluateOfficerVerificationAccess(isVerified = false, verificationStatus = "")
        )
        assertEquals(
            OFFICER_VERIFICATION_PENDING_MESSAGE,
            evaluateOfficerVerificationAccess(isVerified = true, verificationStatus = "Pending")
        )
        assertEquals(
            OFFICER_VERIFICATION_REJECTED_MESSAGE,
            evaluateOfficerVerificationAccess(isVerified = false, verificationStatus = "Rejected")
        )
        assertNull(
            evaluateOfficerVerificationAccess(isVerified = true, verificationStatus = "Approved")
        )
        assertNull(
            evaluateOfficerVerificationAccess(isVerified = true, verificationStatus = "")
        )
    }

    @Test
    fun superAdminHistory_filtersByEventAndDateRange() {
        val sampleItems = listOf(
            SuperAdminHistoryItem(id = "1", supervisorName = "A", eventType = "INVITED", timestamp = 1_000L),
            SuperAdminHistoryItem(id = "2", supervisorName = "B", eventType = "REGISTERED", timestamp = 2_000L),
            SuperAdminHistoryItem(id = "3", supervisorName = "C", eventType = "ACTIVATED", timestamp = 3_000L)
        )

        val createdOnly = filterSuperAdminHistory(sampleItems, "Account Created", null, null)
        assertEquals(listOf("2"), createdOnly.map { it.id })

        val ranged = filterSuperAdminHistory(sampleItems, "All", fromMillis = 1_500L, toMillis = 2_500L)
        assertEquals(listOf("2"), ranged.map { it.id })

        val fromOnly = filterSuperAdminHistory(sampleItems, "All", fromMillis = 2_000L, toMillis = null)
        assertEquals(listOf("2", "3"), fromOnly.map { it.id })
    }
}
