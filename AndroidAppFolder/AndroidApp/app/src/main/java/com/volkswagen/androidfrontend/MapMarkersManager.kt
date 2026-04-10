package com.volkswagen.androidfrontend
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import com.mapbox.android.gestures.Utils.dpToPx
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.EdgeInsets
import com.mapbox.maps.MapView
import com.mapbox.maps.MapboxMap
import com.mapbox.maps.extension.style.layers.properties.generated.IconAnchor
import com.mapbox.maps.plugin.annotation.annotations
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationOptions
import com.mapbox.maps.plugin.annotation.generated.createPointAnnotationManager
import com.mapbox.search.discover.DiscoverAddress
import com.mapbox.search.discover.DiscoverResult
import com.mapbox.search.result.SearchAddress
import com.mapbox.search.result.SearchResultType
import com.mapbox.search.ui.view.place.SearchPlace
import java.util.UUID

class MapMarkersManager(mapView: MapView) {

    private val annotations = mutableMapOf<String, DiscoverResult>()
    private val mapboxMap: MapboxMap = mapView.mapboxMap
    private val pointAnnotationManager = mapView.annotations.createPointAnnotationManager(null)


    var onResultClickListener: ((DiscoverResult) -> Unit)? = null

    init {
        pointAnnotationManager.addClickListener {
            annotations[it.id]?.let { result ->
                onResultClickListener?.invoke(result)
            }
            true
        }
    }

    private fun Context.bitmapFromDrawableRes(@DrawableRes resId: Int): Bitmap = BitmapFactory.decodeResource(resources, resId)

    fun clearMarkers() {
        pointAnnotationManager.deleteAll()
        annotations.clear()
    }

    fun adjustMarkersForOpenCard() {
        val coordinates = annotations.values.map { it.coordinate }
        mapboxMap.cameraForCoordinates(
            coordinates, CameraOptions.Builder().build(), MARKERS_INSETS_OPEN_CARD, null, null
        ) {
            mapboxMap.setCamera(it)
        }
    }

    fun adjustMarkersForClosedCard() {
        val coordinates = annotations.values.map { it.coordinate }
        mapboxMap.cameraForCoordinates(
            coordinates, CameraOptions.Builder().build(), MARKERS_INSETS, null, null
        ) {
            mapboxMap.setCamera(it)
        }
    }

    fun showResults(results: List<DiscoverResult>, icon: Bitmap) {
        clearMarkers()
        if (results.isEmpty()) {
            return
        }

        val coordinates = ArrayList<Point>(results.size)
        results.forEach { result ->
            val options = PointAnnotationOptions()
                .withPoint(result.coordinate)
                .withIconImage(icon)
                .withIconAnchor(IconAnchor.BOTTOM)

            val annotation = pointAnnotationManager.create(options)
            annotations[annotation.id] = result
            coordinates.add(result.coordinate)
        }

        mapboxMap.cameraForCoordinates(
            coordinates, CameraOptions.Builder().build(), MARKERS_INSETS, null, null
        ) {
            mapboxMap.setCamera(it)
        }
    }

    private companion object {

        const val PERMISSIONS_REQUEST_LOCATION = 0

        val MARKERS_BOTTOM_OFFSET = dpToPx(176f).toDouble()
        val MARKERS_EDGE_OFFSET = dpToPx(64f).toDouble()
        val PLACE_CARD_HEIGHT = dpToPx(300f).toDouble()

        val MARKERS_INSETS = EdgeInsets(
            MARKERS_EDGE_OFFSET, MARKERS_EDGE_OFFSET, MARKERS_BOTTOM_OFFSET, MARKERS_EDGE_OFFSET
        )

        val MARKERS_INSETS_OPEN_CARD = EdgeInsets(
            MARKERS_EDGE_OFFSET, MARKERS_EDGE_OFFSET, PLACE_CARD_HEIGHT, MARKERS_EDGE_OFFSET
        )

        fun DiscoverAddress.toSearchAddress(): SearchAddress {
            return SearchAddress(
                houseNumber = houseNumber,
                street = street,
                neighborhood = neighborhood,
                locality = locality,
                postcode = postcode,
                place = place,
                district = district,
                region = region,
                country = country
            )
        }

        fun DiscoverResult.toSearchPlace(): SearchPlace {
            return SearchPlace(
                id = name + UUID.randomUUID().toString(),
                name = name,
                descriptionText = null,
                address = address.toSearchAddress(),
                resultTypes = listOf(SearchResultType.POI),
                record = null,
                coordinate = coordinate,
                routablePoints = routablePoints,
                categories = categories,
                makiIcon = makiIcon,
                metadata = null,
                distanceMeters = null,
                feedback = null,
            )
        }
    }
}
