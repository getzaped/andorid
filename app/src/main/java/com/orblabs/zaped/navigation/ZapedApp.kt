package com.orblabs.zaped.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.orblabs.zaped.auth.model.AuthState
import com.orblabs.zaped.feature.auth.SignInScreen
import com.orblabs.zaped.feature.auth.SignInViewModel
import com.orblabs.zaped.feature.auth.SignUpScreen
import com.orblabs.zaped.feature.auth.SignUpViewModel
import com.orblabs.zaped.feature.auth.WelcomeScreen
import com.orblabs.zaped.feature.settings.SettingsScreen
import com.orblabs.zaped.feature.settings.SettingsViewModel

/**
 * Root of the app's navigation, wired to [MainActivity].
 *
 * Navigation is a reaction to [AuthState]:
 * - `Authenticated` -> the back stack is replaced by [ZapedNavKey.Main]
 * - `Unauthenticated` -> the back stack is replaced by [ZapedNavKey.Welcome]
 * - `Loading` -> a loader is shown and no back stack is composed
 */
@Composable
fun ZapedApp(modifier: Modifier = Modifier) {
    val rootViewModel: RootViewModel = hiltViewModel()
    val authState by rootViewModel.authState.collectAsStateWithLifecycle()

    ZapedNavHost(authState = authState, modifier = modifier)
}

@Composable
private fun ZapedNavHost(authState: AuthState, modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(startDestination(authState))

    // Swap the whole stack on auth flow changes (login/logout), following the
    // documented Nav3 pattern of clear() + add() for root transitions.
    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.Authenticated -> {
                backStack.clear()
                backStack.add(ZapedNavKey.Main)
            }

            is AuthState.Unauthenticated -> {
                backStack.clear()
                backStack.add(ZapedNavKey.Welcome)
            }

            else -> Unit
        }
    }

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = { backStack.removeLastOrNull() },
        transitionSpec = {
            slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(300)
            ) togetherWith slideOutHorizontally(
                targetOffsetX = { -it },
                animationSpec = tween(300)
            )
        },
        popTransitionSpec = {
            slideInHorizontally(
                initialOffsetX = { -it },
                animationSpec = tween(300)
            ) togetherWith slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(300)
            )
        },
        predictivePopTransitionSpec = {
            slideInHorizontally(
                initialOffsetX = { -it },
                animationSpec = tween(300)
            ) togetherWith slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(300)
            )
        },
        entryProvider = entryProvider {
            entry<ZapedNavKey.Welcome> {
                WelcomeScreen(
                    onNavigateToSignUp = { 
                        backStack.removeAll { it == ZapedNavKey.SignUp }
                        backStack.add(ZapedNavKey.SignUp) 
                    },
                )
            }

            entry<ZapedNavKey.SignIn> {
                val viewModel: SignInViewModel = hiltViewModel()
                val state by viewModel.authState.collectAsStateWithLifecycle()
                val errorMessage = (state as? AuthState.Error)?.message
                SignInScreen(
                    isLoading = state is AuthState.Loading,
                    errorMessage = errorMessage,
                    onSignIn = viewModel::login,
                    onGoogleSignIn = viewModel::loginWithGoogle,
                    onNavigateToSignUp = { 
                        backStack.removeAll { it == ZapedNavKey.SignUp }
                        backStack.add(ZapedNavKey.SignUp) 
                    },
                )
            }

            entry<ZapedNavKey.SignUp> {
                val viewModel: SignUpViewModel = hiltViewModel()
                val state by viewModel.authState.collectAsStateWithLifecycle()
                val errorMessage = (state as? AuthState.Error)?.message
                SignUpScreen(
                    isLoading = state is AuthState.Loading,
                    errorMessage = errorMessage,
                    onSignUp = viewModel::signup,
                    onGoogleSignUp = viewModel::loginWithGoogle,
                    onNavigateToSignIn = { 
                        backStack.removeAll { it == ZapedNavKey.SignIn }
                        backStack.add(ZapedNavKey.SignIn) 
                    },
                )
            }

            entry<ZapedNavKey.Main> {
                MainScreen(onOpenSettings = { backStack.add(MainNavKey.Settings) })
            }

            entry<MainNavKey.Settings> {
                val viewModel: SettingsViewModel = hiltViewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                SettingsScreen(
                    uiState = uiState,
                    onThemeChange = viewModel::updateTheme,
                    onBack = { backStack.removeAt(backStack.lastIndex) },
                    onLogout = viewModel::logout
                )
            }
        },
    )
}

/**
 * Initial destination for the back stack, derived from the resolved auth
 * state (never called with [AuthState.Loading] — see [ZapedApp]).
 */
private fun startDestination(authState: AuthState): NavKey = when (authState) {
    is AuthState.Authenticated -> ZapedNavKey.Main
    else -> ZapedNavKey.Welcome
}
