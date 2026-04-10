package com.volkswagen.androidfrontend

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    emergencyContactHandler: EmergencyContactHandler,
    toggleUIButtonsVisibility: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val sharedPreferences = remember { context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE) }
    var userFirstName by remember { mutableStateOf(sharedPreferences.getString(USER_FIRST_NAME_KEY, "") ?: "") }
    var userLastName by remember { mutableStateOf(sharedPreferences.getString(USER_LAST_NAME_KEY, "") ?: "") }
    var emergencyFirstName by remember { mutableStateOf(sharedPreferences.getString(EMERGENCY_FIRST_NAME_KEY, "") ?: "") }
    var emergencyLastName by remember { mutableStateOf(sharedPreferences.getString(EMERGENCY_LAST_NAME_KEY, "") ?: "") }
    var phoneNumber by remember { mutableStateOf(sharedPreferences.getString(EMERGENCY_PHONE_NUMBER_KEY, "") ?: "") }
    var isUserFirstNameValid by remember { mutableStateOf(userFirstName.isNotBlank()) }
    var isUserLastNameValid by remember { mutableStateOf(userLastName.isNotBlank()) }
    var isEmergencyFirstNameValid by remember { mutableStateOf(emergencyFirstName.isNotBlank()) }
    var isEmergencyLastNameValid by remember { mutableStateOf(emergencyLastName.isNotBlank()) }
    var isPhoneNumberValid by remember { mutableStateOf(phoneNumber.isNotBlank()) }

    val isSaveEnabled = isUserFirstNameValid && isUserLastNameValid && isEmergencyFirstNameValid && isEmergencyLastNameValid && isPhoneNumberValid

    val darkBlue = Color(0xFF001E50)
    val lightGray = Color(0xFFD3D3D3)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick ={ onNavigateBack()
                        toggleUIButtonsVisibility(true)
                        setWeatherDataVisibilityForSettings(true)
                    }) {
                        Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = darkBlue
                )
            )
        },
        content = { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp, vertical = 24.dp)
                    .background(lightGray),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Text(
                    text = "Personal Contact Information",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, fontSize = 24.sp),
                    color = darkBlue,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                OutlinedTextField(
                    value = userFirstName,
                    onValueChange = {
                        userFirstName = it
                        isUserFirstNameValid = it.isNotBlank()
                    },
                    label = { Text("First Name *", color = darkBlue) }, // Indicate required
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = darkBlue),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = darkBlue,
                        unfocusedTextColor = darkBlue,
                        focusedBorderColor = darkBlue,
                        unfocusedBorderColor = Color(0xFF001437),
                        focusedLabelColor = darkBlue,
                        unfocusedLabelColor = Color(0xFF001437),
                        cursorColor = darkBlue
                    )
                )
                OutlinedTextField(
                    value = userLastName,
                    onValueChange = {
                        userLastName = it
                        isUserLastNameValid = it.isNotBlank()
                    },
                    label = { Text("Last Name *", color = darkBlue) }, // Indicate required
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = darkBlue),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = darkBlue,
                        unfocusedTextColor = darkBlue,
                        focusedBorderColor = darkBlue,
                        unfocusedBorderColor = darkBlue,
                        focusedLabelColor = darkBlue,
                        unfocusedLabelColor = Color(0xFF001437),
                        cursorColor = darkBlue
                    )
                )
                Text(
                    text = "Emergency Contact Information",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, fontSize = 24.sp),
                    color = darkBlue,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                OutlinedTextField(
                    value = emergencyFirstName,
                    onValueChange = {
                        emergencyFirstName = it
                        isEmergencyFirstNameValid = it.isNotBlank()
                    },
                    label = { Text("First Name *", color = darkBlue) }, // Indicate required
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = darkBlue),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = darkBlue,
                        unfocusedTextColor = darkBlue,
                        focusedBorderColor = darkBlue,
                        unfocusedBorderColor = Color(0xFF001437),
                        focusedLabelColor = darkBlue,
                        unfocusedLabelColor = Color(0xFF001437),
                        cursorColor = darkBlue
                    )
                )
                OutlinedTextField(
                    value = emergencyLastName,
                    onValueChange = {
                        emergencyLastName = it
                        isEmergencyLastNameValid = it.isNotBlank()
                    },
                    label = { Text("Last Name *", color = darkBlue) }, // Indicate required
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = darkBlue),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = darkBlue,
                        unfocusedTextColor = darkBlue,
                        focusedBorderColor = darkBlue,
                        unfocusedBorderColor = darkBlue,
                        focusedLabelColor = darkBlue,
                        unfocusedLabelColor = Color(0xFF001437),
                        cursorColor = darkBlue
                    )
                )
                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = {
                        phoneNumber = it
                        isPhoneNumberValid = it.isNotBlank()
                    },
                    label = { Text("Phone Number *", color = darkBlue) }, // Indicate required
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = darkBlue),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = darkBlue,
                        unfocusedTextColor = darkBlue,
                        focusedBorderColor = darkBlue,
                        unfocusedBorderColor = Color(0xFF001437),
                        focusedLabelColor = darkBlue,
                        unfocusedLabelColor = Color(0xFF001437),
                        cursorColor = darkBlue
                    )
                )
                Button(
                    onClick = {
                        if (isSaveEnabled) {
                            val emergencyFullName = "$emergencyFirstName $emergencyLastName"
                            val userFullName = "$userFirstName $userLastName"
                            emergencyContactHandler.setEmergencyContactNumber(phoneNumber)
                            emergencyContactHandler.setEmergencyContactName(emergencyFullName)
                            emergencyContactHandler.setUserName(userFullName)

                            val editor = sharedPreferences.edit()
                            editor.putString(EMERGENCY_PHONE_NUMBER_KEY, phoneNumber)
                            editor.putString(EMERGENCY_FIRST_NAME_KEY, emergencyFirstName)
                            editor.putString(EMERGENCY_LAST_NAME_KEY, emergencyLastName)
                            editor.putString(USER_FIRST_NAME_KEY, userFirstName)
                            editor.putString(USER_LAST_NAME_KEY, userLastName)
                            editor.apply()
                            toggleUIButtonsVisibility(true)
                            setWeatherDataVisibilityForSettings(true)
                            Toast.makeText(context, "Contact info saved!", Toast.LENGTH_SHORT).show()
                            onNavigateBack()
                        } else {
                            Toast.makeText(context, "Please fill in all required fields.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = isSaveEnabled, // Disable button if not all fields are valid
                    colors = ButtonDefaults.buttonColors(containerColor = darkBlue)
                ) {
                    Text("Save", color = Color.White)
                }
            }
        }
    )
}

// Define keys for SharedPreferences
const val EMERGENCY_PHONE_NUMBER_KEY = "emergency_phone_number"
const val EMERGENCY_FIRST_NAME_KEY = "emergency_first_name"
const val EMERGENCY_LAST_NAME_KEY = "emergency_last_name"
const val USER_FIRST_NAME_KEY = "user_first_name"
const val USER_LAST_NAME_KEY = "user_last_name"
