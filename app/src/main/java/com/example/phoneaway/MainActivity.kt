package com.example.phoneaway

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.phoneaway.data.preferences.UserPreferences
import com.example.phoneaway.theme.PhoneAwayTheme
import com.example.phoneaway.ui.screens.HomeScreen
import com.example.phoneaway.ui.screens.auth.AuthScreen
import com.example.phoneaway.ui.screens.auth.AuthViewModel
import com.example.phoneaway.ui.screens.onboarding.OnboardingScreen
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

/**
 * App entry point.
 *
 * Flow:
 *  1. First ever launch → show Onboarding (3 pages)
 *  2. After onboarding (or subsequent launches) → show Main app (HomeScreen)
 *  3. User taps "Sign in" from Profile tab → show AuthScreen as overlay
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var userPreferences: UserPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Check onboarding status synchronously on the main thread (fast DataStore read).
        val hasSeenOnboarding = runBlocking {
            userPreferences.hasSeenOnboarding.first()
        }

        setContent {
            PhoneAwayTheme {
                // Track whether to show onboarding or auth overlay
                var showOnboarding by remember { mutableStateOf(!hasSeenOnboarding) }
                var showAuth by remember { mutableStateOf(false) }

                val authViewModel: AuthViewModel = hiltViewModel()
                val authState by authViewModel.uiState.collectAsState()

                AnimatedContent(
                    targetState = showOnboarding,
                    transitionSpec = {
                        fadeIn(tween(400)) togetherWith fadeOut(tween(300))
                    },
                    label = "root_transition",
                ) { onboarding ->
                    if (onboarding) {
                        OnboardingScreen(
                            onFinish = {
                                runBlocking { userPreferences.setHasSeenOnboarding(true) }
                                showOnboarding = false
                            }
                        )
                    } else {
                        // Main app shell
                        HomeScreen(
                            onShowAuth = { showAuth = true },
                        )

                        // Auth overlay sheet
                        if (showAuth) {
                            AuthScreen(
                                isLoading      = authState.isLoading,
                                errorMessage   = authState.errorMessage,
                                onGoogleSignIn = {
                                    authViewModel.signInWithGoogle(this@MainActivity)
                                },
                                onEmailSignIn  = { email, pw, isSignUp ->
                                    authViewModel.signInWithEmail(email, pw, isSignUp)
                                },
                                onAnonymousSignIn = {
                                    showAuth = false
                                },
                            )
                            // Dismiss auth once signed in
                            if (!authState.isAnonymous && authState.isSignedIn) {
                                showAuth = false
                            }
                        }
                    }
                }
            }
        }
    }
}
