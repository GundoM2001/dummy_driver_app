package com.example.onboardingapp.presentation.login

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.onboardingapp.R

val LatoBold = FontFamily(Font(R.font.lato_bold, FontWeight.Bold))
val LatoRegular = FontFamily(Font(R.font.lato, FontWeight.Normal))
val ActiveColor = Color(0xFF05A9CA)

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit = {},
    onGoToRegister: () -> Unit = {},
    viewModel: LoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onLoginSuccess()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(uiState.resetMessage) {
        uiState.resetMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    LoginContent(
        uiState = uiState,
        onEmailChange = viewModel::onEmailChanged,
        onPasswordChange = viewModel::onPasswordChanged,
        onLoginClick = viewModel::login,
        onGoToRegisterClick = onGoToRegister,
        onResetPasswordClick = { viewModel.toggleResetDialog(true) },
        onResetEmailChange = viewModel::onResetEmailChanged,
        onDismissResetDialog = { viewModel.toggleResetDialog(false) },
        onConfirmResetDialog = viewModel::sendPasswordReset
    )
}

@Composable
fun LoginContent(
    uiState: LoginUiState,
    onEmailChange: (String) -> Unit = {},
    onPasswordChange: (String) -> Unit = {},
    onLoginClick: () -> Unit = {},
    onGoToRegisterClick: () -> Unit = {},
    onResetPasswordClick: () -> Unit = {},
    onResetEmailChange: (String) -> Unit = {},
    onDismissResetDialog: () -> Unit = {},
    onConfirmResetDialog: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Welcome Back!",
            fontFamily = LatoBold,
            fontWeight = FontWeight.Bold,
            fontSize = 36.sp,
            color = ActiveColor,
            modifier = Modifier.padding(bottom = 60.dp)
        )

        OutlinedTextField(
            value = uiState.emailInput,
            onValueChange = onEmailChange,
            label = { Text("Email", fontFamily = LatoRegular) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ActiveColor,
                focusedLabelColor = ActiveColor
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp)
        )

        OutlinedTextField(
            value = uiState.passwordInput,
            onValueChange = onPasswordChange,
            label = { Text("Password", fontFamily = LatoRegular) },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ActiveColor,
                focusedLabelColor = ActiveColor
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        )

        if (uiState.isLoading) {
            CircularProgressIndicator(
                color = ActiveColor,
                modifier = Modifier
                    .size(36.dp)
                    .padding(bottom = 16.dp)
            )
        }

        Button(
            onClick = onLoginClick,
            colors = ButtonDefaults.buttonColors(containerColor = ActiveColor),
            modifier = Modifier
                .width(300.dp)
                .height(60.dp)
        ) {
            Text("Login", fontSize = 22.sp, fontFamily = LatoBold)
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(onClick = onResetPasswordClick) {
            Text("I forgot my password", color = ActiveColor, fontFamily = LatoRegular)
        }

        TextButton(onClick = onGoToRegisterClick) {
            Text("I don't have an account", color = ActiveColor, fontFamily = LatoRegular)
        }
    }

    if (uiState.showResetDialog) {
        AlertDialog(
            onDismissRequest = onDismissResetDialog,
            title = { Text("Reset Password", fontFamily = LatoBold) },
            text = {
                Column {
                    Text("Enter your email address to receive the reset link", fontFamily = LatoRegular)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = uiState.resetEmailInput,
                        onValueChange = onResetEmailChange,
                        label = { Text("Email", fontFamily = LatoRegular) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = onConfirmResetDialog) {
                    Text("Reset password", color = ActiveColor)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissResetDialog) {
                    Text("Never mind", color = Color.Gray)
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    LoginContent(uiState = LoginUiState())
}
