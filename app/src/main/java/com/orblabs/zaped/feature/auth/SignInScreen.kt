package com.orblabs.zaped.feature.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orblabs.zaped.components.ZapedButtonPrimary
import com.orblabs.zaped.components.ZapedButtonStroke
import com.orblabs.zaped.components.ZapedButtonGhost
import com.orblabs.zaped.BuildConfig
import androidx.compose.ui.platform.LocalContext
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
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var googleError by remember { mutableStateOf<String?>(null) }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Welcome Back",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = "Sign in to continue to Zaped",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        val shownError = errorMessage ?: googleError
        if (!shownError.isNullOrBlank()) {
            Text(
                text = shownError,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        )

        ZapedButtonPrimary(
            onClick = { onSignIn(email, password) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = LocalContentColor.current,
                    strokeWidth = 2.dp,
                )
            } else {
                Text(text = "Sign In", fontSize = 16.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        ZapedButtonStroke(
            onClick = {
                coroutineScope.launch {
                    googleError = null
                    when (val result = GoogleSignInHelper.signInWithGoogle(
                        context = context,
                        serverClientId = BuildConfig.GOOGLE_CLIENT_ID
                    )) {
                        is GoogleSignInResult.Success -> onGoogleSignIn(result.idToken)
                        is GoogleSignInResult.Failure -> googleError = result.message
                        GoogleSignInResult.Cancelled -> Unit
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(text = "Continue with Google", fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        ZapedButtonGhost(
            onClick = onNavigateToSignUp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Don't have an account? Sign up")
        }
    }
}
