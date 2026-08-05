package com.example.flatmates.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flatmates.data.entity.MemberEntity
import com.example.flatmates.ui.components.MemberAvatar
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    members: List<MemberEntity>,
    errorMessage: String?,
    isDarkTheme: Boolean = false,
    onToggleTheme: ((Boolean) -> Unit)? = null,
    onSignIn: (emailOrUser: String, pass: String, memberId: String?) -> Unit,
    onSignUp: (name: String, email: String, phone: String, pass: String, flatName: String, flatCode: String, flatNo: String, isCreatingFlat: Boolean, avatarSymbol: String, role: String) -> Unit
) {
    var isSignUpTab by remember { mutableStateOf(false) }

    // Sign In form state
    var signInUser by remember { mutableStateOf("alex@flat.com") }
    var signInPass by remember { mutableStateOf("••••••••") }
    var signInPasswordVisible by remember { mutableStateOf(false) }

    // Sign Up form state
    var signUpName by remember { mutableStateOf("") }
    var signUpEmail by remember { mutableStateOf("") }
    var signUpPhone by remember { mutableStateOf("") }
    var signUpPass by remember { mutableStateOf("") }
    var signUpConfirmPass by remember { mutableStateOf("") }
    var signUpPasswordVisible by remember { mutableStateOf(false) }
    var signUpConfirmPasswordVisible by remember { mutableStateOf(false) }

    var isCreatingNewFlat by remember { mutableStateOf(false) }
    var flatNameInput by remember { mutableStateOf("Sunshine Haven") }
    var flatNoInput by remember { mutableStateOf("") }
    var flatCodeInput by remember { mutableStateOf("FLAT402") }
    var selectedRole by remember { mutableStateOf("Roommate") }
    var selectedAvatarSymbol by remember { mutableStateOf("🏠") }

    val roles = listOf("Roommate", "Master Tenant", "Co-tenant", "Subletter")
    val avatarSymbols = listOf("🏠", "👑", "🎨", "🎸", "💻", "☕", "🌿", "🐈", "🐶", "🍕")

    var formError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Theme switcher at top-right
        if (onToggleTheme != null) {
            IconButton(
                onClick = { onToggleTheme(!isDarkTheme) },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(16.dp)
                    .testTag("auth_theme_switcher_btn")
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shadowElevation = 2.dp
                ) {
                    Box(modifier = Modifier.padding(8.dp)) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = if (isDarkTheme) "Switch to Light Theme" else "Switch to Dark Theme",
                            tint = if (isDarkTheme) Color(0xFFFFB74D) else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // TOP LOGO & BRANDING
            Surface(
                modifier = Modifier
                    .size(92.dp)
                    .clip(CircleShape),
                color = PaletteCharcoal,
                shadowElevation = 8.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.ic_flatmates_logo_vector),
                        contentDescription = "Flatmates Logo",
                        modifier = Modifier.size(60.dp),
                        tint = Color.Unspecified
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "FLAT MATES",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground,
                letterSpacing = 2.sp
            )
            Text(
                text = "Co-living & Expense Management",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(28.dp))

            // SIGN IN / SIGN UP SEGMENTED SWITCHER
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                isSignUpTab = false
                                formError = null
                            },
                        color = if (!isSignUpTab) MaterialTheme.colorScheme.primary else Color.Transparent
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Sign In",
                                fontWeight = FontWeight.Bold,
                                color = if (!isSignUpTab) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                isSignUpTab = true
                                formError = null
                            },
                        color = if (isSignUpTab) MaterialTheme.colorScheme.primary else Color.Transparent
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Sign Up",
                                fontWeight = FontWeight.Bold,
                                color = if (isSignUpTab) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // FORM CONTAINER
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (!isSignUpTab) {
                        // --- SIGN IN FORM ---
                        Text(
                            text = "Welcome Back",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        OutlinedTextField(
                            value = signInUser,
                            onValueChange = { signInUser = it },
                            label = { Text("Email or Username") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_signin_user_input"),
                            shape = RoundedCornerShape(14.dp),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = signInPass,
                            onValueChange = { signInPass = it },
                            label = { Text("Password") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                            trailingIcon = {
                                IconButton(onClick = { signInPasswordVisible = !signInPasswordVisible }) {
                                    Icon(
                                        imageVector = if (signInPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "Toggle Password"
                                    )
                                }
                            },
                            visualTransformation = if (signInPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_signin_pass_input"),
                            shape = RoundedCornerShape(14.dp),
                            singleLine = true
                        )

                        if (errorMessage != null || formError != null) {
                            Text(
                                text = errorMessage ?: formError ?: "",
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Button(
                            onClick = {
                                if (signInUser.isBlank() || signInPass.isBlank()) {
                                    formError = "Please enter both Email/Username and Password"
                                } else {
                                    formError = null
                                    onSignIn(signInUser.trim(), signInPass.trim(), null)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("auth_signin_btn"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text(
                                text = "Sign In",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }

                        // SIGN UP OPTION AT THE END OF SIGN IN INTERFACE
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Don't have an account?",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(
                                onClick = {
                                    isSignUpTab = true
                                    formError = null
                                }
                            ) {
                                Text(
                                    text = "Sign Up",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                    } else {
                        // --- SIGN UP FORM ---
                        Text(
                            text = "CREATE ACCOUNT",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            letterSpacing = 1.sp
                        )

                        // 1. NAME (AS A FLATMATE)
                        OutlinedTextField(
                            value = signUpName,
                            onValueChange = { signUpName = it },
                            label = { Text("NAME (AS A FLATMATE)") },
                            leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_signup_name_input"),
                            shape = RoundedCornerShape(14.dp),
                            singleLine = true
                        )

                        // 2. EMAIL ID
                        OutlinedTextField(
                            value = signUpEmail,
                            onValueChange = { signUpEmail = it },
                            label = { Text("EMAIL ID") },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_signup_email_input"),
                            shape = RoundedCornerShape(14.dp),
                            singleLine = true
                        )

                        // 3. PHONE NO
                        OutlinedTextField(
                            value = signUpPhone,
                            onValueChange = { signUpPhone = it },
                            label = { Text("PHONE NO") },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_signup_phone_input"),
                            shape = RoundedCornerShape(14.dp),
                            singleLine = true
                        )

                        // 4. CREATE PASSWORD
                        val isPassValid = signUpPass.length >= 6
                        val isPassError = signUpPass.isNotEmpty() && !isPassValid

                        OutlinedTextField(
                            value = signUpPass,
                            onValueChange = { signUpPass = it },
                            label = { Text("CREATE PASSWORD") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                            trailingIcon = {
                                IconButton(onClick = { signUpPasswordVisible = !signUpPasswordVisible }) {
                                    Icon(
                                        imageVector = if (signUpPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "Toggle Password"
                                    )
                                }
                            },
                            isError = isPassError,
                            supportingText = {
                                if (signUpPass.isNotEmpty()) {
                                    if (!isPassValid) {
                                        Text(
                                            text = "Password must be at least 6 characters long",
                                            color = MaterialTheme.colorScheme.error,
                                            fontSize = 12.sp
                                        )
                                    } else {
                                        Text(
                                            text = "✓ Password meets security requirements",
                                            color = Color(0xFF2E7D32),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            },
                            visualTransformation = if (signUpPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_signup_pass_input"),
                            shape = RoundedCornerShape(14.dp),
                            singleLine = true
                        )

                        // 5. CONFIRM YOUR PASSWORD
                        val isConfirmPassError = signUpConfirmPass.isNotEmpty() && signUpConfirmPass != signUpPass

                        OutlinedTextField(
                            value = signUpConfirmPass,
                            onValueChange = { signUpConfirmPass = it },
                            label = { Text("CONFIRM YOUR PASSWORD") },
                            leadingIcon = { Icon(Icons.Default.LockReset, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                            trailingIcon = {
                                IconButton(onClick = { signUpConfirmPasswordVisible = !signUpConfirmPasswordVisible }) {
                                    Icon(
                                        imageVector = if (signUpConfirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "Toggle Password"
                                    )
                                }
                            },
                            isError = isConfirmPassError,
                            supportingText = {
                                if (signUpConfirmPass.isNotEmpty()) {
                                    if (signUpConfirmPass != signUpPass) {
                                        Text(
                                            text = "✗ Passwords do not match",
                                            color = MaterialTheme.colorScheme.error,
                                            fontSize = 12.sp
                                        )
                                    } else {
                                        Text(
                                            text = "✓ Passwords match",
                                            color = Color(0xFF2E7D32),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            },
                            visualTransformation = if (signUpConfirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_signup_confirm_pass_input"),
                            shape = RoundedCornerShape(14.dp),
                            singleLine = true
                        )

                        // AVATAR BADGE SELECTION
                        Column {
                            Text(
                                text = "CHOOSE AVATAR BADGE:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(avatarSymbols) { sym ->
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (selectedAvatarSymbol == sym) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                                            )
                                            .border(
                                                width = if (selectedAvatarSymbol == sym) 2.dp else 0.dp,
                                                color = if (selectedAvatarSymbol == sym) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                shape = CircleShape
                                            )
                                            .clickable { selectedAvatarSymbol = sym },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = sym, fontSize = 20.sp)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // FLAT SELECTION TABS: JOIN vs CREATE
                        TabRow(
                            selectedTabIndex = if (isCreatingNewFlat) 1 else 0,
                            containerColor = Color.Transparent
                        ) {
                            Tab(
                                selected = !isCreatingNewFlat,
                                onClick = { isCreatingNewFlat = false },
                                text = { Text("JOIN EXISTING FLAT", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                            )
                            Tab(
                                selected = isCreatingNewFlat,
                                onClick = { isCreatingNewFlat = true },
                                text = { Text("CREATE NEW FLAT", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                            )
                        }

                        if (!isCreatingNewFlat) {
                            // JOIN EXISTING FLAT: FLAT UID
                            OutlinedTextField(
                                value = flatCodeInput,
                                onValueChange = { flatCodeInput = it },
                                label = { Text("FLAT UID") },
                                leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_flat_uid_input"),
                                shape = RoundedCornerShape(14.dp),
                                singleLine = true
                            )
                        } else {
                            // CREATE NEW FLAT: FLAT NAME & FLAT NO
                            OutlinedTextField(
                                value = flatNameInput,
                                onValueChange = { flatNameInput = it },
                                label = { Text("FLAT NAME") },
                                leadingIcon = { Icon(Icons.Default.HomeWork, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_flat_name_input"),
                                shape = RoundedCornerShape(14.dp),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = flatNoInput,
                                onValueChange = { flatNoInput = it },
                                label = { Text("FLAT NO.") },
                                leadingIcon = { Icon(Icons.Default.Numbers, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_flat_no_input"),
                                shape = RoundedCornerShape(14.dp),
                                singleLine = true
                            )
                        }

                        if (errorMessage != null || formError != null) {
                            Text(
                                text = errorMessage ?: formError ?: "",
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Button(
                            onClick = {
                                if (signUpName.isBlank()) {
                                    formError = "Please enter your name (as a Flatmate)"
                                } else if (signUpEmail.isBlank()) {
                                    formError = "Please enter your Email ID"
                                } else if (signUpPhone.isBlank()) {
                                    formError = "Please enter your Phone No."
                                } else if (signUpPass.isBlank()) {
                                    formError = "Please create a password"
                                } else if (signUpPass.length < 6) {
                                    formError = "Password must be at least 6 characters long"
                                } else if (signUpConfirmPass != signUpPass) {
                                    formError = "Passwords do not match"
                                } else if (!isCreatingNewFlat && flatCodeInput.isBlank()) {
                                    formError = "Please enter the Flat UID"
                                } else if (isCreatingNewFlat && flatNameInput.isBlank()) {
                                    formError = "Please enter the Flat Name"
                                } else if (isCreatingNewFlat && flatNoInput.isBlank()) {
                                    formError = "Please enter the Flat No."
                                } else {
                                    formError = null
                                    onSignUp(
                                        signUpName.trim(),
                                        signUpEmail.trim(),
                                        signUpPhone.trim(),
                                        signUpPass.trim(),
                                        flatNameInput.trim(),
                                        flatCodeInput.trim().uppercase(),
                                        flatNoInput.trim(),
                                        isCreatingNewFlat,
                                        selectedAvatarSymbol,
                                        selectedRole
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("auth_signup_btn"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (isCreatingNewFlat) "SIGN UP (CREATE FLAT)" else "SIGN UP (JOIN FLAT)",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(Icons.Default.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                            }
                        }

                        // SIGN IN OPTION AT THE END OF SIGN UP INTERFACE
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Already have an account?",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(
                                onClick = {
                                    isSignUpTab = false
                                    formError = null
                                }
                            ) {
                                Text(
                                    text = "Sign In",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
