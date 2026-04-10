package com.volkswagen.androidfrontend.utils

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


// Whole reason I made this file is cuz ngl our main is already a bit cluttered
// and ik most of the UI elements for weather is in the main file but at least for this part of it
// I seperated it since well I didn't wanna work on that main file anymore
// and also because this is a bit different than the rest if we wanna change it
object DrivabilityRatingUtil {

    fun determineDrivabilityRating(weatherId: Int, visibility: Int = 10000, windSpeed: Double): String {
        val dangerousConditions = listOf(
            (weatherId in 200..299),
            (weatherId in listOf(502, 503, 504, 522, 531)),
            (weatherId in listOf(602, 622, 611, 612, 613)),
            (weatherId == 511),
            (weatherId in listOf(741, 751, 761, 762, 771, 781)),
            (visibility < 1000),
            (windSpeed > 20)
        )

        val cautionConditions = listOf(
            (weatherId in listOf(500, 501, 520, 521)),
            (weatherId in 300..399),
            (weatherId in listOf(600, 601, 620, 621)),
            (weatherId in listOf(701, 721)),
            (visibility in 1000..4999),
            (windSpeed in 10.0..20.0)
        )

        return when {
            dangerousConditions.any { it } -> "dangerous"
            cautionConditions.any { it } -> "caution"
            else -> "safe"
        }
    }


    fun getDrivabilityRatingColor(rating: String): Color {
        return when (rating.lowercase()) {
            "safe" -> Color(0xFF008000)
            "caution" -> Color(0xFFFFA500)
            "dangerous" -> Color(0xFFFF0000)
            else -> Color.Gray
        }
    }

    fun getDrivabilityRatingDescription(rating: String): String {
        return when (rating.lowercase()) {
            "safe" -> "Clear conditions with good visibility and dry roads."
            "caution" -> "Reduced visibility or wet roads. Drive with care."
            "dangerous" -> "Hazardous conditions. Consider postponing travel if possible."
            else -> "Unknown driving conditions."
        }
    }
}

@Composable

fun DrivabilityRatingCard(rating: String, modifier: Modifier = Modifier) {
    val ratingColor = DrivabilityRatingUtil.getDrivabilityRatingColor(rating)
    val description = DrivabilityRatingUtil.getDrivabilityRatingDescription(rating)
    
    Card(
        modifier = modifier
            .padding(8.dp)
            .wrapContentWidth(),
        shape = RoundedCornerShape(10.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        )
        {
            Text(
                text = "Road Conditions",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = FontFamily.Default,
                color = Color.DarkGray
            )
            
            Box(
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(ratingColor.copy(alpha = 0.2f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = rating.uppercase(),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Default,
                    color = ratingColor
                )
            }
            
            Text(
                text = description,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                fontFamily = FontFamily.Default,
                color = Color.DarkGray,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable

fun CompactDrivabilityRating(rating: String, modifier: Modifier = Modifier) {
    val ratingColor = DrivabilityRatingUtil.getDrivabilityRatingColor(rating)
    
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(ratingColor.copy(alpha = 0.2f))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = "Roads: $rating",
            fontSize = 9.sp,
            color = ratingColor,
            fontWeight = FontWeight.Medium,
            fontFamily = FontFamily.Default,
            maxLines = 1
        )
    }
}
