package com.orblabs.zaped.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orblabs.zaped.BuildConfig
import com.orblabs.zaped.components.ZapedButtonGhost
import com.orblabs.zaped.components.ZapedButtonGoogle
import com.orblabs.zaped.components.ZapedButtonPrimary
import com.orblabs.zaped.components.ZapedHeaderLogo
import com.orblabs.zaped.components.ZapedTextField
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.ZapedTheme
import kotlinx.coroutines.launch

@Composable
fun SignInScreen(
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onSignIn: (email: String, pass: String) -> Unit,
    onGoogleSignIn: (idToken: String) -> Unit,
    onNavigateToSignUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val zc = LocalZapedColors.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var googleError by remember { mutableStateOf<String?>(null) }
    var isGoogleLoading by remember { mutableStateOf(false) }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(zc.bgWhite0)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.padding(bottom = 24.dp)
        ) {
            ZapedHeaderLogo(size = 45.dp)

            Text(
                text = "Welcome Back",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 24.sp,
                    lineHeight = 32.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = zc.textStrong950,
                textAlign = TextAlign.Center
            )
        }

        val shownError = errorMessage ?: googleError
        if (!shownError.isNullOrBlank()) {
            Text(
                text = shownError,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        // Input Fields
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            ZapedTextField(
                value = email,
                onValueChange = { email = it },
                label = "Email",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )

            ZapedTextField(
                value = password,
                onValueChange = { password = it },
                label = "Password",
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )
        }

        // Actions
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            ZapedButtonPrimary(
                onClick = { onSignIn(email, password) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = LocalContentColor.current,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(
                        text = "Sign in",
                        style = MaterialTheme.typography.titleSmall,
                        color = zc.textOnAccent
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = zc.strokeSoft200,
                    thickness = 1.dp
                )
                Text(
                    text = "OR",
                    style = MaterialTheme.typography.labelSmall,
                    color = zc.textSub600,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = zc.strokeSoft200,
                    thickness = 1.dp
                )
            }

            ZapedButtonGoogle(
                onClick = {
                    coroutineScope.launch {
                        googleError = null
                        isGoogleLoading = true
                        try {
                            when (val result = GoogleSignInHelper.signInWithGoogle(
                                context = context,
                                serverClientId = BuildConfig.GOOGLE_CLIENT_ID
                            )) {
                                is GoogleSignInResult.Success -> onGoogleSignIn(result.idToken)
                                is GoogleSignInResult.Failure -> googleError = result.message
                                GoogleSignInResult.Cancelled -> Unit
                            }
                        } finally {
                            isGoogleLoading = false
                        }
                    }
                },
                isLoading = isGoogleLoading,
                text = "Continue with Google",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            )

            ZapedButtonGhost(
                onClick = onNavigateToSignUp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Don't have an account? ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = zc.textSub600
                    )
                    Text(
                        text = "Sign up",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = zc.primaryBase
                    )
                }
            }
        }
    }
}

@Composable
@Preview(showBackground = true)
fun SignInScreenPreview() {
    ZapedTheme {
        SignInScreen(
            onSignIn = { _, _ -> },
            onGoogleSignIn = {},
            onNavigateToSignUp = {}
        )
    }
}
