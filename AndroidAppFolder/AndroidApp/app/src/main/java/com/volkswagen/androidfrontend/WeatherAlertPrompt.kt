package com.volkswagen.androidfrontend
import androidx.compose.material3.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.res.stringResource
import com.composables.icons.lucide.* // Import all Lucide icons

@Composable
fun WeatherAlertPrompt(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit

) {
    AlertDialog(
        onDismissRequest = onCancel, // Dismiss on outside click
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon (
                    imageVector = Lucide.Snowflake,
                    contentDescription = "snowflake icon",
                    tint = Color.White,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(title, color = Color.White, fontWeight = FontWeight.Bold)
            }
                },
        text = { Text(message, color = Color.White) },

        tonalElevation = 0.dp, // 0 = solid color
        containerColor = Color(0xFF001E50).copy(alpha = 0.6f),
        dismissButton = {
            Button(
                onClick = onCancel,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFA44343)),
                modifier = Modifier.width(123.dp)
                    .height(35.dp))
            {
                Text("No")
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF499B61)),
                modifier = Modifier.width(123.dp)
                                   .height(35.dp)
            )

            {
                Text("Yes")
            }
        }
    )
}

@PreviewLightDark
@Composable
private fun WeatherAlertPromptPreview() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.8f)
            .background(Color.White)
            .padding(24.dp),
        contentAlignment = Alignment.Center // Center the content
    ) {
        WeatherAlertPrompt(
            title = "Weather Alert",
            message = "Snow detected in route ahead. Would you lke to be rerouted?",
            onConfirm = {},
            onCancel = {}

        )
    }
}