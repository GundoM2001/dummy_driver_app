package com.example.onboardingapp.presentation.updatedetails

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.onboardingapp.R

val LatoBold = FontFamily(Font(R.font.lato_bold, FontWeight.Bold))
val LatoRegular = FontFamily(Font(R.font.lato, FontWeight.Normal))
val ActiveColor = Color(0xFF05A9CA)

@Composable
fun UpdateDetailsScreen(
    onNavigateBack: () -> Unit = {},
    onUpdateSuccess: () -> Unit = {},
    viewModel: UpdateDetailsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            Toast.makeText(context, "Details update successful", Toast.LENGTH_SHORT).show()
            onUpdateSuccess()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    UpdateDetailsContent(
        uiState = uiState,
        onFirstNameChange = viewModel::onFirstNameChange,
        onLastNameChange = viewModel::onLastNameChange,
        onCellNoChange = viewModel::onCellNoChange,
        onEmailChange = viewModel::onEmailChange,
        onBackClick = onNavigateBack,
        onUpdateClick = viewModel::updateDetails
    )
}

@Composable
fun UpdateDetailsContent(
    uiState: UpdateDetailsUiState,
    onFirstNameChange: (String) -> Unit = {},
    onLastNameChange: (String) -> Unit = {},
    onCellNoChange: (String) -> Unit = {},
    onEmailChange: (String) -> Unit = {},
    onBackClick: () -> Unit = {},
    onUpdateClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(
            onClick = onBackClick,
            colors = ButtonDefaults.buttonColors(containerColor = ActiveColor),
            modifier = Modifier.align(Alignment.Start).padding(bottom = 20.dp)
        ) {
            Text("Back", fontFamily = LatoBold)
        }

        Text(
            text = "Update Profile",
            fontFamily = LatoBold,
            fontSize = 28.sp,
            color = ActiveColor,
            modifier = Modifier.padding(bottom = 20.dp)
        )

        OutlinedTextField(
            value = uiState.firstNameInput,
            onValueChange = onFirstNameChange,
            label = { Text("First Name", fontFamily = LatoRegular) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ActiveColor, focusedLabelColor = ActiveColor),
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
        )

        OutlinedTextField(
            value = uiState.lastNameInput,
            onValueChange = onLastNameChange,
            label = { Text("Last Name", fontFamily = LatoRegular) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ActiveColor, focusedLabelColor = ActiveColor),
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
        )

        OutlinedTextField(
            value = uiState.cellNoInput,
            onValueChange = onCellNoChange,
            label = { Text("Cell Number", fontFamily = LatoRegular) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ActiveColor, focusedLabelColor = ActiveColor),
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
        )

        OutlinedTextField(
            value = uiState.emailInput,
            onValueChange = onEmailChange,
            label = { Text("Email", fontFamily = LatoRegular) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ActiveColor, focusedLabelColor = ActiveColor),
            modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
        )

        if (uiState.isLoading) {
            CircularProgressIndicator(color = ActiveColor, modifier = Modifier.size(36.dp).padding(bottom = 16.dp))
        }

        Button(
            onClick = onUpdateClick,
            colors = ButtonDefaults.buttonColors(containerColor = ActiveColor),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Update Details", fontSize = 18.sp, fontFamily = LatoBold)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun UpdateDetailsScreenPreview() {
    UpdateDetailsContent(uiState = UpdateDetailsUiState())
}
