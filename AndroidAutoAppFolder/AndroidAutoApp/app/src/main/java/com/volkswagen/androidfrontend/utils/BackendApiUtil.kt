package com.volkswagen.androidfrontend.utils

import android.util.Log
import io.ktor.client.request.*
import io.ktor.client.call.body
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class Event(
    val type: String,
    val latitude: Float,
    val longitude: Float,
    val timestamp: Int,
)

@Serializable
data class EventCreateReturn(
    val id: String? = null,
)

@Serializable
data class Coordinate(
    val lat: Float,
    val lng: Float
)

@Serializable
data class RouteCoordinates(
    val routeCoordinates: Map<String, List<Coordinate>>
)

@Serializable
data class RouteSeverity(
    val box: List<Double>,
    val severity: Double
)

@Serializable
data class SafetyReturnData(
    val routeSeverities: Map<String, List<RouteSeverity>>
)

@Serializable
data class PointSafteyReturnData(
    val drivabilityRating: String? = null
)

@Serializable
data class RouteSafetyResponse(
    val routeSeverities: Map<String, RouteSeverityInfo>
)

@Serializable
data class RouteSeverityInfo(
    val safetyScore: Double,
    val safetyRating: String
)

class BackendApiUtil {
    private val client = KtorClient.client

    suspend fun createEvent(event: Event): EventCreateReturn =
        client.post("${KtorClient.getBaseUrl()}/v1/save/event") {
            contentType(ContentType.Application.Json)
            setBody(event)
        }.let { response ->
            Log.i("HazardCreation","Response body: ${response.body<String>()}")
            response.body<EventCreateReturn>()
        }

    suspend fun getPointSafety(coordinate: Coordinate): PointSafteyReturnData =
        client.post("${KtorClient.getBaseUrl()}/v1/drivability") {
            contentType(ContentType.Application.Json)
            Log.i("PointSafetyScoreCreation", "Body: ${Json.encodeToString(Coordinate.serializer(), coordinate)}")
            setBody(coordinate)
        }.let { response ->
            Log.i("RouteSafetyScoreCalc", "Response body: ${response.body<String>()}")
            response.body<PointSafteyReturnData>()
        }

    suspend fun getRouteSafetyNew(routeCoordinates: RouteCoordinates): RouteSafetyResponse =
        client.post("${KtorClient.getBaseUrl()}/v1/route-safety-score") {
            contentType(ContentType.Application.Json)
            Log.i("RouteSafetyScoreCreation", "Body: ${Json.encodeToString(RouteCoordinates.serializer(), routeCoordinates)}")
            setBody(routeCoordinates)
        }.let { response ->
            Log.i("RouteSafetyScoreCalc", "Response body: ${response.body<String>()}")
            response.body<RouteSafetyResponse>()
        }
}