package com.volkswagen.androidfrontend.utils

import com.mapbox.geojson.Point
import com.mapbox.turf.TurfMisc

class RouteUtils {

    fun isPointOnRoute(
        routeCoordinates: List<Point>,
        testPoint: Point,
    ): Boolean {

        val nearestPointFeature = TurfMisc.nearestPointOnLine(
            testPoint,
            routeCoordinates
        )

        return nearestPointFeature.getNumberProperty("dist").toDouble() <= 0.025 // KM
    }
}