package com.example.pet.screens

import android.util.Patterns
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pet.R
import com.example.pet.components.CustomInputField
import com.example.pet.ui.theme.BackgroundBlue
import com.example.pet.ui.theme.ButtonDarkBlue
import com.example.pet.ui.theme.PawBeige
import com.example.pet.ui.theme.PetTheme
import com.example.pet.ui.viewmodel.AuthViewModel

@Composable
fun UserLoginScreen(
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel? = if (LocalInspectionMode.current) null else viewModel(),
    onBackClick: () -> Unit = {},
    onLoginClick: (String, String) -> Boolean = { _, _ -> false },
    onLoginSuccess: () -> Unit = {}
) {
    BackHandler {
        onBackClick()
    }

    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var isPasswordVisible by rememberSaveable { mutableStateOf(false) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var dialogMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var isSuccessDialog by rememberSaveable { mutableStateOf(false) }

    val fillFieldsError = stringResource(id = R.string.fill_all_fields)
    val firebaseMessage = authViewModel?.authMessage?.collectAsState()?.value

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundBlue),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 56.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = stringResource(id = R.string.step_2_of_4),
                fontSize = 18.sp,
                fontWeight = FontWeight.Normal,
                color = ButtonDarkBlue
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(id = R.string.user_login),
                fontSize = 32.sp,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Normal,
                color = ButtonDarkBlue
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Progress bar (2/4 filled = 50%)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(RoundedCornerShape(100))
                    .background(Color.White)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.50f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(100))
                        .background(PawBeige)
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CustomInputField(
                    value = email,
                    onValueChange = {
                        email = it
                        errorMessage = null
                    },
                    placeholder = stringResource(id = R.string.email),
                    keyboardType = KeyboardType.Email
                )

                CustomInputField(
                    value = password,
                    onValueChange = {
                        password = it
                        errorMessage = null
                    },
                    placeholder = stringResource(id = R.string.password),
                    isPassword = true,
                    isPasswordVisible = isPasswordVisible,
                    onTogglePasswordVisibility = { isPasswordVisible = !isPasswordVisible }
                )
            }

            val displayError = errorMessage ?: firebaseMessage?.takeIf { it != "Успішний вхід" }

            displayError?.let { error ->
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(36.dp))

            Button(
                onClick = {
                    if (email.isBlank() || password.isBlank()) {
                        errorMessage = fillFieldsError
                    } else {
                        errorMessage = null
                        if (authViewModel != null) {
                            authViewModel.login(email.trim(), password) {
                                onLoginClick(email.trim(), password)
                                onLoginSuccess()
                            }
                        } else {
                            if (onLoginClick(email.trim(), password)) {
                                onLoginSuccess()
                            }
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ButtonDarkBlue,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.login_button),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Normal
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            val annotatedText = buildAnnotatedString {
                append(stringResource(id = R.string.forgot_password))
                append(" ")
                withStyle(
                    style = SpanStyle(
                        fontStyle = FontStyle.Italic,
                        textDecoration = TextDecoration.Underline,
                        fontWeight = FontWeight.Normal
                    )
                ) {
                    append(stringResource(id = R.string.recover))
                }
            }

            Text(
                text = annotatedText,
                fontSize = 16.sp,
                color = ButtonDarkBlue,
                modifier = Modifier.clickable {
                    val trimmedEmail = email.trim()
                    when {
                        trimmedEmail.isBlank() -> {
                            errorMessage = "Будь ласка, введіть електронну пошту для відновлення пароля"
                        }
                        !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches() -> {
                            errorMessage = "Будь ласка, введіть коректну електронну пошту"
                        }
                        else -> {
                            errorMessage = null
                            if (authViewModel != null) {
                                authViewModel.resetPassword(trimmedEmail) { isSuccess, message ->
                                    isSuccessDialog = isSuccess
                                    dialogMessage = message
                                }
                            } else {
                                isSuccessDialog = true
                                dialogMessage = "Лист для відновлення пароля надіслано на вашу електронну пошту."
                            }
                        }
                    }
                }
            )
        }
    }

    dialogMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { dialogMessage = null },
            title = {
                Text(
                    text = if (isSuccessDialog) "Успіх" else "Помилка",
                    color = ButtonDarkBlue,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(text = msg, color = ButtonDarkBlue)
            },
            confirmButton = {
                TextButton(onClick = { dialogMessage = null }) {
                    Text(text = "OK", color = ButtonDarkBlue)
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun UserLoginScreenPreview() {
    PetTheme {
        UserLoginScreen()
    }
}
