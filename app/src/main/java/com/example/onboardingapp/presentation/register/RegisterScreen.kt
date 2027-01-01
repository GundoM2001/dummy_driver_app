package com.example.onboardingapp.presentation.register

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
fun RegisterScreen(
    onRegisterSuccess: () -> Unit = {},
    onGoToLogin: () -> Unit = {},
    viewModel: RegisterViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            Toast.makeText(context, "Registration Complete", Toast.LENGTH_SHORT).show()
            onRegisterSuccess()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    RegisterContent(
        uiState = uiState,
        onFirstNameChange = viewModel::onFirstNameChange,
        onLastNameChange = viewModel::onLastNameChange,
        onCellNoChange = viewModel::onCellNoChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        onRegisterClick = viewModel::register,
        onGoToLoginClick = onGoToLogin
    )
}

@Composable
fun RegisterContent(
    uiState: RegisterUiState,
    onFirstNameChange: (String) -> Unit = {},
    onLastNameChange: (String) -> Unit = {},
    onCellNoChange: (String) -> Unit = {},
    onEmailChange: (String) -> Unit = {},
    onPasswordChange: (String) -> Unit = {},
    onConfirmPasswordChange: (String) -> Unit = {},
    onRegisterClick: () -> Unit = {},
    onGoToLoginClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Welcome!",
            fontFamily = LatoBold,
            fontWeight = FontWeight.Bold,
            fontSize = 36.sp,
            color = ActiveColor,
            modifier = Modifier.padding(bottom = 20.dp)
        )

        OutlinedTextField(
            value = uiState.firstNameInput,
            onValueChange = onFirstNameChange,
            label = { Text("First Name", fontFamily = LatoRegular) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ActiveColor, focusedLabelColor = ActiveColor),
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        )

        OutlinedTextField(
            value = uiState.lastNameInput,
            onValueChange = onLastNameChange,
            label = { Text("Last Name", fontFamily = LatoRegular) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ActiveColor, focusedLabelColor = ActiveColor),
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        )

        OutlinedTextField(
            value = uiState.cellNoInput,
            onValueChange = onCellNoChange,
            label = { Text("Cell Number", fontFamily = LatoRegular) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ActiveColor, focusedLabelColor = ActiveColor),
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        )

        OutlinedTextField(
            value = uiState.emailInput,
            onValueChange = onEmailChange,
            label = { Text("Email", fontFamily = LatoRegular) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ActiveColor, focusedLabelColor = ActiveColor),
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        )

        OutlinedTextField(
            value = uiState.passwordInput,
            onValueChange = onPasswordChange,
            label = { Text("Password", fontFamily = LatoRegular) },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ActiveColor, focusedLabelColor = ActiveColor),
            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
        )

        Text(
            text = "Your password must have at least one capital letter, one number and one special character",
            fontSize = 12.sp,
            fontFamily = LatoRegular,
            color = Color(0xFFA0A0A0),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        OutlinedTextField(
            value = uiState.confirmPasswordInput,
            onValueChange = onConfirmPasswordChange,
            label = { Text("Confirm Password", fontFamily = LatoRegular) },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ActiveColor, focusedLabelColor = ActiveColor),
            modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
        )

        if (uiState.isLoading) {
            CircularProgressIndicator(color = ActiveColor, modifier = Modifier.size(36.dp).padding(bottom = 12.dp))
        }

        Button(
            onClick = onRegisterClick,
            colors = ButtonDefaults.buttonColors(containerColor = ActiveColor),
            modifier = Modifier.width(300.dp).height(60.dp)
        ) {
            Text("Register", fontSize = 22.sp, fontFamily = LatoBold)
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(onClick = onGoToLoginClick) {
            Text("I already have an account", color = ActiveColor, fontFamily = LatoRegular)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    RegisterContent(uiState = RegisterUiState())
}
