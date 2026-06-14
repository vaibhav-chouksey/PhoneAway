package com.example.phoneaway.ui.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhonelinkLock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.phoneaway.theme.DarkBackground
import com.example.phoneaway.theme.DarkOceanBlue
import com.example.phoneaway.theme.FreshMint
import com.example.phoneaway.theme.HappyYellow
import com.example.phoneaway.theme.Ink
import com.example.phoneaway.theme.InkMuted
import com.example.phoneaway.theme.OceanBlue

private data class OnboardingPage(
    val icon: ImageVector,
    val iconTint: Color,
    val iconBg: Color,
    val title: String,
    val subtitle: String,
    val bgGradientStart: Color,
    val bgGradientEnd: Color,
)

private val pages = listOf(
    OnboardingPage(
        icon            = Icons.Default.PhonelinkLock,
        iconTint        = OceanBlue,
        iconBg          = Color(0xFFE7F3FF),
        title           = "Put it down. We'll keep score.",
        subtitle        = "PhoneAway automatically starts timing the moment you lock your phone. No tapping required — just put it down.",
        bgGradientStart = Color(0xFFF5FAFF),
        bgGradientEnd   = Color(0xFFE7F3FF),
    ),
    OnboardingPage(
        icon            = Icons.Default.AutoAwesome,
        iconTint        = FreshMint,
        iconBg          = Color(0xFFD9FBF5),
        title           = "Celebrate every second away",
        subtitle        = "When you return, see exactly how long you stayed away — then earn water drops to grow your personal Oasis.",
        bgGradientStart = Color(0xFFF0FFFC),
        bgGradientEnd   = Color(0xFFD9FBF5),
    ),
    OnboardingPage(
        icon            = Icons.Default.BarChart,
        iconTint        = HappyYellow,
        iconBg          = Color(0xFFFFF3C4),
        title           = "Build real habits, not just stats",
        subtitle        = "Track streaks, hit category goals, focus alongside friends in shared rooms, and climb weekly leaderboards.",
        bgGradientStart = Color(0xFFFFFDF0),
        bgGradientEnd   = Color(0xFFFFF3C4),
    ),
)

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit,
) {
    var currentPage by remember { mutableIntStateOf(0) }
    val page = pages[currentPage]
    val isLastPage = currentPage == pages.lastIndex

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(page.bgGradientStart, page.bgGradientEnd)
                )
            )
    ) {
        // Skip button
        if (!isLastPage) {
            TextButton(
                onClick = onFinish,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(16.dp)
            ) {
                Text("Skip", color = InkMuted, fontWeight = FontWeight.SemiBold)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.weight(1f))

            // Animated illustration area
            AnimatedContent(
                targetState = currentPage,
                transitionSpec = {
                    (slideInHorizontally { it / 2 } + fadeIn()) togetherWith
                            (slideOutHorizontally { -it / 2 } + fadeOut())
                },
                label = "page_content"
            ) { pageIdx ->
                val p = pages[pageIdx]
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Icon circle with decorative rings
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(180.dp)) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width / 2
                            val cy = size.height / 2
                            drawCircle(
                                color = p.iconBg.copy(alpha = 0.35f),
                                radius = size.minDimension / 2
                            )
                            drawCircle(
                                color = p.iconBg.copy(alpha = 0.6f),
                                radius = size.minDimension / 2.6f
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(90.dp)
                                .clip(CircleShape)
                                .background(p.iconBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector   = p.icon,
                                contentDescription = null,
                                tint          = p.iconTint,
                                modifier      = Modifier.size(44.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(40.dp))

                    Text(
                        text       = p.title,
                        fontSize   = 26.sp,
                        fontWeight = FontWeight.Black,
                        color      = Ink,
                        textAlign  = TextAlign.Center,
                        lineHeight = 32.sp,
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text      = p.subtitle,
                        fontSize  = 16.sp,
                        color     = InkMuted,
                        textAlign = TextAlign.Center,
                        lineHeight = 24.sp,
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // Page indicator dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                pages.indices.forEach { idx ->
                    val width by animateDpAsState(
                        targetValue = if (idx == currentPage) 24.dp else 8.dp,
                        animationSpec = spring(Spring.DampingRatioMediumBouncy),
                        label = "dot_width"
                    )
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(width)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (idx == currentPage) OceanBlue else Color(0xFFD7ECFF)
                            )
                    )
                }
            }

            Spacer(Modifier.height(32.dp))

            // CTA button
            Button(
                onClick = {
                    if (isLastPage) {
                        onFinish()
                    } else {
                        currentPage++
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isLastPage) FreshMint else OceanBlue,
                    contentColor   = if (isLastPage) Ink else Color.White,
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text       = if (isLastPage) "Let's go! 🌱" else "Next",
                    fontSize   = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
