package com.example.resq.view

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.resq.R
import com.example.resq.model.ResqUserProfile
import com.example.resq.repository.ResqLoginRepoImpl
import com.example.resq.repository.isValidEmailFormat
import com.example.resq.ui.theme.ResQTheme
import com.example.resq.viewmodel.ResqLoginViewModel
import com.google.firebase.auth.FirebaseAuth

class ResqLoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val fromLogout = intent.getBooleanExtra("FROM_LOGOUT", false)
        setContent {
            ResQTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFF1F5F9)
                ) {
                    ResqLoginScreen(
                        fromLogout = fromLogout,
                        onBackClick = { finish() },
                        onForgotPasswordClick = {
                            val intent = Intent(this, ForgetPasswordActivity::class.java)
                            startActivity(intent)
                        },
                        onCreateAccountClick = { role ->
                            when (role) {
                                "Officer" -> startActivity(Intent(this, PoliceRegistrationActivity::class.java))
                                "Supervisor" -> Toast.makeText(
                                    this,
                                    "Supervisor portal coming soon",
                                    Toast.LENGTH_SHORT
                                ).show()
                                else -> startActivity(
                                    Intent(this, ResqCreateAccountActivity::class.java).apply {
                                        putExtra("ROLE", role)
                                    }
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ResqLoginScreen(
    viewModel: ResqLoginViewModel? = if (LocalInspectionMode.current) null else remember {
        runCatching { ResqLoginViewModel(ResqLoginRepoImpl()) }.getOrNull()
    },
    fromLogout: Boolean = false,
    onBackClick: (() -> Unit)? = null,
    onForgotPasswordClick: (() -> Unit)? = null,
    onCreateAccountClick: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val prefs = remember(context, isPreview) {
        if (isPreview) null else context.getSharedPreferences("resq_auth_prefs", Context.MODE_PRIVATE)
    }

    var selectedRole by remember {
        val storedRole = prefs?.getString("saved_role", "Citizen") ?: "Citizen"
        mutableStateOf(
            if (storedRole in listOf("Citizen", "Officer", "Supervisor")) storedRole else "Citizen"
        )
    }
    var email by remember {
        mutableStateOf(
            if (prefs?.getBoolean("remember_me", false) == true) {
                prefs.getString("saved_email", "").orEmpty()
            } else {
                ""
            }
        )
    }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(prefs?.getBoolean("remember_me", true) ?: true) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (!isPreview && !fromLogout && prefs != null && prefs.getBoolean("remember_me", false)) {
            val firebaseUser = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()
            val savedUid = prefs.getString("saved_uid", "").orEmpty()
            val savedRole = prefs.getString("saved_role", "").orEmpty()
            val savedEmail = prefs.getString("saved_email", "").orEmpty().ifBlank { firebaseUser?.email.orEmpty() }
            val savedName = prefs.getString("saved_name", "").orEmpty()
            if (firebaseUser != null && savedUid.isNotBlank() && savedUid == firebaseUser.uid && savedRole.isNotBlank()) {
                navigateToRoleDashboard(
                    context = context,
                    profile = ResqUserProfile(
                        uid = savedUid,
                        fullName = savedName,
                        email = savedEmail,
                        role = savedRole,
                        isVerified = true
                    )
                )
            }
        }
    }

    val handleLogin = {
        if (!isLoading) {
            val trimmedEmail = email.trim()
            when {
                trimmedEmail.isBlank() || password.isBlank() -> {
                    val msg = "Please fill in all fields"
                    errorMessage = msg
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
                !isValidEmailFormat(trimmedEmail) -> {
                    val msg = "Please enter a valid email address"
                    errorMessage = msg
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
                viewModel == null -> {
                    val msg = "Authentication service unavailable. Please restart the app."
                    errorMessage = msg
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
                else -> {
                    errorMessage = null
                    isLoading = true
                    viewModel.loginWithProfile(
                        email = trimmedEmail,
                        password = password,
                        role = selectedRole,
                        rememberMe = rememberMe
                    ) { success, message, profile ->
                        isLoading = false
                        if (success && profile != null) {
                            prefs?.edit()?.apply {
                                putBoolean("remember_me", rememberMe)
                                if (rememberMe) {
                                    putString("saved_email", trimmedEmail)
                                    putString("saved_role", profile.role)
                                    putString("saved_uid", profile.uid)
                                    putString("saved_name", profile.fullName)
                                } else {
                                    remove("saved_email")
                                    remove("saved_role")
                                    remove("saved_uid")
                                    remove("saved_name")
                                }
                                apply()
                            }
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                            navigateToRoleDashboard(context, profile)
                        } else {
                            val failMsg = message.ifBlank { "Login failed. Please check your credentials." }
                            errorMessage = failMsg
                            Toast.makeText(context, failMsg, Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFEBEFF5))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Top Section with Police Image Banner and Back Button
            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Background Police Image - Uses FillWidth to show the complete banner (Officer, Flag, Mountains, and Wave)
                Image(
                    painter = painterResource(id = R.drawable.police_banner),
                    contentDescription = "Police Header Banner",
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier.fillMaxWidth()
                )

                // Top Floating Back Button
                Box(
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(start = 16.dp, top = 12.dp)
                ) {
                    IconButton(
                        onClick = {
                            onBackClick?.invoke() ?: run {
                                (context as? ComponentActivity)?.finish()
                            }
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .shadow(4.dp, CircleShape)
                            .background(Color.White, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFF0F172A),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Main Content Card Container
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .offset(y = (-20).dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header Row inside Card (Shield Badge + Title)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Shield Icon Box
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF0F172A)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Shield Logo",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column {
                            Text(
                                text = buildAnnotatedString {
                                    append("Welcome ")
                                    withStyle(style = SpanStyle(color = Color(0xFFD31B39))) {
                                        append("Back!")
                                    }
                                },
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = "Sign in to continue and be a part of a safer community",
                                fontSize = 12.sp,
                                color = Color(0xFF64748B),
                                lineHeight = 16.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Role Selector Pills Tab Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape)
                            .background(Color(0xFFF1F5F9))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RoleTabPill(
                            label = "Citizen",
                            icon = Icons.Default.Person,
                            isSelected = selectedRole == "Citizen",
                            onClick = {
                                selectedRole = "Citizen"
                                errorMessage = null
                            },
                            modifier = Modifier.weight(1f)
                        )

                        RoleTabPill(
                            label = "Officer",
                            icon = Icons.Outlined.Shield,
                            isSelected = selectedRole == "Officer",
                            onClick = {
                                selectedRole = "Officer"
                                errorMessage = null
                            },
                            modifier = Modifier.weight(1f)
                        )

                        RoleTabPill(
                            label = "Supervisor",
                            icon = Icons.Outlined.Shield,
                            isSelected = selectedRole == "Supervisor",
                            onClick = {
                                selectedRole = "Supervisor"
                                errorMessage = null
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Email Address Input Field
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Email Address",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                errorMessage = null
                            },
                            placeholder = {
                                Text(
                                    "name@example.com",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 14.sp
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Email,
                                    contentDescription = "Email Icon",
                                    tint = Color(0xFF64748B)
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFD31B39),
                                unfocusedBorderColor = Color(0xFFCBD5E1),
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            ),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next
                            ),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Password Input Field
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Password",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                errorMessage = null
                            },
                            placeholder = {
                                Text(
                                    "Enter your password",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 14.sp
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Lock,
                                    contentDescription = "Lock Icon",
                                    tint = Color(0xFF64748B)
                                )
                            },
                            trailingIcon = {
                                IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                    Icon(
                                        imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "Toggle Password Visibility",
                                        tint = Color(0xFF64748B)
                                    )
                                }
                            },
                            visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFD31B39),
                                unfocusedBorderColor = Color(0xFFCBD5E1),
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            ),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { handleLogin() }
                            ),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Remember Me & Forgot Password Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { rememberMe = !rememberMe }
                        ) {
                            Checkbox(
                                checked = rememberMe,
                                onCheckedChange = { rememberMe = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = Color(0xFFD31B39),
                                    uncheckedColor = Color(0xFF94A3B8)
                                ),
                                modifier = Modifier.size(24.dp)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = "Remember Me",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1E293B)
                            )
                        }

                        Text(
                            text = "Forgot Password?",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD31B39),
                            modifier = Modifier.clickable {
                                onForgotPasswordClick?.invoke() ?: run {
                                    val intent = Intent(context, ForgetPasswordActivity::class.java)
                                    context.startActivity(intent)
                                }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    errorMessage?.let { msg ->
                        AuthFeedbackBanner(message = msg, isError = true)
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Login Action Button
                    Button(
                        onClick = { handleLogin() },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFD31B39),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(24.dp)
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "Login",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Login Arrow",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Divider: "or continue with"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = Color(0xFFE2E8F0)
                        )

                        Text(
                            text = "  or continue with  ",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )

                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = Color(0xFFE2E8F0)
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Social Login Button (Google)
                    ResqSocialButton(
                        label = "Google",
                        iconResId = R.drawable.google,
                        onClick = {
                            Toast.makeText(context, "Google Sign-In clicked", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Create Account Box inside Card
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF1F5F9))
                            .clickable {
                                onCreateAccountClick?.invoke(selectedRole) ?: run {
                                    when (selectedRole) {
                                        "Officer" -> context.startActivity(Intent(context, PoliceRegistrationActivity::class.java))
                                        "Supervisor" -> Toast.makeText(
                                            context,
                                            "Supervisor portal coming soon",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        else -> context.startActivity(
                                            Intent(context, ResqCreateAccountActivity::class.java).apply {
                                                putExtra("ROLE", selectedRole)
                                            }
                                        )
                                    }
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.PersonAdd,
                                contentDescription = "New User Icon",
                                tint = Color(0xFFD31B39),
                                modifier = Modifier.size(20.dp)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = "New to ResQ?",
                                fontSize = 13.sp,
                                color = Color(0xFF475569)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Create Account",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD31B39)
                            )

                            Spacer(modifier = Modifier.width(4.dp))

                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Create Account Arrow",
                                tint = Color(0xFFD31B39),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Footer Section below Main Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Need help? Contact Support
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Need help? ",
                        fontSize = 13.sp,
                        color = Color(0xFF64748B)
                    )

                    Text(
                        text = "Contact Support",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFD31B39),
                        modifier = Modifier.clickable {
                            context.startActivity(Intent(context, SupportActivity::class.java))
                        }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Security Tagline with Shield Icon
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = "Protected Icon",
                        tint = Color(0xFF64748B),
                        modifier = Modifier.size(15.dp)
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    Text(
                        text = "Protected by ResQ Secure Authentication",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Footer Bottom Graphic Banner Image
                Image(
                    painter = painterResource(id = R.drawable.footer_banner),
                    contentDescription = "Footer Graphic Banner",
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                )
            }
        }
    }
}

@Composable
fun RoleTabPill(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(if (isSelected) Color(0xFFD31B39) else Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 8.dp, horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) Color.White else Color(0xFF475569),
                modifier = Modifier.size(16.dp)
            )

            Spacer(modifier = Modifier.width(4.dp))

            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) Color.White else Color(0xFF475569)
            )
        }
    }
}

@Composable
fun ResqSocialButton(
    label: String,
    iconResId: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color(0xFFF8FAFC),
            contentColor = Color(0xFF1E293B)
        ),
        contentPadding = PaddingValues(vertical = 10.dp),
        modifier = modifier.height(44.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = iconResId),
                contentDescription = label,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1E293B)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ResqLoginScreenPreview() {
    ResQTheme {
        ResqLoginScreen(
            viewModel = null
        )
    }
}

internal fun navigateToLoginScreen(context: Context) {
    val intent = Intent(context, ResqLoginActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
    }
    context.startActivity(intent)
    (context as? ComponentActivity)?.finish()
}

internal fun navigateToRoleDashboard(context: Context, profile: ResqUserProfile) {
    val targetClass: Class<*>? = when (profile.role) {
        "Officer" -> PoliceDashboardActivity::class.java
        "Supervisor" -> SupervisorDashboardActivity::class.java
        "Super Admin" -> null
        else -> DashboardActivity::class.java
    }
    if (targetClass == null) {
        Toast.makeText(context, "${profile.role} portal coming soon", Toast.LENGTH_SHORT).show()
        return
    }
    val targetIntent = Intent(context, targetClass).apply {
        putExtra("USER_UID", profile.uid)
        putExtra("USER_ROLE", profile.role)
        putExtra("USER_NAME", profile.fullName)
        putExtra("USER_EMAIL", profile.email)
    }
    context.startActivity(targetIntent)
    (context as? ComponentActivity)?.finish()
}

@Composable
internal fun AuthFeedbackBanner(
    message: String,
    isError: Boolean,
    modifier: Modifier = Modifier
) {
    val containerColor = if (isError) Color(0xFFFFF1F2) else Color(0xFFF0FDF4)
    val borderColor = if (isError) Color(0xFFFECDD3) else Color(0xFFBBF7D0)
    val contentColor = if (isError) Color(0xFFB91C1C) else Color(0xFF15803D)
    val icon = if (isError) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircle

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = if (isError) "Error" else "Success",
            tint = contentColor,
            modifier = Modifier.size(18.dp)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = message,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = contentColor,
            lineHeight = 16.sp
        )
    }
}
