package com.volkswagen.androidfrontend

import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.mapbox.navigation.ui.maps.location.NavigationLocationProvider
import com.volkswagen.androidfrontend.utils.BackendApiUtil
import kotlinx.coroutines.launch

private val routeStarted = RouteStarted()
private val backendApiInterface = BackendApiUtil()
private var settingsActivity = SettingsActivity()
private var infoActivity = InfoActivity()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
//fun MainScreen(navController: NavController) {
fun DefaultIcons(navController: NavController, locationProvider: NavigationLocationProvider? = null) {
    //val backendApiInterface = BackendApiUtil()
    val sheetState = rememberModalBottomSheetState()
    var showBottomSheet by remember { mutableStateOf(false) }

    val buttonShape = RoundedCornerShape(20.dp)
    val buttonPadding = PaddingValues(4.dp)
    val context = LocalContext.current // temporary pop up to show hazard clicked
    val buttonTextStyle = TextStyle(
        fontFamily = vwFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 24.sp
    )

    val scope = rememberCoroutineScope()

    Box(Modifier.fillMaxSize()) { // Outer box to hold map and buttons

        Column(
            Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .align(Alignment.BottomEnd)
                .padding(16.dp, 16.dp, 16.dp, 110.dp)
                .background(Color.Transparent),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {

            if (routeStarted.getRouteStarted() == true){
                ReportButton { showBottomSheet = true }
                // WelcomePage(navController)
            }
            else
            {
                InfoButton(navController)
                Spacer(Modifier.height(10.dp))
                //ReportButton { showBottomSheet = true }
                Spacer(Modifier.height(30.dp))
            }
        }

        // Bottom Sheet
        if (showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = sheetState,
                containerColor = Color(0xBEC8C4C4),
                dragHandle = {
                    Box(
                        Modifier
                            .padding(8.dp)
                            .width(50.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xBEC8C4C4))
                            .align(Alignment.Center)
                    )
                }
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(Color(0xBEC8C4C4).copy(alpha = 0.6f))
                )
                /*Column(
                    Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("What would you like to report?", color = Color(0xFFFFFFFF), fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(20.dp))
                    Button(

                        onClick = {
                            *//*val event = Event(
                                type = "pothole",
                                latitude = locationProvider.lastLocation?.latitude?.toFloat()!!,
                                longitude = locationProvider.lastLocation?.longitude?.toFloat()!!,
                                timestamp = Timestamp.now().seconds.toInt() + 1000
                            )*//*
                            val passedType = "pothole"
                            val passedLat = locationProvider.lastLocation?.latitude?.toFloat()!!
                            val passedLon = locationProvider.lastLocation?.longitude?.toFloat()!!
                            val event = createUserReportedEvent(passedLat, passedLon, passedType)
                            Toast.makeText(context, "Pothole clicked!", Toast.LENGTH_SHORT).show()


                            scope.launch{
                                try {
                                    val result = backendApiInterface.createEvent(event)
                                    Log.i("HazardCreation","Event created with ID: ${result.id}")
                                } catch (e: Exception) {
                                    Log.i("HazardCreation","Error creating event: ${e.message}")
                                }
                            }
                            showBottomSheet = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC8C4C4)),
                        shape = buttonShape,
                        contentPadding = buttonPadding, // Apply the padding
                        modifier = Modifier
                            .width(342.dp)
                            .height(74.dp),
                    ){
                        Text("Pothole", style = buttonTextStyle)
                    }
                    Spacer(Modifier.height(46.dp))
                    Button(
                        onClick = {
                            val passedType = "accident"
                            val passedLat = locationProvider.lastLocation?.latitude?.toFloat()!!
                            val passedLon = locationProvider.lastLocation?.longitude?.toFloat()!!
                            val event = createUserReportedEvent(passedLat, passedLon, passedType)
                            Toast.makeText(context, "Accident clicked!", Toast.LENGTH_SHORT).show()

                            scope.launch{
                                try {
                                    val result = backendApiInterface.createEvent(event)
                                    Log.i("HazardCreation","Event created with ID: ${result.id}")
                                } catch (e: Exception) {
                                    Log.i("HazardCreation","Error creating event: ${e.message}")
                                }
                            }
                            showBottomSheet = false},
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC8C4C4)),
                        shape = buttonShape,
                        contentPadding = buttonPadding, // Apply the padding
                        modifier = Modifier
                            .width(342.dp)
                            .height(74.dp)
                    ){
                        Text("Accident", style = buttonTextStyle)
                    }
                    Spacer(Modifier.height(46.dp))
                    Button(
                        onClick = {
                            val passedType = "stopped car"
                            val passedLat = locationProvider.lastLocation?.latitude?.toFloat()!!
                            val passedLon = locationProvider.lastLocation?.longitude?.toFloat()!!
                            val event = createUserReportedEvent(passedLat, passedLon, passedType)

                            Toast.makeText(context, "Stopped Car clicked!", Toast.LENGTH_SHORT).show()

                            scope.launch{
                                try {
                                    val result = backendApiInterface.createEvent(event)
                                    Log.i("HazardCreation","Event created with ID: ${result.id}")
                                } catch (e: Exception) {
                                    Log.i("HazardCreation","Error creating event: ${e.message}")
                                }
                            }
                            showBottomSheet = false},
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC8C4C4)),
                        shape = buttonShape, // Use the custom shape
                        contentPadding = buttonPadding, // Apply the padding
                        modifier = Modifier
                            .width(342.dp)
                            .height(74.dp)
                    ){
                        Text("Stopped Car", style = buttonTextStyle)
                    }
                    Spacer(Modifier.height(46.dp))
                    Button(
                        onClick = {
                            val passedType = "police"
                            val passedLat = locationProvider.lastLocation?.latitude?.toFloat()!!
                            val passedLon = locationProvider.lastLocation?.longitude?.toFloat()!!
                            val event = createUserReportedEvent(passedLat, passedLon, passedType)

                            Toast.makeText(context, "Police clicked!", Toast.LENGTH_SHORT).show()

                            scope.launch{
                                try {
                                    val result = backendApiInterface.createEvent(event)
                                    Log.i("HazardCreation","Event created with ID: ${result.id}")
                                } catch (e: Exception) {
                                    Log.i("HazardCreation","Error creating event: ${e.message}")
                                }
                            }
                            showBottomSheet = false},
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC8C4C4)),
                        shape = buttonShape, // Use the custom shape
                        contentPadding = buttonPadding, // Apply the padding
                        modifier = Modifier
                            .width(342.dp)
                            .height(74.dp)
                    ){
                        Text("Police", style = buttonTextStyle)
                    }
                    Spacer(Modifier.height(46.dp))
                    Button(
                        onClick = {
                            val passedType = "other"
                            val passedLat = locationProvider.lastLocation?.latitude?.toFloat()!!
                            val passedLon = locationProvider.lastLocation?.longitude?.toFloat()!!
                            val event = createUserReportedEvent(passedLat, passedLon, passedType)

                            Toast.makeText(context, "Other clicked!", Toast.LENGTH_SHORT).show()

                            scope.launch{
                                try {
                                    val result = backendApiInterface.createEvent(event)
                                    Log.i("HazardCreation","Event created with ID: ${result.id}")
                                } catch (e: Exception) {
                                    Log.i("HazardCreation","Error creating event: ${e.message}")
                                }
                            }
                            showBottomSheet = false},
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC8C4C4)),
                        shape = buttonShape, // Use the custom shape
                        contentPadding = buttonPadding, // Apply the padding
                        modifier = Modifier
                            .width(342.dp)
                            .height(74.dp)
                    ) {
                        Text("Other", style = buttonTextStyle)
                    }
                    Spacer(Modifier.height(25.dp))
                    Text("Thank you for helping us keep others safe.", color = Color(0xBEC8C4C4))
                }*/
            }
        }
    }
}


@Composable
fun InfoButton(navController: NavController) {
    val context = LocalContext.current
    IconButton(onClick = { val intent = Intent(context, infoActivity::class.java)
        infoActivity.setPageToReturnTo("Search")
        context.startActivity(intent)
        if(routeStarted.getRouteStarted() == true){
            toggleIsInRoute()
        }
    }, modifier = Modifier.size(48.dp)) {
        Box(
            Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(Color(0xBEC8C4C4).copy(alpha = 0.3f))) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = "info",
                modifier = Modifier
                    .size(34.dp)
                    .align(Alignment.Center), //added transparent background
                tint = Color(0, 30, 80)
            )
        }
    }
}

@Composable
fun ReportButton(onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(48.dp)) {
        Box(
            Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(Color(0xBEC8C4C4).copy(alpha = 0.3f))){
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = "report",
                modifier = Modifier
                    .size(34.dp)
                    .align(Alignment.Center),

                tint = Color(0, 30, 80)
            )
        }
    }
}


@Composable
fun WelcomePage(navController: NavController) {
    val context = LocalContext.current
    IconButton(onClick = {
        val intent = Intent(context, WelcomeScreenActivity::class.java)
        context.startActivity(intent)
        if(routeStarted.getRouteStarted() == true){
            toggleIsInRoute()
        }

    }, modifier = Modifier.size(48.dp)) {
        Box(
            Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(Color(0xBEC8C4C4).copy(alpha = 0.3f))) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = "Welcome",
                modifier = Modifier
                    .size(34.dp)
                    .align(Alignment.Center),
                tint = Color(0, 30, 80)
            )
        }

    }
}