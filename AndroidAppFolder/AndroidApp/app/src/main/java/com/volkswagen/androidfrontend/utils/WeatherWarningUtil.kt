package com.volkswagen.androidfrontend.utils

import android.util.Log
import com.composables.icons.lucide.Lucide
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.composables.icons.lucide.Cloud
import com.composables.icons.lucide.CloudFog
import com.composables.icons.lucide.CloudLightning
import com.composables.icons.lucide.CloudRain
import com.composables.icons.lucide.CloudSnow
import com.composables.icons.lucide.Snowflake
import com.composables.icons.lucide.Wind

object WeatherWarningUtil {
    
    fun shouldShowWeatherWarning(weatherData: Map<String, Any>?): Boolean {
        if (weatherData == null) return false
        
        val weatherId = weatherData["weather_ids"] as Int
        val visibility = weatherData.getOrDefault("visibility", 10000) as Int
        val windSpeed = weatherData["wind_speed"] as Double
        
        return when {
            // Thunderstorms
            (weatherId in 200..299) -> true
            // Heavy rain
            (weatherId in listOf(502, 503, 504, 522, 531)) -> true
            // Heavy snow
            (weatherId in listOf(602, 622, 611, 612, 613)) -> true
            // Freezing rain
            (weatherId == 511) -> true
            // Dense fog, dust, sand, tornado, etc.
            (weatherId in listOf(741, 751, 761, 762, 771, 781)) -> true
            // Very low visibility
            (visibility < 1000) -> true
            // High winds
            (windSpeed > 20) -> true
            else -> false
        }
    }
    
    fun getWeatherWarningTitle(weatherData: Map<String, Any>): String {
        val weatherId = weatherData["weather_ids"] as Int
        val visibility = weatherData.getOrDefault("visibility", 10000) as Int
        val windSpeed = weatherData["wind_speed"] as Double
        
        return when {
            // Thunderstorms
            (weatherId in 200..299) -> "Thunderstorm Warning"
            // Heavy rain
            (weatherId in listOf(502, 503, 504, 522, 531)) -> "Heavy Rain Warning"
            // Heavy snow
            (weatherId in listOf(602, 622)) -> "Heavy Snow Warning"
            // Sleet and freezing rain
            (weatherId in listOf(611, 612, 613, 511)) -> "Freezing Rain Warning"
            // Dense fog
            (weatherId == 741) -> "Dense Fog Warning"
            // Dust, sand, etc.
            (weatherId in listOf(751, 761, 762)) -> "Low Visibility Warning"
            // Tornado, squalls
            (weatherId in listOf(771, 781)) -> "Severe Weather Warning"
            // Very low visibility
            (visibility < 1000) -> "Low Visibility Warning"
            // High winds
            (windSpeed > 20) -> "High Wind Warning"
            else -> "Weather Alert"
        }
    }
    
    fun getWeatherWarningMessage(weatherData: Map<String, Any>): String {
        val weatherId = weatherData["weather_ids"] as Int
        val visibility = weatherData.getOrDefault("visibility", 10000) as Int
        val windSpeed = weatherData["wind_speed"] as Double
        
        return when {
            // Thunderstorms
            (weatherId in 200..299) -> "Thunderstorm detected on your route. Wait to avoid potentially dangerous driving conditions?"
            // Heavy rain
            (weatherId in listOf(502, 503, 504, 522, 531)) -> "Heavy rain detected on your route. Wait to avoid potentially dangerous driving conditions?"
            // Heavy snow
            (weatherId in listOf(602, 622)) -> "Heavy snow detected on your route. Wait to avoid potentially dangerous driving conditions?"
            // Sleet and freezing rain
            (weatherId in listOf(611, 612, 613, 511)) -> "Freezing rain or sleet detected on your route. Wait to avoid potentially dangerous driving conditions?"
            // Dense fog
            (weatherId == 741) -> "Dense fog detected on your route. Wait to avoid potentially dangerous driving conditions?"
            // Dust, sand, etc.
            (weatherId in listOf(751, 761, 762)) -> "Low visibility conditions detected on your route. Wait to avoid potentially dangerous driving conditions??"
            // Tornado, squalls
            (weatherId in listOf(771, 781)) -> "Severe weather conditions detected on your route. Wait to avoid potentially dangerous driving conditions?"
            // Very low visibility
            (visibility < 1000) -> "Very low visibility conditions detected on your route. WWait to avoid potentially dangerous driving conditions?"
            // High winds
            (windSpeed > 20) -> "High winds detected on your route. Wait to avoid potentially dangerous driving conditions?"
            else -> "Potentially hazardous weather conditions detected on your route."
        }
    }
    
    @Composable
    fun getWeatherWarningIcon(weatherData: Map<String, Any>): ImageVector {
        val weatherId = weatherData["weather_ids"] as Int
        val visibility = weatherData.getOrDefault("visibility", 10000) as Int
        val windSpeed = weatherData["wind_speed"] as Double
        
        return when {
            // Thunderstorms
            (weatherId in 200..299) -> Lucide.CloudLightning
            // Heavy rain
            (weatherId in listOf(502, 503, 504, 522, 531)) -> Lucide.CloudRain
            // Heavy snow
            (weatherId in listOf(602, 622)) -> Lucide.CloudSnow
            // Sleet and freezing rain
            (weatherId in listOf(611, 612, 613, 511)) -> Lucide.Snowflake
            // Dense fog
            (weatherId == 741) -> Lucide.CloudFog
            // Dust, sand, etc. or low visibility
            (weatherId in listOf(751, 761, 762) || visibility < 1000) -> Lucide.Cloud
            // High winds
            (windSpeed > 20) -> Lucide.Wind
            else -> Lucide.Cloud
        }
    }
}
