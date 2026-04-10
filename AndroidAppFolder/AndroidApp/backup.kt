package com.volkswagen.androidfrontend//package com.volkswagen.androidfrontend
//
//import android.media.Image
//import android.os.Bundle
//import android.security.ConfirmationPrompt
//import android.util.Log
//import androidx.compose.material3.Button
//import androidx.compose.material3.ButtonDefaults
//import androidx.activity.ComponentActivity
//import androidx.activity.compose.setContent
//import androidx.compose.foundation.background
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.Row
//import androidx.compose.foundation.layout.Spacer
//import androidx.compose.foundation.layout.fillMaxHeight
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.height
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.layout.size
//import androidx.compose.foundation.layout.width
//import androidx.compose.foundation.layout.wrapContentHeight
//import androidx.compose.foundation.layout.wrapContentWidth
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.DirectionsWalk
//import androidx.compose.material.icons.filled.Warning
//import androidx.compose.material3.Icon
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.draw.drawBehind
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.graphics.drawscope.Fill
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.unit.TextUnit
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import com.mapbox.geojson.Point
//import com.mapbox.maps.extension.compose.MapboxMap
//import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
//import kotlinx.coroutines.*
//import com.composables.icons.lucide.* // Import all Lucide icons
//import androidx.compose.foundation.Image
//import androidx.compose.material.icons.filled.ArrowDownward
//import androidx.compose.material.icons.filled.ArrowUpward
//import androidx.compose.material.icons.filled.Room
//import androidx.compose.material.icons.outlined.Circle
//import androidx.compose.ui.draw.scale
//import androidx.compose.ui.res.painterResource
//
//class MainActivity : ComponentActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContent {
//            var showSafeWalkRed by remember { mutableStateOf(false) }
//            var showSafeWalkYellow by remember { mutableStateOf(false) }
//
//
//            var topBarIndex by remember {mutableStateOf(0)}
//            var bottomBarIndex by remember {mutableStateOf(0)}
//            var bottomBarTextIndex by remember {mutableStateOf(0)}
//            var barColorIndex by remember { mutableStateOf(0) }
//            var barColors = listOf(Color(0xFF001E50).copy(alpha = 0.3f),
//                Color(0xFFF6BD16).copy(alpha = 0.3f),
//                Color(0xFFA44242).copy(alpha = 0.7f),
//                Color(0xFF001E50).copy(0.6f),
//                Color(0xFF529B50).copy(alpha = 0.5f))
//            var bottomBarText = listOf(
//                "7 (0.3 mi) min remaining",
//                "-4 (0.2 mi) min remaining",
//                "-7 (0.3 mi) min remaining",
//                "7 (0.3 mi) min remaining",
//                "Arrived."
//            )
//            MainScreenLayout(
//                content = {
//                    Box(modifier = Modifier.fillMaxSize()) {
//                        MapboxMap(
//                            Modifier
//                                .fillMaxSize(),
//                            mapViewportState = rememberMapViewportState {
//                                setCameraOptions {
//                                    zoom(13.0)
//                                    center(Point.fromLngLat(-84.483788, 42.737652))
//                                    pitch(0.0)
//                                    bearing(0.0)
//                                }
//                            },
//                        )
//                        Box(
//                            Modifier
//                                .fillMaxSize() // Make the Box fill the entire screen
//                                .clickable { // Apply the clickable to the whole screen
//                                    topBarIndex = (topBarIndex + 1) % barColors.size
//                                    bottomBarIndex = (bottomBarIndex + 1) % barColors.size
//                                    bottomBarTextIndex =
//                                        (bottomBarTextIndex + 1) % bottomBarText.size
//                                }
//                        ) {
//                            // top bar
//                            Column(modifier = Modifier.fillMaxSize()) {
//                                Box(
//                                    Modifier
//                                        .fillMaxWidth()
//                                        .height(238.dp)
//                                        .background(barColors[topBarIndex])
//                                ) {
//                                    Box(
//                                        modifier = Modifier.fillMaxSize(),
//                                        contentAlignment = Alignment.Center
//                                    ) {
//                                        Row(modifier = Modifier.fillMaxWidth().align(Alignment.TopStart),
//                                            verticalAlignment = Alignment.CenterVertically){
//                                            Image(
//                                                painter = painterResource(id = R.drawable.volkswagen_logo),
//                                                contentDescription = "Volkswagen logo",
//                                                modifier = Modifier.size(48.dp).padding(8.dp)
//                                            )
//                                            Text(text = "Safe Walk",
//                                                modifier = Modifier.align(Alignment.CenterVertically),
//                                                fontWeight = FontWeight.Bold,
//                                                fontSize = 24.sp,
//                                                color = Color(0xFF001E50))
//
//                                        }
//                                        // the icons & routing for top bar
//                                        Row (verticalAlignment = Alignment.CenterVertically,
//                                        ){
//                                            // icons for top bar
//                                            Column (horizontalAlignment = Alignment.CenterHorizontally){
//                                                Icon(
//                                                    imageVector = Icons.Outlined.Circle,
//                                                    contentDescription = "Starting point icon",
//                                                    modifier = Modifier.size(20.dp),
//                                                    tint = Color(0xFF001E50)
//                                                )
//                                                Spacer(Modifier.height(7.dp))
//                                                Image(
//                                                    painter = painterResource(id = R.drawable.arrow_down),
//                                                    contentDescription = "Arrow",
//                                                    modifier = Modifier.size(30.dp)
//                                                )
//                                                Spacer(Modifier.height(7.dp))
//                                                Icon(
//                                                    imageVector = Icons.Default.Room,
//                                                    contentDescription = "Destination icon",
//                                                    modifier = Modifier.size(24.dp),
//                                                    tint = Color(0xFF001E50)
//                                                )
//
//                                            }
//                                            Spacer(Modifier.width(10.dp))
//                                            // the routes
//                                            Column(
//                                                horizontalAlignment = Alignment.CenterHorizontally
//                                            ) {
//                                                Spacer(Modifier.height(35.dp))
//                                                Text(
//                                                    text = "Ramp 6",
//                                                    color = Color(0xFF001E50),
//
//                                                    modifier = Modifier.background(
//                                                        Color.White,
//                                                        shape = RoundedCornerShape(15.dp)
//                                                    ).width(235.dp)
//                                                        .height(48.dp)
//                                                        .wrapContentWidth(Alignment.CenterHorizontally)
//                                                        .wrapContentHeight(Alignment.CenterVertically)
//                                                )
//                                                Spacer(Modifier.height(20.dp))
////                                                Row {
//                                                Text(
//                                                    text = "Raising Canes",
//                                                    color = Color(0xFF001E50),
//                                                    modifier = Modifier.background(
//                                                        Color.White,
//                                                        shape = RoundedCornerShape(15.dp)
//                                                    ).width(235.dp)
//                                                        .height(48.dp)
//                                                        .wrapContentWidth(Alignment.CenterHorizontally)
//                                                        .wrapContentHeight(Alignment.CenterVertically)
//                                                )
////                                                    Image(
////                                                        painter = painterResource(id = R.drawable.arrow_down),
////                                                        contentDescription = "Arrow Down",
////                                                        modifier = Modifier.size(30.dp)
////                                                    )
////                                                    Image(
////                                                        painter = painterResource(id = R.drawable.arrow_up),
////                                                        contentDescription = "Arrow Up",
////                                                        modifier = Modifier.size(30.dp)
////                                                    )
////                                                    }
//                                                Spacer(Modifier.height(15.dp))
//                                                Button(
//                                                    onClick = { /* Handle button click */ },
//                                                    modifier = Modifier
//                                                        .width(140.dp)
//                                                        .height(35.dp),
//                                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF963D3D).copy(alpha = 0.8f)),
//                                                    shape = RoundedCornerShape(20.dp)
//                                                ) {
//                                                    Text(text = "End route")
//                                                }
//                                            }
//                                        }
//                                    }
//                                }
//                                Icon(
//                                    imageVector = Icons.Default.Warning,
//                                    contentDescription = "Show Safe Walk Alert",
//                                    modifier = Modifier
//                                        .size(48.dp)
//                                        .clickable {
//                                            showSafeWalkYellow = true
//                                        },
//                                    tint = Color.Yellow.copy(alpha = 0.6f)
//                                )
//                                Spacer(Modifier.weight(1f))
//                                Box(
//
//                                    Modifier
//                                        .fillMaxWidth()
//                                        .height(238.dp)
//                                        .background(barColors[bottomBarIndex])
//                                ) {
//                                    Column {
//                                        Row {
//                                            Icon(
//                                                imageVector = Icons.Filled.DirectionsWalk,
//                                                contentDescription = "Show Safe Walk Alert",
//                                                modifier = Modifier
//                                                    .size(60.dp)
//                                                    .padding(top = 28.dp),
//                                                tint = Color(0xFF001E50)
//                                            )
//                                            Text(
//                                                text = "Awaiting your safe arrival to your destination.",
//                                                color = Color(0xFF001E50),
//                                                fontSize = 20.sp,
//                                                modifier = Modifier.padding(top = 28.dp)
//                                            )
//                                        }
//                                        Box(
//                                            modifier = Modifier.fillMaxSize(),
//                                            contentAlignment = Alignment.Center
//                                        ) {
//                                            Box(modifier = Modifier.width(256.dp)) {
//                                                Text(
//                                                    text = bottomBarText[bottomBarTextIndex],
//                                                    textAlign = TextAlign.Center,
//                                                    color = Color(0xFF001E50),
//                                                    fontSize = 36.sp,
//                                                )
//                                            }
//                                        }
//
//                                    }
//
//                                }
//                            }
//
//                        }
//
//                    }
//                },
//                showDialogRed = showSafeWalkRed,
//                showDialogYellow = showSafeWalkYellow,// Show dialog based on state
//                onDismissRequestRed = { showSafeWalkRed = false}, // Dismiss on outside click
//                onDismissRequestYellow = { showSafeWalkYellow = false },
//                dialogContentRed = { // Content of the dialog
//                    SafeWalkPromptRed(
//                        title = "Recent actions indicate you may be in danger.",
//                        message = "Contacting emergency contact in",
//                        timeoutSeconds = 5,
//                        onEndRoute = { showSafeWalkRed = false }, // Close dialog
//                        onCancelCall = { showSafeWalkRed = false }, // Close dialog
//                        onTimeout = { println("Timeout, calling emergency contact") }
//                    )
//                },
//                dialogContentYellow = {
//                    SafeWalkPromptYellow(
//                        title = "Need more time?",
//                        message = "You should have arrived by now.",
//                        timeoutSeconds = 5,
//                        onEndRoute = { showSafeWalkYellow = false }, // Close dialog
//                        onContactEmergency = { showSafeWalkYellow = false }, // Close dialog
//                        onDismissRequest = { showSafeWalkYellow = false},
//                        onTimeout = {
//                            showSafeWalkYellow = false
//                            showSafeWalkRed = true
//                        },
//
//                        )
//                }
//            )
//        }
//    }
//}
//
