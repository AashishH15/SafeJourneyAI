package com.volkswagen.androidfrontend
import androidx.compose.material3.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
/*
SAFE WALK: Layout for warning alert dialogs
 */
@Composable
fun SafeWalkScreenLayout(
    content: @Composable () -> Unit,
    showDialogRed: Boolean,
    showDialogYellow: Boolean,
    onDismissRequestRed: () -> Unit,
    onDismissRequestYellow: () -> Unit,
    dialogContentRed: @Composable () -> Unit,
    dialogContentYellow: @Composable () -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(238.dp)
                    .weight(1f)
                    .background(Color.Blue.copy(alpha = 0f))
            ) {
                Box(Modifier.background(Color.Transparent)){
                    content() // Display the map
                }
            }
        }

        if (showDialogRed) {
            Dialog(onDismissRequest = onDismissRequestRed, properties = DialogProperties(usePlatformDefaultWidth = false)) {
                dialogContentRed() // Display the dialog content
            }
        }
        if (showDialogYellow) {
            Dialog(onDismissRequest = onDismissRequestYellow, properties = DialogProperties(usePlatformDefaultWidth = false)) {
                dialogContentYellow()
            }
        }
    }
}

@Composable
fun SafeWalkPromptRed(
    title: String,
    message: String,
    timeoutSeconds: Int,
    onEndRoute: () -> Unit,
    onCancelCall: () -> Unit,
    onTimeout: () -> Unit
) {
    var timeLeft by remember { mutableIntStateOf(timeoutSeconds) } // Use state for time left
    LaunchedEffect(key1 = true) { // Start the timer when the dialog appears
        while (timeLeft > 0) {
            delay(1000) // Wait for 1 second
            timeLeft--
        }
        onTimeout() // Call onTimeout when the timer finishes
    }
    AlertDialog(
        onDismissRequest = onCancelCall, // Dismiss on outside click
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth() // Important for centering
            )
            { Text(message, color = Color.White)
                Spacer(modifier = Modifier.height(20.dp))

                // Timer Display
                Text(
                    text = if (timeLeft > 0) "$timeLeft secs" else "contacting emergency contact...",
                    color = Color.White,
                    style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold), // Style the timer
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )}
               },

        tonalElevation = 0.dp, // 0 = solid color
        containerColor = Color(0xFFA44343).copy(alpha = 0.8f),
        confirmButton = {
            Button(
                onClick = onCancelCall,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBC1B1B)),
                modifier = Modifier.width(288.dp)
                    .height(49.dp)
            )

            {
                Text("Cancel call")
            }
        }
    )
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SafeWalkPromptYellow(
    title: String,
    message: String,
    timeoutSeconds: Int,
    onEndRoute: () -> Unit,
    onContactEmergency: () -> Unit,
    onDismissRequest: () -> Unit,
    onTimeout: () -> Unit,
    onAddTime: (Int) -> Unit
) {
    var timeLeft by remember { mutableIntStateOf(timeoutSeconds) }
    var initialTimeout by remember { mutableIntStateOf(timeoutSeconds) } // Store initial timeout
    var expanded by remember { mutableStateOf(false) }
    var selectedMinutes by remember { mutableStateOf(5) }
    var showAddTimeButton by remember { mutableStateOf(true) }
    var coroutineScope = rememberCoroutineScope()

    val minutesToAddOptions = listOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10)

    LaunchedEffect(key1 = true) {
        while (timeLeft > 0) {
            delay(1000)
            timeLeft--
        }
        onTimeout()
    }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = Modifier.width(378.dp).height(240.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth())
            }

        },
        text = {
            Column(modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text(message, color = Color.White, modifier = Modifier.align(Alignment.CenterHorizontally))
                Row {
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = it },
                        modifier = Modifier.width(87.dp)) {
                        TextField(
                            modifier = Modifier
                                .menuAnchor()
                                .clickable { expanded = true }
                                .wrapContentWidth(),
                            value = "$selectedMinutes",
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            colors = ExposedDropdownMenuDefaults.textFieldColors(),
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            minutesToAddOptions.forEach { minutes ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            minutes.toString(),
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                    },
                                    onClick = {
                                        selectedMinutes = minutes
                                        expanded = false
//                                        initialTimeout += seconds // Add to the initial timeout
                                         // Reset timeLeft based on the new initialTimeout
                                    },
                                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                                )
                            }
                        }
                    }
                    Text (
                        text = "minutes",
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                    Spacer(Modifier.width(6.dp))
                    Button(
                        onClick = { coroutineScope.launch { timeLeft += selectedMinutes }
                                  onAddTime(selectedMinutes)},
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFcE97D25)),
                        modifier = Modifier.width(85.dp).height(50.dp)
                        ){
                        Text("add")
                    }
                }
                // Alert Emergency Contact
                Text(
                    text = "Alert emergency contact",
                    style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        tonalElevation = 0.dp,
        containerColor = Color(0xFFF6BD16).copy(alpha = 0.8f),
        confirmButton = {
            Button(
                onClick = onContactEmergency,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Alert emergency contact",
                    textAlign = TextAlign.Center,
                    textDecoration = TextDecoration.Underline)
            }
        }
    )
}