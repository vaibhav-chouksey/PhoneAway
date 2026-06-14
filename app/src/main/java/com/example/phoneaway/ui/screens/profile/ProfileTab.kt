package com.example.phoneaway.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.phoneaway.theme.BorderSoft
import com.example.phoneaway.theme.CloudWhite
import com.example.phoneaway.theme.FreshMint
import com.example.phoneaway.theme.HappyYellow
import com.example.phoneaway.theme.Ink
import com.example.phoneaway.theme.InkMuted
import com.example.phoneaway.theme.InkSoft
import com.example.phoneaway.theme.MistBlue
import com.example.phoneaway.theme.OceanBlue
import com.example.phoneaway.theme.RubyRed
import com.example.phoneaway.theme.SkyBackground
import com.example.phoneaway.theme.SoftBlue
import com.example.phoneaway.ui.components.AppPanel
import com.example.phoneaway.ui.components.SectionTitle
import com.example.phoneaway.ui.screens.auth.AuthViewModel

@Composable
fun ProfileTab(
    onSignInRequested: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel(),
) {
    val authState by authViewModel.uiState.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(SkyBackground, SoftBlue, CloudWhite))
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // ── Avatar + Name header ─────────────────────────────────────────────
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(16.dp))

            // Avatar circle
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(OceanBlue, FreshMint))
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector        = Icons.Default.Person,
                    contentDescription = null,
                    tint               = Color.White,
                    modifier           = Modifier.size(40.dp),
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text       = if (authState.isAnonymous) "Anonymous User" else "PhoneAway User",
                fontSize   = 22.sp,
                fontWeight = FontWeight.Black,
                color      = Ink,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text     = if (authState.isAnonymous) "Not signed in" else "Signed in with Google/Email",
                fontSize = 14.sp,
                color    = InkMuted,
            )

            // Anonymous upgrade banner
            if (authState.isAnonymous) {
                Spacer(Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MistBlue)
                        .border(1.dp, OceanBlue.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                        .padding(16.dp),
                ) {
                    Column {
                        Text(
                            "☁️ Save your progress",
                            fontSize   = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color      = OceanBlue,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Sign in to back up your sessions, streaks, and achievements. Never lose your data when switching devices.",
                            fontSize  = 13.sp,
                            color     = InkSoft,
                            lineHeight = 18.sp,
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = onSignInRequested,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OceanBlue,
                                contentColor   = Color.White,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Default.CloudSync, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Sign In & Backup Data", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // ── Stats ────────────────────────────────────────────────────────────
        AppPanel {
            SectionTitle("Your Progress")
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ProfileStat(
                    icon  = Icons.Default.LocalFireDepartment,
                    color = HappyYellow,
                    value = "—",
                    label = "Day streak",
                    modifier = Modifier.weight(1f),
                )
                ProfileStat(
                    icon  = Icons.Default.Timer,
                    color = OceanBlue,
                    value = "—",
                    label = "Total hours",
                    modifier = Modifier.weight(1f),
                )
                ProfileStat(
                    icon  = Icons.Default.EmojiEvents,
                    color = FreshMint,
                    value = "—",
                    label = "Achievements",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // ── Account actions ──────────────────────────────────────────────────
        if (!authState.isAnonymous) {
            AppPanel {
                SectionTitle("Account")
                Spacer(Modifier.height(8.dp))

                HorizontalDivider(color = BorderSoft)
                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CloudSync, null, tint = FreshMint, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Cloud Sync", fontSize = 14.sp, color = Ink, fontWeight = FontWeight.SemiBold)
                    }
                    Text("Active", fontSize = 13.sp, color = FreshMint, fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = BorderSoft)
                Spacer(Modifier.height(8.dp))

                TextButton(
                    onClick  = { authViewModel.signOutUser() },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Default.Logout, null, tint = RubyRed, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out", color = RubyRed, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // ── App info ─────────────────────────────────────────────────────────
        Text(
            text      = "PhoneAway v1.0\nBuilt with ❤️ for deep focus",
            fontSize  = 12.sp,
            color     = InkMuted,
            textAlign = TextAlign.Center,
            modifier  = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ProfileStat(
    icon: ImageVector,
    color: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(SoftBlue)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(4.dp))
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.Black, color = color)
        Text(label, fontSize = 11.sp, color = InkMuted, textAlign = TextAlign.Center)
    }
}


