package com.example.onboardingapp.presentation.profile

import android.content.res.Configuration
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.onboardingapp.R
import com.example.onboardingapp.domain.model.UserProfile

val LatoBold = FontFamily(Font(R.font.lato_bold, FontWeight.Bold))
val LatoRegular = FontFamily(Font(R.font.lato, FontWeight.Normal))
val ActiveColor = Color(0xFF05A9CA)
val PenaltiesColor = Color(0xFFE03939)

@Composable
fun ProfileScreen(
    onNavigateBack: () -> Unit = {},
    onNavigateToUpdateDetails: () -> Unit = {},
    onLoggedOut: () -> Unit = {},
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.uploadProfilePicture(it) }
    }

    LaunchedEffect(uiState.isLoggedOut) {
        if (uiState.isLoggedOut) {
            onLoggedOut()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    ProfileContent(
        uiState = uiState,
        onBackClick = onNavigateBack,
        onUpdateDetailsClick = onNavigateToUpdateDetails,
        onUploadPictureClick = { imagePickerLauncher.launch("image/*") },
        onLogoutClick = viewModel::logout,
        onDeleteAccountClick = { viewModel.toggleDeleteDialog(true) },
        onDismissDeleteDialog = { viewModel.toggleDeleteDialog(false) },
        onConfirmDeleteDialog = viewModel::deleteAccount
    )
}

@Composable
fun ProfileContent(
    uiState: ProfileUiState,
    onBackClick: () -> Unit = {},
    onUpdateDetailsClick: () -> Unit = {},
    onUploadPictureClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
    onDeleteAccountClick: () -> Unit = {},
    onDismissDeleteDialog: () -> Unit = {},
    onConfirmDeleteDialog: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF0F4F3))
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Button(
            onClick = onBackClick,
            colors = ButtonDefaults.buttonColors(containerColor = ActiveColor),
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            Text("Back", fontFamily = LatoBold)
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.user_profile_icon),
                    contentDescription = "Profile Picture",
                    modifier = Modifier.size(100.dp).clip(CircleShape)
                )

                Spacer(modifier = Modifier.height(10.dp))

                TextButton(onClick = onUploadPictureClick) {
                    Text("Update profile picture", color = ActiveColor, fontFamily = LatoRegular)
                }

                Spacer(modifier = Modifier.height(10.dp))

                ProfileDetailRow(label = "First Name", value = uiState.userProfile.firstName)
                ProfileDetailRow(label = "Last Name", value = uiState.userProfile.lastName)
                ProfileDetailRow(label = "Email", value = uiState.userProfile.email)
                ProfileDetailRow(label = "Cell Number", value = uiState.userProfile.cellNo)
            }
        }

        Button(
            onClick = onUpdateDetailsClick,
            colors = ButtonDefaults.buttonColors(containerColor = ActiveColor),
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
        ) {
            Text("Update Details", fontFamily = LatoBold)
        }

        Button(
            onClick = onLogoutClick,
            colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
        ) {
            Text("Log Out", fontFamily = LatoBold)
        }

        Button(
            onClick = onDeleteAccountClick,
            colors = ButtonDefaults.buttonColors(containerColor = PenaltiesColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Delete Account", fontFamily = LatoBold)
        }
    }

    if (uiState.showDeleteDialog) {
        AlertDialog(
            onDismissRequest = onDismissDeleteDialog,
            title = { Text("Delete Account", fontFamily = LatoBold) },
            text = { Text("Are you sure you want to delete your account? This decision cannot be reversed.", fontFamily = LatoRegular) },
            confirmButton = {
                TextButton(onClick = onConfirmDeleteDialog) {
                    Text("Delete Account", color = PenaltiesColor, fontFamily = LatoBold)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDeleteDialog) {
                    Text("Cancel", color = Color.Gray, fontFamily = LatoRegular)
                }
            }
        )
    }
}

@Composable
private fun ProfileDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontFamily = LatoBold, color = Color.Gray, fontSize = 14.sp)
        Text(if (value.isEmpty()) "N/A" else value, fontFamily = LatoRegular, color = Color.Black, fontSize = 14.sp)
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    ProfileContent(
        uiState = ProfileUiState(
            userProfile = UserProfile(
                firstName = "John",
                lastName = "Doe",
                email = "john.doe@example.com",
                cellNo = "1234567890"
            )
        )
    )
}
