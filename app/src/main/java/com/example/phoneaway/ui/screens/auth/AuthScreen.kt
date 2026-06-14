package com.example.phoneaway.ui.screens.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.phoneaway.theme.BorderSoft
import com.example.phoneaway.theme.CloudWhite
import com.example.phoneaway.theme.FreshMint
import com.example.phoneaway.theme.HappyYellow
import com.example.phoneaway.theme.Ink
import com.example.phoneaway.theme.InkMuted
import com.example.phoneaway.theme.InkSoft
import com.example.phoneaway.theme.MistBlue
import com.example.phoneaway.theme.OceanBlue
import com.example.phoneaway.theme.SkyBackground
import com.example.phoneaway.theme.SoftBlue

/**
 * Full-screen sign-in / sign-up screen.
 *
 * Surfaces:
 *  - Continue with Google (primary)
 *  - Email / password (secondary)
 *  - Continue anonymously (escape hatch — "Skip for now")
 */
@Composable
fun AuthScreen(
    isLoading: Boolean,
    errorMessage: String?,
    onGoogleSignIn: () -> Unit,
    onEmailSignIn: (email: String, password: String, isSignUp: Boolean) -> Unit,
    onAnonymousSignIn: () -> Unit,
) {
    var showEmailForm by remember { mutableStateOf(false) }
    var isSignUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(SkyBackground, SoftBlue, Color(0xFFD9FBF5)))
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.weight(1f))

            // ── Logo / Brand ─────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(OceanBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector        = Icons.Default.Lock,
                    contentDescription = "PhoneAway",
                    tint               = Color.White,
                    modifier           = Modifier.size(40.dp),
                )
            }
            Spacer(Modifier.height(20.dp))
            Text("PhoneAway", fontSize = 30.sp, fontWeight = FontWeight.Black, color = Ink)
            Spacer(Modifier.height(8.dp))
            Text(
                text      = "Save your progress, sync across devices,\nand focus alongside friends.",
                fontSize  = 15.sp,
                color     = InkSoft,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
            )

            Spacer(Modifier.weight(1f))

            // ── Sign-in buttons ──────────────────────────────────────────
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Google sign-in
                SignInButton(
                    label        = "Continue with Google",
                    leadingEmoji = "G",
                    backgroundColor = CloudWhite,
                    textColor    = Ink,
                    onClick      = onGoogleSignIn,
                    enabled      = !isLoading,
                )

                // Email sign-in toggle
                SignInButton(
                    label        = if (showEmailForm) "Cancel email sign-in" else "Continue with Email",
                    leadingEmoji = "✉",
                    backgroundColor = SoftBlue,
                    textColor    = OceanBlue,
                    onClick      = { showEmailForm = !showEmailForm },
                    enabled      = !isLoading,
                )

                // Email form
                AnimatedVisibility(
                    visible = showEmailForm,
                    enter   = fadeIn() + slideInVertically { -it / 3 },
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value         = email,
                            onValueChange = { email = it },
                            label         = { Text("Email") },
                            leadingIcon   = { Icon(Icons.Default.Email, null) },
                            singleLine    = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier      = Modifier.fillMaxWidth(),
                            colors        = emailFieldColors(),
                        )
                        OutlinedTextField(
                            value         = password,
                            onValueChange = { password = it },
                            label         = { Text("Password") },
                            leadingIcon   = { Icon(Icons.Default.Lock, null) },
                            singleLine    = true,
                            visualTransformation = if (showPassword) VisualTransformation.None
                                                   else PasswordVisualTransformation(),
                            trailingIcon  = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        if (showPassword) Icons.Default.VisibilityOff
                                        else Icons.Default.Visibility,
                                        null
                                    )
                                }
                            },
                            modifier      = Modifier.fillMaxWidth(),
                            colors        = emailFieldColors(),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TextButton(onClick = { isSignUp = !isSignUp }) {
                                Text(
                                    if (isSignUp) "Already have account? Sign in" else "New here? Create account",
                                    color = OceanBlue, fontSize = 13.sp
                                )
                            }
                            Button(
                                onClick = { onEmailSignIn(email, password, isSignUp) },
                                enabled = email.isNotBlank() && password.length >= 6 && !isLoading,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = OceanBlue, contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Text(if (isSignUp) "Sign Up" else "Sign In", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Error message
                errorMessage?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // Loading
                if (isLoading) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = OceanBlue, modifier = Modifier.size(28.dp))
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // ── Divider + skip ───────────────────────────────────────────
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = BorderSoft)
                Text("  or  ", color = InkMuted, fontSize = 13.sp)
                HorizontalDivider(modifier = Modifier.weight(1f), color = BorderSoft)
            }

            Spacer(Modifier.height(12.dp))

            TextButton(
                onClick  = onAnonymousSignIn,
                enabled  = !isLoading,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Default.Person, null, tint = InkMuted, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    "Skip for now — use without account",
                    color = InkMuted, fontSize = 14.sp, fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(8.dp))

            Text(
                "You can always sign in later from the Profile tab.\nYour local data will be preserved.",
                color = InkMuted, fontSize = 12.sp, textAlign = TextAlign.Center,
                lineHeight = 18.sp,
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SignInButton(
    label: String,
    leadingEmoji: String,
    backgroundColor: Color,
    textColor: Color,
    onClick: () -> Unit,
    enabled: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .border(1.dp, BorderSoft, RoundedCornerShape(16.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Text(leadingEmoji, fontSize = 20.sp)
        Spacer(Modifier.width(12.dp))
        Text(label, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = textColor)
    }
}

@Composable
private fun emailFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor   = OceanBlue,
    unfocusedBorderColor = BorderSoft,
    focusedLabelColor    = OceanBlue,
    cursorColor          = OceanBlue,
)
