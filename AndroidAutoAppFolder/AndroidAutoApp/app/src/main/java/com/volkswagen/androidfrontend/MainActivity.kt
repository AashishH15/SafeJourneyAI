package com.volkswagen.androidfrontend

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.location.LocationServices
import com.mapbox.geojson.Point
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import android.location.Geocoder
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.TimeoutCancellationException

val Orange = Color(0xFFFF9800)
val Purple = Color(0xFF673AB7)
val SectionBackgroundLight = Color(0xFFF8F9FA)
val HeaderBackground = Color(0xFF1F2F57)
val TemperatureBackground = Color(0xFFE1F5FE)
val DetailsBackground = Color(0xFFF5F5F5)
val AqiSectionBackground = Color(0xFFF5F5F5)
val ImperialActiveColor = Color(0xFFE1F5FE)
val MetricActiveColor = Color(0xFFE1F5FE)

class MainActivity : ComponentActivity() {
    enum class UnitSystem {
        IMPERIAL, METRIC
    }

    companion object WeatherUtils {
        suspend fun fetchWeatherData(context: android.content.Context, lat: Double, lon: Double): Map<String, Any>? {
            val apiKey = context.getString(R.string.openweather_api_key)
            val weatherUrlString = "https://api.openweathermap.org/data/2.5/weather?lat=$lat&lon=$lon&appid=$apiKey&units=imperial"
            val pollutionUrlString = "https://api.openweathermap.org/data/2.5/air_pollution?lat=$lat&lon=$lon&appid=$apiKey"
            return withContext(Dispatchers.IO) {
                val weatherUrl = URL(weatherUrlString)
                val pollutionUrl = URL(pollutionUrlString)
                val weatherConnection = weatherUrl.openConnection() as HttpURLConnection
                val pollutionConnection = pollutionUrl.openConnection() as HttpURLConnection
                weatherConnection.requestMethod = "GET"
                pollutionConnection.requestMethod = "GET"
                return@withContext if (weatherConnection.responseCode == 200 && pollutionConnection.responseCode == 200) {
                    val weatherResponse = weatherConnection.inputStream.bufferedReader().readText()
                    val pollutionResponse = pollutionConnection.inputStream.bufferedReader().readText()
                    val weatherData = JSONObject(weatherResponse)
                    val pollutionData = JSONObject(pollutionResponse)
                    mapOf(
                        "temperature" to weatherData.getJSONObject("main").getDouble("temp"),
                        "humidity" to weatherData.getJSONObject("main").getInt("humidity"),
                        "clouds" to weatherData.getJSONObject("clouds").getInt("all"),
                        "visibility" to weatherData.optInt("visibility", -1),
                        "wind_speed" to weatherData.getJSONObject("wind").getDouble("speed"),
                        "weather_ids" to weatherData.getJSONArray("weather").getJSONObject(0).getInt("id"),
                        "air_quality_index" to pollutionData.getJSONArray("list").getJSONObject(0).getJSONObject("main").getInt("aqi")
                    )
                } else {
                    null
                }
            }
        }

        fun getAqiText(aqi: Int): String {
            return when (aqi) {
                1 -> "Good"
                2 -> "Fair"
                3 -> "Moderate"
                4 -> "Poor"
                5 -> "Very Poor"
                else -> "Unknown"
            }
        }

        fun getAqiColor(aqi: Int): Color {
            return when (aqi) {
                1 -> Color.Green
                2 -> Color.Yellow
                3 -> Orange
                4 -> Color.Red
                5 -> Purple
                else -> Color.Gray
            }
        }

        fun formatTemperature(tempF: Double, unitSystem: UnitSystem): String {
            return if (unitSystem == UnitSystem.IMPERIAL) {
                "${tempF.toInt()}°F"
            } else {
                val tempC = (tempF - 32) * 5 / 9
                "${tempC.toInt()}°C"
            }
        }

        @SuppressLint("DefaultLocale")
        fun formatVisibility(visibilityInMeters: Int, unitSystem: UnitSystem): String {
            if (unitSystem == UnitSystem.METRIC) {
                return if (visibilityInMeters >= 1000) {
                    val visibilityInKm = visibilityInMeters / 1000.0
                    String.format("%.1f km", visibilityInKm)
                } else {
                    "$visibilityInMeters m"
                }
            } else {
                val visibilityInMiles = visibilityInMeters * 0.000621371
                return if (visibilityInMiles < 0.1) {
                    val visibilityInFeet = visibilityInMeters * 3.28084
                    String.format("%.0f ft", visibilityInFeet)
                } else {
                    String.format("%.1f mi", visibilityInMiles)
                }
            }
        }

        @SuppressLint("DefaultLocale")
        fun formatWindSpeed(speedMph: Double, unitSystem: UnitSystem): String {
            return if (unitSystem == UnitSystem.IMPERIAL) {
                String.format("%.1f mph", speedMph)
            } else {
                val speedKmh = speedMph * 1.60934
                String.format("%.1f km/h", speedKmh)
            }
        }

        @RequiresApi(Build.VERSION_CODES.TIRAMISU)
        fun getAddressFromLocation(context: android.content.Context, latitude: Double, longitude: Double, callback: (String) -> Unit) {
            val geocoder = Geocoder(context, Locale.getDefault())
            geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                val locationText = when {
                    addresses.isNotEmpty() && addresses[0].locality != null && addresses[0].adminArea != null ->
                        "${addresses[0].locality}, ${addresses[0].adminArea}"
                    addresses.isNotEmpty() && addresses[0].locality != null ->
                        addresses[0].locality
                    addresses.isNotEmpty() && addresses[0].adminArea != null ->
                        addresses[0].adminArea
                    else -> "Unknown Location"
                }
                callback(locationText)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun getCurrentLocation(onLocationReceived: (Location) -> Unit) {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
            location?.let {
                onLocationReceived(it)
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 1)
        }

        setContent {
            var weatherData by remember { mutableStateOf<Map<String, Any>?>(null) }
            var compactView by remember { mutableStateOf(true) }
            var unitSystem by remember { mutableStateOf(UnitSystem.IMPERIAL) }
            var locationName by remember { mutableStateOf("") }
            val context = LocalContext.current
            val interactionSource = remember { MutableInteractionSource() }

            Box(modifier = Modifier.fillMaxSize()) {
                MapboxMap(
                    // Clickable.kt line 133
                    Modifier.fillMaxSize().clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) {
                        if (!compactView) compactView = true
                    },
                    mapViewportState = rememberMapViewportState {
                        getCurrentLocation { location ->
                            setCameraOptions {
                                zoom(16.0)
                                center(Point.fromLngLat(location.longitude, location.latitude))
                                pitch(0.0)
                                bearing(0.0)
                            }
                        }
                    },
                )

                LaunchedEffect(Unit) {
                    getCurrentLocation { location ->
                        lifecycleScope.launch {
                            weatherData = WeatherUtils.fetchWeatherData(context, location.latitude, location.longitude)

                            WeatherUtils.getAddressFromLocation(context, location.latitude, location.longitude) { address ->
                                locationName = address
                            }
                        }
                    }
                }

                weatherData?.let { data ->
                    val temperature = data["temperature"] as Double
                    val aqi = data["air_quality_index"] as Int
                    val aqiColor = WeatherUtils.getAqiColor(aqi)

                    if (compactView) {
                        var isPressed by remember { mutableStateOf(false) }
                        val scale by animateFloatAsState(
                            targetValue = if (isPressed) 1.15f else 1f,
                        )
                        
                        Card(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(start = 16.dp, bottom = 65.dp)
                                .wrapContentWidth()
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                }

                                // This is entirely inspired from Apple Maps
                                // On apple maps when you hold press the weather it pulls up the
                                // weather details so im replicating that here
                                // https://developer.android.com/develop/ui/compose/touch-input/pointer-input/understand-gestures
                                // and go to SuspendingPointerInputFilter.kt line 226
                                .pointerInput(Unit) {
                                    // TapGestureDetector.kt line 89
                                    detectTapGestures(
                                        onPress = { offset ->
                                            isPressed = true
                                            try {
                                                withTimeout(40L) {
                                                    awaitRelease()
                                                    true
                                                }
                                            } catch (e: TimeoutCancellationException) {
                                                compactView = false
                                            }
                                            isPressed = false
                                        },
                                    )
                                },
                            shape = RoundedCornerShape(10.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                // Added the location so it will show the location name
                                // So it'll be East Lansing, Michigan | 70°F
                                Text(
                                    text = locationName,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.DarkGray,
                                    maxLines = 1,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                
                                Box(
                                    modifier = Modifier
                                        .height(24.dp)
                                        .width(1.dp)
                                        .background(Color.LightGray)
                                )
                                
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(start = 8.dp)
                                ) {
                                    Text(
                                        text = WeatherUtils.formatTemperature(temperature, unitSystem),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                    
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(aqiColor.copy(alpha = 0.2f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "AQI: $aqi",
                                            fontSize = 9.sp,
                                            color = Color.DarkGray,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.8f))
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null
                                ) { 
                                    compactView = true 
                                }
                        )

                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            // https://developer.android.com/develop/ui/compose/animation/composables-modifiers
                            AnimatedVisibility(
                                visible = true,
                                enter = fadeIn(animationSpec = tween(300)) + expandVertically(),
                                exit = fadeOut(animationSpec = tween(300)) + shrinkVertically()
                            ) {
                                Card(
                                    modifier = Modifier
                                        .padding(16.dp)
                                        .widthIn(min = 280.dp, max = 340.dp)
                                        .fillMaxWidth(0.85f)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) {
                                        },
                                    shape = RoundedCornerShape(16.dp),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 12.dp),
                                            color = HeaderBackground,
                                            shape = RoundedCornerShape(12.dp),
                                            shadowElevation = 2.dp
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(
                                                    text = "Weather Details",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 22.sp,
                                                    color = Color(0xFFFDFAF9),
                                                    modifier = Modifier.padding(bottom = 4.dp)
                                                )
                                            }
                                        }

                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 8.dp),
                                            color = SectionBackgroundLight,
                                            shape = RoundedCornerShape(12.dp),
                                            shadowElevation = 1.dp
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Surface(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .padding(end = 8.dp),
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = if (unitSystem == UnitSystem.IMPERIAL)
                                                            ImperialActiveColor else Color(0xFFF5F5F5),
                                                        shadowElevation = if (unitSystem == UnitSystem.IMPERIAL) 4.dp else 0.dp,
                                                        border = BorderStroke(1.dp, Color.Black.copy(alpha = 0.1f))
                                                    ) {
                                                        Box(
                                                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 8.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = "Imperial: \nF°, mph",
                                                                color = if (unitSystem == UnitSystem.IMPERIAL) Color.Black else Color.Gray,
                                                                fontSize = 12.sp,
                                                                fontWeight = if (unitSystem == UnitSystem.IMPERIAL) FontWeight.Bold else FontWeight.Normal
                                                            )
                                                        }
                                                    }

                                                    Switch(
                                                        checked = unitSystem == UnitSystem.METRIC,
                                                        onCheckedChange = {
                                                            unitSystem = if (it) UnitSystem.METRIC else UnitSystem.IMPERIAL
                                                        },
                                                        colors = SwitchDefaults.colors(
                                                            checkedThumbColor = Color(0xFF4FC3F7),
                                                            checkedTrackColor = Color(0xFF81D4FA),
                                                            uncheckedThumbColor = Color(0xFFE0E0E0),
                                                            uncheckedTrackColor = Color(0xFFC2C2C2)
                                                        ),
                                                        modifier = Modifier.scale(0.8f)
                                                    )

                                                    Surface(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .padding(start = 8.dp),
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = if (unitSystem == UnitSystem.METRIC)
                                                            MetricActiveColor else Color(0xFFF5F5F5),
                                                        shadowElevation = if (unitSystem == UnitSystem.METRIC) 4.dp else 0.dp,
                                                        border = BorderStroke(1.dp, Color.Black.copy(alpha = 0.1f))
                                                    ) {
                                                        Box(
                                                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 8.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = "Metric:\nC°, km/h",
                                                                color = if (unitSystem == UnitSystem.METRIC) Color.Black else Color.Gray,
                                                                fontSize = 12.sp,
                                                                fontWeight = if (unitSystem == UnitSystem.METRIC) FontWeight.Bold else FontWeight.Normal
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 8.dp),
                                            color = TemperatureBackground,
                                            shape = RoundedCornerShape(12.dp),
                                            shadowElevation = 2.dp
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(vertical = 12.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(
                                                    text = locationName,
                                                    fontSize = 18.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = Color.DarkGray,
                                                    modifier = Modifier.padding(bottom = 8.dp)
                                                )

                                                Text(
                                                    text = WeatherUtils.formatTemperature(temperature, unitSystem),
                                                    fontSize = 40.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 8.dp),
                                            color = DetailsBackground,
                                            shape = RoundedCornerShape(12.dp),
                                            shadowElevation = 1.dp
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                            ) {
                                                WeatherDetailRow(
                                                    label = "Humidity",
                                                    value = "${data["humidity"]}%"
                                                )

                                                // Divider.kt line 48
                                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                                                WeatherDetailRow(
                                                    label = "Cloud Coverage",
                                                    value = "${data["clouds"]}%"
                                                )

                                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                                                WeatherDetailRow(
                                                    label = "Visibility",
                                                    value = WeatherUtils.formatVisibility(data["visibility"] as Int, unitSystem)
                                                )

                                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                                                WeatherDetailRow(
                                                    label = "Wind Speed",
                                                    value = WeatherUtils.formatWindSpeed(data["wind_speed"] as Double, unitSystem)
                                                )
                                            }
                                        }

                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 8.dp),
                                            color = AqiSectionBackground,
                                            shape = RoundedCornerShape(12.dp),
                                            shadowElevation = 2.dp
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .padding(16.dp)
                                                    .fillMaxWidth(),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(
                                                    text = "Air Quality Index",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 16.sp,
                                                    modifier = Modifier.padding(bottom = 8.dp)
                                                )

                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(aqiColor.copy(alpha = 0.2f))
                                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                                        .fillMaxWidth(),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = WeatherUtils.getAqiText(aqi),
                                                        color = Color(0xFF212121),
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 16.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun WeatherDetailRow(label: String, value: String) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                color = Color.DarkGray,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = value,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )
        }
    }
}
