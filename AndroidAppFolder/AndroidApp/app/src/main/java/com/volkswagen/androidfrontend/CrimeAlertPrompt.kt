import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.composables.icons.lucide.Lucide
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.MessageCircleWarning
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import com.volkswagen.androidfrontend.R

val vwFontFamily = FontFamily(
    Font(R.font.vwtext_regular, FontWeight.Normal),
    Font(R.font.vwtext_bold, FontWeight.SemiBold),
    Font(R.font.vwhead_regular, FontWeight.Medium),
    Font(R.font.vwhead_bold, FontWeight.Bold),
)

val VWAppTheme = @Composable { content: @Composable () -> Unit ->
    MaterialTheme(
        typography = Typography(
            headlineMedium = TextStyle(
                fontFamily = vwFontFamily,
                fontWeight = FontWeight.Bold
            ),
            titleMedium = TextStyle(
                fontFamily = vwFontFamily,
                fontWeight = FontWeight.SemiBold
            ),
            bodyLarge = TextStyle(
                fontFamily = vwFontFamily,
                fontWeight = FontWeight.Normal
            ),
            labelMedium = TextStyle(
                fontFamily = vwFontFamily,
                fontWeight = FontWeight.Medium
            )
        ),
        content = content
    )
}


@Composable
fun CrimeAlertPrompt(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    VWAppTheme {


        Dialog(
            onDismissRequest = onCancel,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        )
        {

            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color(0xFF963D3D).copy(alpha = 0.6f))
            ) {
                Column( // Content within the Dialog
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Spacer(modifier = Modifier.height(50.dp))
                        Icon(
                            imageVector = Icons.Outlined.Warning,
                            contentDescription = "report",
                            tint = Color.White,
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(80.dp)
                        )
                        Spacer(modifier = Modifier.height(38.dp))
                        Text(
                            title,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 36.sp,
                            textAlign = TextAlign.Center
                        )


                        Spacer(modifier = Modifier.height(20.dp))
                        Text(message, fontSize = 20.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(57.dp)) // Spacing

                    Button( // Reroute Button
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF499B61)),
                        modifier = Modifier
                            .width(377.dp)
                            .height(85.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("REROUTE ME", fontSize = 40.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(58.dp))

                    Button( // Stay on Path Button
                        onClick = onCancel,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFA44343)),
                        modifier = Modifier
                            .width(377.dp)
                            .height(85.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("STAY ON THIS PATH", fontSize = 34.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun CrimeAlertPromptPreview() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.8f)
            .background(Color(0xFF963D3D).copy(alpha = 0.8f))
            .padding(24.dp),
        contentAlignment = Alignment.Center // Center the content
    ) {
        CrimeAlertPrompt(
            title = "AN ONGOING CRIME SCENE HAS BEEN DETECTED NEAR/ON YOUR PATH.",
            message = "Please proceed with caution.",
            onConfirm = {},
            onCancel = {}

        )
    }
}