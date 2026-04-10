package com.volkswagen.androidfrontend

// Fetching and Drawing a Single Route Imports
import android.Manifest
import android.annotation.SuppressLint
//import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
//import android.graphics.Path.Direction
//import android.widget.Toast.LENGTH_LONG

import com.volkswagen.androidfrontend.utils.*

import com.mapbox.navigation.base.extensions.applyDefaultNavigationOptions

import com.mapbox.maps.plugin.locationcomponent.location
import com.mapbox.maps.plugin.animation.camera
import com.mapbox.maps.plugin.locationcomponent.createDefault2DPuck
import com.mapbox.navigation.core.lifecycle.requireMapboxNavigation

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Path.Direction
import android.graphics.Rect
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.widget.Toast.LENGTH_LONG

import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.annotation.generated.PointAnnotation
import com.mapbox.maps.plugin.annotation.AnnotationConfig
import com.mapbox.maps.plugin.annotation.annotations
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationOptions
import com.mapbox.maps.plugin.annotation.generated.createCircleAnnotationManager
import com.mapbox.maps.plugin.annotation.generated.createPointAnnotationManager

import android.widget.RelativeLayout

import com.mapbox.api.directions.v5.MapboxDirections;
import com.mapbox.api.directions.v5.models.DirectionsResponse;
import com.mapbox.api.directions.v5.models.DirectionsRoute;

import com.mapbox.navigation.core.directions.session.RoutesUpdatedResult
import com.mapbox.navigation.core.replay.route.ReplayProgressObserver
import com.mapbox.navigation.core.replay.route.ReplayRouteMapper


import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow


import android.view.View.GONE
import android.view.View.INVISIBLE
import android.view.View.VISIBLE
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.widget.Toast.LENGTH_SHORT
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.mapbox.api.directions.v5.models.Exclude
import androidx.compose.ui.graphics.Color as uiColor

// maneuver view

// Weather UI imports
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.background
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.foundation.layout.Column
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import com.volkswagen.androidfrontend.utils.CompactDrivabilityRating
import com.volkswagen.androidfrontend.utils.DrivabilityRatingUtil

// maneuver view
import com.google.firebase.Timestamp
import com.google.gson.JsonElement
import com.google.gson.JsonPrimitive
import com.mapbox.api.directions.v5.DirectionsCriteria
import com.mapbox.api.directions.v5.models.RouteOptions
import com.mapbox.common.MapboxOptions
import com.mapbox.common.location.Location
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.EdgeInsets
import com.mapbox.maps.MapView
import com.mapbox.maps.MapboxMap
import com.mapbox.maps.Style
import com.mapbox.maps.plugin.LocationPuck2D
import com.mapbox.maps.plugin.animation.MapAnimationOptions
import com.mapbox.maps.plugin.animation.camera
import com.mapbox.maps.plugin.animation.easeTo
import com.mapbox.maps.plugin.annotation.Annotation
import com.mapbox.maps.plugin.annotation.annotations
import com.mapbox.maps.plugin.annotation.generated.CircleAnnotation
import com.mapbox.maps.plugin.annotation.generated.CircleAnnotationManager
import com.mapbox.maps.plugin.annotation.generated.CircleAnnotationOptions
import com.mapbox.maps.plugin.annotation.generated.OnCircleAnnotationClickListener
import com.mapbox.maps.plugin.annotation.generated.OnCircleAnnotationDragListener
import com.mapbox.maps.plugin.annotation.generated.createCircleAnnotationManager
import com.mapbox.maps.plugin.gestures.addOnMapLongClickListener
import com.mapbox.maps.plugin.locationcomponent.OnIndicatorPositionChangedListener
import com.mapbox.maps.plugin.locationcomponent.createDefault2DPuck
import com.mapbox.maps.plugin.locationcomponent.location
import com.mapbox.navigation.base.ExperimentalPreviewMapboxNavigationAPI
import com.mapbox.navigation.base.extensions.applyDefaultNavigationOptions
import com.mapbox.navigation.base.formatter.DistanceFormatterOptions
import com.mapbox.navigation.base.options.NavigationOptions
import com.mapbox.navigation.base.route.NavigationRoute
import com.mapbox.navigation.base.route.NavigationRouterCallback
import com.mapbox.navigation.base.route.RouterFailure
import com.mapbox.navigation.base.trip.model.RouteProgress
import com.mapbox.navigation.core.MapboxNavigation
import com.mapbox.navigation.core.directions.session.RoutesObserver
import com.mapbox.navigation.core.formatter.MapboxDistanceFormatter
import com.mapbox.navigation.core.lifecycle.MapboxNavigationApp
import com.mapbox.navigation.core.lifecycle.MapboxNavigationObserver
import com.mapbox.navigation.core.lifecycle.requireMapboxNavigation
import com.mapbox.navigation.core.replay.history.ReplayEventBase
import com.mapbox.navigation.core.trip.session.LocationMatcherResult
import com.mapbox.navigation.core.trip.session.LocationObserver
import com.mapbox.navigation.core.trip.session.RouteProgressObserver
import com.mapbox.navigation.tripdata.maneuver.api.MapboxManeuverApi
import com.mapbox.navigation.tripdata.shield.model.RouteShieldCallback
import com.mapbox.navigation.ui.components.maneuver.view.MapboxManeuverView
import com.mapbox.navigation.ui.maps.camera.NavigationCamera
import com.mapbox.navigation.ui.maps.camera.data.MapboxNavigationViewportDataSource
import com.mapbox.navigation.ui.maps.location.NavigationLocationProvider
import com.mapbox.navigation.ui.maps.route.line.api.MapboxRouteLineApi
import com.mapbox.navigation.ui.maps.route.line.api.MapboxRouteLineView
import com.mapbox.navigation.ui.maps.route.line.model.MapboxRouteLineApiOptions
import com.mapbox.navigation.ui.maps.route.line.model.MapboxRouteLineViewOptions
import com.mapbox.navigation.ui.maps.route.line.model.RouteLineColorResources
import com.mapbox.search.autocomplete.PlaceAutocomplete
import com.mapbox.search.autocomplete.PlaceAutocompleteSuggestion
import com.mapbox.search.discover.Discover
import com.mapbox.search.discover.DiscoverQuery
import com.mapbox.search.ui.adapter.autocomplete.PlaceAutocompleteUiAdapter
import com.mapbox.search.ui.view.CommonSearchViewConfiguration
import com.mapbox.search.ui.view.SearchResultsView
//import com.mapbox.search.ui.view.place.SearchPlaceBottomSheetView
//import com.volkswagen.androidfrontend.SearchByText.Companion.PERMISSIONS_REQUEST_LOCATION
import com.volkswagen.androidfrontend.database.FirebaseListener
import com.volkswagen.androidfrontend.utils.BackendApiUtil
import com.volkswagen.androidfrontend.utils.Event
import kotlinx.coroutines.launch

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column

import android.os.Handler
import android.os.Looper


import android.view.View.GONE
import android.view.View.INVISIBLE
import android.view.View.VISIBLE
import com.mapbox.geojson.BoundingBox
import android.widget.Toast.LENGTH_SHORT
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.mapbox.maps.extension.style.expressions.dsl.generated.zoom
import com.mapbox.maps.plugin.animation.camera
import com.mapbox.maps.plugin.animation.easeTo
import com.mapbox.maps.plugin.annotation.annotations
import com.mapbox.maps.plugin.annotation.generated.createCircleAnnotationManager
import com.mapbox.maps.plugin.locationcomponent.createDefault2DPuck
import com.mapbox.maps.plugin.locationcomponent.location
import com.mapbox.navigation.base.extensions.applyDefaultNavigationOptions
import com.mapbox.navigation.core.lifecycle.requireMapboxNavigation
import kotlinx.coroutines.launch
import androidx.compose.runtime.remember
import java.util.Calendar
import android.text.format.DateFormat

import android.graphics.Color as AndroidColor

// Defaults at 0 (The first route returned)
private var selectedRoute: Int = 0

private var backendApiInterface = BackendApiUtil()


public class AndroidAutoActivity : ComponentActivity() {

    // UI components for displaying search results and capturing user queries
    private lateinit var destResultsView: SearchResultsView
    private lateinit var destResultsView2: SearchResultsView
    private lateinit var destPlaceAutocompleteUiAdapter: PlaceAutocompleteUiAdapter
    private lateinit var destPlaceAutocompleteUiAdapter2: PlaceAutocompleteUiAdapter
    private lateinit var destEditText: EditText
    private lateinit var destEditText2: EditText

    // Intermediate stops, gas stations, ev charging stations.
    private val intermediateStops = mutableListOf<Point>()

    private lateinit var originResultsView: SearchResultsView
    private lateinit var originResultsView2: SearchResultsView
    private lateinit var originPlaceAutocompleteUiAdapter: PlaceAutocompleteUiAdapter
    private lateinit var originPlaceAutocompleteUiAdapter2: PlaceAutocompleteUiAdapter
    private lateinit var originEditText: EditText
    private lateinit var originEditText2: EditText

    private var ignoreNextQueryUpdate = false

    private lateinit var mapView: MapView
    private lateinit var discover: Discover
    private lateinit var viewportDataSource: MapboxNavigationViewportDataSource
    private lateinit var navigationCamera: NavigationCamera
    private lateinit var routeLineApi: MapboxRouteLineApi
    private lateinit var routeLineView: MapboxRouteLineView
    private var navigationLocationProvider = NavigationLocationProvider()
    private lateinit var navRoutes: List<NavigationRoute>
    private var maneuverView: MapboxManeuverView? = null
    private val additionalStops = mutableListOf<Point>() // List to store additional stops

    // Variable used to store the safety results of the route
    //private var safetyResults: SafetyReturnData? = null

    // Route Simulation and Replay Managers
    private lateinit var replayProgressObserver: ReplayProgressObserver
    private lateinit var replayData: List<ReplayEventBase>
    private val replayRouteMapper = ReplayRouteMapper()

    private lateinit var dataListener: FirebaseListener

    private lateinit var avoidanceWaypointAnnotationManager: CircleAnnotationManager
    private lateinit var userReportedHazardAnnotationManager: CircleAnnotationManager

    private val METERSTOMILES = 0.000621371

    private var goingTo: Point? = null

    private var showingGas: Boolean = false
    private var showingEv: Boolean = false
    private var showingParking: Boolean = false

    private var origin: Point? = null
    private var destName: String? = null
    private var originName: String? = null

    lateinit var parkingMarkersManager: MapMarkersManager
    lateinit var gasMarkersManager: MapMarkersManager
    lateinit var evMarkersManager: MapMarkersManager

    var weatherDataVisibility = mutableStateOf(true)

    private var safteyScore: RouteSafetyResponse? = null


    private val locationPermissionRequest =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            when {
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true -> {
                    initializeMapComponents()
                }
                else -> {
                    Toast.makeText(this, "Location permissions denied. Please enable permissions in settings.", Toast.LENGTH_LONG).show()
                }
            }
        }
    // formatter for maneuver view
    private val formatterOptions: DistanceFormatterOptions by lazy {

        DistanceFormatterOptions.Builder(applicationContext).build()
    }
    // generates updates to display in maneuver view
    private val maneuverApi: MapboxManeuverApi by lazy {
        MapboxManeuverApi(MapboxDistanceFormatter(formatterOptions))
    }

    private lateinit var placeAutocomplete: PlaceAutocomplete

    private val roadShieldCallback =
        RouteShieldCallback { shields -> maneuverView?.renderManeuverWith(shields) }

    private var weatherData by mutableStateOf<Map<String, Any>?>(null)
    private var locationName by mutableStateOf("")
    private var unitSystem = MainActivity.UnitSystem.IMPERIAL

    @OptIn(ExperimentalPreviewMapboxNavigationAPI::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        var weatherDataVisibilityState by weatherDataVisibility
        super.onCreate(savedInstanceState)
//        setContentView(R.layout.act_androidauto)

//        val currentLocation = navigationLocationProvider.lastLocation
//        if (currentLocation != null){
//            origin = Point.fromLngLat(currentLocation.longitude, currentLocation.latitude)
//        }
//        else{
//            origin = Point.fromLngLat(-84.48326133892063, 42.737285604030966)
//        }

//        yourDestinationEditText2 = findViewById(R.id.yourDestinationEditText2)

        placeAutocomplete = PlaceAutocomplete.create()
        discover = Discover.create()
        // Destination from search activity
        goingTo = Point.fromLngLat(intent.getDoubleExtra("GOING_TO_LON", 0.0), intent.getDoubleExtra("GOING_TO_LAT", 0.0))
        destName = intent.getStringExtra("PLACE_NAME")
        originName = intent.getStringExtra("ORIGIN_NAME")
        origin = Point.fromLngLat(intent.getDoubleExtra("ORIGIN_LON", 0.0), intent.getDoubleExtra("ORIGIN_LAT", 0.0))


        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            initializeMapComponents()
        } else {
            locationPermissionRequest.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION))
        }

        //setContentView(R.layout.act_androidauto)

        // Set up the database listener
        dataListener = FirebaseListener()

        // Listen to the database for user reported hazards
        dataListener.listenToCollection("events") { data ->
            val lat = data["latitude"]
            val lon = data["longitude"]
            val eventType = data["type"]

            val eventText = "$eventType detected ahead at lat: $lat lon: $lon"

            // Create the on-screen annotation
            val latToPass = lat.toString().toDouble()
            val lonToPass = lon.toString().toDouble()
            val eventTypeString = eventType.toString()
            val eventToPass: JsonElement = JsonPrimitive(eventTypeString)

            createUserReportedHazardAnnotation(lonToPass, latToPass, eventToPass)

        }

//        val initialScreen: ConstraintLayout = findViewById(R.id.initialScreen)
        val routeMapInfo: ConstraintLayout = findViewById(R.id.routeMapInfo)
        val avoidanceWaypointScreen: ConstraintLayout = findViewById(R.id.avoidanceWaypointScreen)
        val stepsLayout: ConstraintLayout = findViewById(R.id.stepsScreen)
        val drivingScreen: ConstraintLayout = findViewById(R.id.drivingScreen)
        
        val stepsButton: Button = findViewById(R.id.stepsButton)
        originEditText = findViewById(R.id.originEditText)
        originEditText2 = findViewById(R.id.originEditText2)
        destEditText = findViewById(R.id.destEditText)
        destEditText.setText(destName)
        destEditText2 = findViewById(R.id.destEditText2)
        val startButton: Button = findViewById(R.id.startButton)
        //val backButton1 = findViewById<ImageView>(R.id.backButton1)
        val gasButton = findViewById<ImageButton>(R.id.gasButton)
        val evButton = findViewById<ImageButton>(R.id.evButton)
        val parkingButton = findViewById<ImageButton>(R.id.parkingButton)
        val maneuverView: MapboxManeuverView = findViewById(R.id.maneuverView)
        val avoidanceWaypointButton = findViewById<Button>(R.id.avoidWaypointButton)
        val deleteAvoidanceWaypointButton = findViewById<Button>(R.id.deleteWaypointButton)
        val rerouteButton = findViewById<Button>(R.id.rerouteButton)
        val rerouteButton1 = findViewById<Button>(R.id.rerouteButton1)
        val zoomInButton = findViewById<Button>(R.id.zoomInButton)
        val zoomOutButton = findViewById<Button>(R.id.zoomOutButton)

        val userReportedHazardButton = findViewById<ImageButton>(R.id.userReportedHazardButton)
        val userReportedHazardScrollView = findViewById<ScrollView>(R.id.userHazardScrollView)
        val hazardPotholeButton = findViewById<Button>(R.id.potholeButton)
        val hazardAccidentButton = findViewById<Button>(R.id.accidentButton)
        val hazardStoppedCarButton = findViewById<Button>(R.id.stoppedCarButton)
        val hazardPoliceButton = findViewById<Button>(R.id.policeButton)
        val hazardOtherButton = findViewById<Button>(R.id.otherButton)
        val hazardBackButton = findViewById<Button>(R.id.hazardBackButton)

        val routeOneButton = findViewById<Button>(R.id.routeOneButton)
        val routeTwoButton = findViewById<Button>(R.id.routeTwoButton)
        val routeOneSelection = findViewById<ImageView>(R.id.routeOneSelection)
        val routeTwoSelection = findViewById<ImageView>(R.id.routeTwoSelection)

//        val stepText: TextView = findViewById(R.id.stepText)
        val stepTextView: TextView = findViewById(R.id.stepTextView)
        val closeButton: ImageButton = findViewById(R.id.closeButton)
        val closeButton1: ImageButton = findViewById(R.id.closeButton1)

        // Buttons
//        val routeButton: Button = findViewById(R.id.initRouteButton)
        val routeOneButton1 = findViewById<Button>(R.id.routeOneButton1)
        val routeTwoButton1 = findViewById<Button>(R.id.routeTwoButton1)
        val startButton1 = findViewById<Button>(R.id.startButton1)
        val avoidanceButton: Button = findViewById(R.id.avoidanceButton)
        val endRouteButton: Button = findViewById(R.id.endRouteButton)

        // EditTexts (Ways to type in your Origin and Destination)
//        val yourLocationEditText1: EditText = findViewById(R.id.yourLocationEditText1)
//        val yourLocationEditText2: EditText = findViewById(R.id.yourLocationEditText2)
//        yourLocationEditText1 = findViewById(R.id.yourLocationEditText1)
//        yourLocationEditText2 = findViewById(R.id.yourLocationEditText2)
//        yourDestinationEditText1 = findViewById(R.id.yourDestinationEditText1)
//        yourDestinationEditText2 = findViewById(R.id.yourDestinationEditText2)

        // Route Selection indicators
        val routeOneSelection1 = findViewById<ImageView>(R.id.routeOneSelection1)
        val routeTwoSelection1 = findViewById<ImageView>(R.id.routeTwoSelection1)

        // manevuer view
        findViewById<MapboxManeuverView>(R.id.maneuverView).visibility = INVISIBLE

        // Inital Error Prompt (Initial Screen)
//        val errorPmptTextView: TextView = findViewById(R.id.errorPmptTextView)


//        val recenterButton: ImageButton = findViewById(R.id.recenter_button)

        // Locations
        val annArbor = Point.fromLngLat(-83.73905940719929, 42.28220679177205)
        val eastLansing = Point.fromLngLat(-84.48326133892063, 42.737285604030966)
        val brody = Point.fromLngLat(-84.49559884506826, 42.731708328566086)
        val akers = Point.fromLngLat(-84.46474011623201, 42.72445719623155)
        val egrBuilding = Point.fromLngLat(-84.4813246929783,42.72498751963308)
        val stockbridge = Point.fromLngLat(-84.17945385771522,42.451367546518156)
        val miami = Point.fromLngLat(-80.19140512309467,25.761075223409108)
        val sanFran = Point.fromLngLat(-122.42047733945704,37.775045573286675)


        //var origin: Point? = null
        //var destination: Point? = null

        val locationMap = mapOf(
            "Ann Arbor".lowercase() to annArbor,
            "East Lansing".lowercase() to eastLansing,
            "Brody".lowercase() to brody,
            "Akers".lowercase() to akers,
            "EGR Building".lowercase() to egrBuilding,
            "Stockbridge".lowercase() to stockbridge,
            "Miami".lowercase() to miami,
            "San Fran".lowercase() to sanFran
        )

        //        intent = Intent(this, SearchByText::class.java)
//        startActivity(intent)

//        backButton1?.setOnClickListener() {
//            intent = Intent(this, SearchByText::class.java)
//            startActivity(intent)
//        }



        gasButton?.setOnClickListener() {
            val currentRoutes = mapboxNavigation.getNavigationRoutes()
            val route = currentRoutes[selectedRoute]
            val routeGeometry = route.directionsRoute.geometry()
            val routeCoordinates =
                routeGeometry?.let { it1 -> com.mapbox.geojson.LineString.fromPolyline(it1, 6).coordinates() }
            if (routeCoordinates != null) {
                Log.d("GasSearch", "Route points count: ${routeCoordinates.size}")
            }


            val gasDrawable = ContextCompat.getDrawable(this, R.drawable.gas_station_icon)
            val gasBitmap = gasDrawable?.toBitmap(width = 75, height = 75)

            val gasQuery = DiscoverQuery.Category.GAS_STATION

            if (!showingGas){
                lifecycleScope.launchWhenStarted {
                    // when not showing gas stations search for all on current route
                    val response = routeCoordinates?.let { it1 ->
                        discover.search(gasQuery,
                            it1
                        )
                    }

                    if (response != null) {
                        response.onValue { results ->
                            // Show them on the map with MapMarkersManager
                            if (gasBitmap != null) {
                                gasMarkersManager.showResults(results, gasBitmap)
                                showingGas = true
                            }
                        }.onError { e ->
                            Log.e("GasSearch", "Error: ${e.message}")
                        }
                    }
                }
            }
            else{
                gasMarkersManager.clearMarkers()
                showingGas = false
            }


        }

        evButton?.setOnClickListener() {

            val currentRoutes = mapboxNavigation.getNavigationRoutes()
            val route = currentRoutes[selectedRoute]
            val routeGeometry = route.directionsRoute.geometry()
            val routeCoordinates =
                routeGeometry?.let { it1 -> com.mapbox.geojson.LineString.fromPolyline(it1, 6).coordinates() }
            if (routeCoordinates != null) {
                Log.d("ParkingSearch", "Route points count: ${routeCoordinates.size}")
            }


            val evDrawable = ContextCompat.getDrawable(this, R.drawable.ev_charging_station_icon)
            val evBitmap = evDrawable?.toBitmap(width = 75, height = 75)

            val evQuery = DiscoverQuery.Category.EV_CHARGING_STATION

            if (!showingEv){
                lifecycleScope.launchWhenStarted {
                    // when not showing ev charging stations search for all on current route
                    val response = routeCoordinates?.let { it1 ->
                        discover.search(evQuery,
                            it1
                        )
                    }

                    if (response != null) {
                        response.onValue { results ->
                            // Show them on the map with MapMarkersManager
                            if (evBitmap != null) {
                                evMarkersManager.showResults(results, evBitmap)
                                showingEv = true
                            }
                        }.onError { e ->
                            Log.e("EVSearch", "Error: ${e.message}")
                        }
                    }
                }
            }
            else{
                evMarkersManager.clearMarkers()
                showingEv = false
            }

        }

        parkingButton?.setOnClickListener() {

            val dest = goingTo
            // Create the "parking" category query
            val parkingQuery = DiscoverQuery.Category.PARKING

            val parkingDrawable = ContextCompat.getDrawable(this, R.drawable.parking_marker)
            val parkingBitmap = parkingDrawable?.toBitmap(width = 75, height = 75)

            if (!showingParking){
                lifecycleScope.launchWhenStarted {
                    val response = dest?.let { it1 -> discover.search(parkingQuery, it1) }

                    if (response != null) {
                        response.onValue { results ->
                            // Show them on the map with MapMarkersManager
                            if (parkingBitmap != null) {
                                parkingMarkersManager.showResults(results, parkingBitmap)
                                showingParking = true

                            }
                        }.onError { e ->
                            Log.e("ParkingSearch", "Error: ${e.message}")
                        }
                    }
                }
            }
            else {
                parkingMarkersManager.clearMarkers()
                showingParking = false
            }

        }

        // Route Button (Initial Screen)
        /*routeButton.setOnClickListener {

            val locationText = originEditText.text.toString().trim()
            val destinationText = destEditText.text.toString().trim()

            if (locationText.isEmpty() || destinationText.isEmpty()) {
                errorPmptTextView.visibility = View.VISIBLE
            }
            else {
                errorPmptTextView.visibility = View.INVISIBLE
                initialScreen.visibility = View.GONE
                routeMapInfo.visibility = View.VISIBLE
                initNavigation()
            }
        }*/

        avoidanceButton.setOnClickListener {
            routeMapInfo.visibility = View.GONE
            stepsLayout.visibility = View.GONE
            avoidanceWaypointScreen.visibility = View.VISIBLE
            //destEditText2.setText(destEditText.text.toString())
        }

        endRouteButton.setOnClickListener {
            mapboxNavigation.mapboxReplayer.stop()

            mapView.location.apply {
//                setLocationProvider(navigationLocationProvider)
                this.locationPuck = LocationPuck2D(
                    bearingImage = null,
                    shadowImage = null,
                    scaleExpression = null
                )
                enabled = false
            }
            navigationCamera.requestNavigationCameraToOverview()
//            drivingScreen.visibility = View.GONE
//            initialScreen.visibility = View.VISIBLE
            val intent = Intent(this, SearchByText::class.java)
            startActivity(intent)

        }

        stepsButton.setOnClickListener {
            val instructions = StringBuilder()
            mapboxNavigation.getNavigationRoutes().first().directionsRoute.legs()?.forEach { leg ->
                leg.steps()?.forEach { step ->
                    instructions.append(step.maneuver().instruction()).append("\n")
                }
            }
            stepTextView.text = instructions.toString()
            stepsLayout.visibility = View.VISIBLE

        }

        closeButton.setOnClickListener {
            stepsLayout.visibility = View.GONE
        }

        closeButton1.setOnClickListener {
            avoidanceWaypointScreen.visibility = View.GONE
            routeMapInfo.visibility = View.VISIBLE
        }


/*        // Your Location TextWatcher (populates and takes info from location bar)
//        val textWatcher = object : TextWatcher {
//            override fun afterTextChanged(s: Editable?) {
//                if (yourLocationEditText.hasFocus()) {
//                    yourLocationEditText1.removeTextChangedListener(this)
//                    yourLocationEditText2.removeTextChangedListener(this)
//
//                    yourLocationEditText1.setText(s.toString())
//                    yourLocationEditText2.setText(s.toString())
//
//                    yourLocationEditText1.addTextChangedListener(this)
//                    yourLocationEditText2.addTextChangedListener(this)
//
//                    origin = locationMap[s.toString().lowercase()]
//                }
//                else if (yourLocationEditText1.hasFocus()) {
//                    yourLocationEditText.removeTextChangedListener(this)
//                    yourLocationEditText2.removeTextChangedListener(this)
//
//                    yourLocationEditText.setText(s.toString())
//                    yourLocationEditText2.setText(s.toString())
//
//                    yourLocationEditText.addTextChangedListener(this)
//                    yourLocationEditText2.addTextChangedListener(this)
//
//                    origin = locationMap[s.toString().lowercase()]
//                }
//                else if (yourLocationEditText2.hasFocus()) {
//                    yourLocationEditText.removeTextChangedListener(this)
//                    yourLocationEditText1.removeTextChangedListener(this)
//
//                    yourLocationEditText.setText(s.toString())
//                    yourLocationEditText1.setText(s.toString())
//
//                    yourLocationEditText.addTextChangedListener(this)
//                    yourLocationEditText1.addTextChangedListener(this)
//
//                    origin = locationMap[s.toString().lowercase()]
//                }
//            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        }*/


        // Add TextWatcher to yourDestinationEditText1 to update yourDestinationEditText2
        /*yourDestinationEditText1.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                // Update yourDestinationEditText2 with the new text
                yourDestinationEditText2.setText(s.toString())
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                // No action needed
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // No action needed
            }
        })*/


/*        // Your Location TextWatcher (populates and takes info from location bar)
        val locationTextWatcher = object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (yourLocationEditText1.hasFocus()) {
                    yourLocationEditText2.removeTextChangedListener(this)
                    yourLocationEditText2.setText(s.toString())
                    yourLocationEditText2.addTextChangedListener(this)
                }
                else if (yourLocationEditText2.hasFocus()) {
                    yourLocationEditText1.removeTextChangedListener(this)
                    yourLocationEditText1.setText(s.toString())
                    yourLocationEditText1.addTextChangedListener(this)
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        }

        // Your Destination TextWatcher (populates and takes info from destination bar)
        val textWatcher = object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (yourDestinationEditText1.hasFocus()) {
                    yourDestinationEditText2.removeTextChangedListener(this)
                    yourDestinationEditText2.setText(s.toString())
                    yourDestinationEditText2.addTextChangedListener(this)
                }
                else if (yourDestinationEditText2.hasFocus()) {
                    yourDestinationEditText1.removeTextChangedListener(this)
                    yourDestinationEditText1.setText(s.toString())
                    yourDestinationEditText1.addTextChangedListener(this)
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        }

        // Add the TextWatcher to both EditTexts
        yourDestinationEditText1.addTextChangedListener(textWatcher)
        yourDestinationEditText2.addTextChangedListener(textWatcher)
        yourLocationEditText1.addTextChangedListener(locationTextWatcher)
        yourLocationEditText2.addTextChangedListener(locationTextWatcher)*/

        // TextWatcher for updating the autocomplete search results
        destEditText.addTextChangedListener(object : TextWatcher {

            override fun onTextChanged(text: CharSequence, start: Int, before: Int, count: Int) {
                if (ignoreNextQueryUpdate) {
                    ignoreNextQueryUpdate = false
                } else {
                    // closePlaceCard()
                }

                lifecycleScope.launchWhenStarted {
                    destPlaceAutocompleteUiAdapter.search(text.toString())
                    destResultsView.isVisible = text.isNotEmpty()
                }
            }
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {
                // Nothing to do
            }

            override fun afterTextChanged(s: Editable) {
                // Nothing to do
            }
        })

        destEditText2.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                // Nothing to do
            }

            override fun onTextChanged(text: CharSequence, start: Int, before: Int, count: Int) {
                if (ignoreNextQueryUpdate) {
                    ignoreNextQueryUpdate = false
                } else {
                    // closePlaceCard()
                }
                lifecycleScope.launchWhenStarted {
                    destPlaceAutocompleteUiAdapter2.search(text.toString())
                    destResultsView2.isVisible = text.isNotEmpty()
                }
            }

            override fun afterTextChanged(s: Editable?) {
                // Nothing
            }
        })

        // Initialize destResultsView and its adapter
        destResultsView = findViewById(R.id.dest_results_view)
        destResultsView.initialize(
            SearchResultsView.Configuration(
                commonConfiguration = CommonSearchViewConfiguration()
            )
        )

        destResultsView2 = findViewById(R.id.dest_results_view2)
        destResultsView2.initialize(
            SearchResultsView.Configuration(
                commonConfiguration = CommonSearchViewConfiguration()
            )
        )

        // Initialize destResultsView2 and its adapter
        /*val destResultsView2 = findViewById<SearchResultsView>(R.id.dest_results_view2)
        destResultsView2.initialize(
            SearchResultsView.Configuration(
                commonConfiguration = CommonSearchViewConfiguration()
            )
        )*/

        // TextWatcher for updating the autocomplete search results
       /* yourDestinationEditText2.addTextChangedListener(object : TextWatcher {

            override fun onTextChanged(text: CharSequence, start: Int, before: Int, count: Int) {
                if (ignoreNextQueryUpdate) {
                    ignoreNextQueryUpdate = false
                }
                else {
                    // nothing
                }

                lifecycleScope.launchWhenStarted {
                    destPlaceAutocompleteUiAdapter.search(text.toString())
                    destResultsView2.isVisible = text.isNotEmpty()
                }
            }

            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {
                // Nothing to do
            }

            override fun afterTextChanged(s: Editable) {
                // Nothing to do
            }
        })*/

        // TextWatcher for updating the autocomplete search results
        originEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                // Nothing to do
            }

            override fun onTextChanged(text: CharSequence, start: Int, before: Int, count: Int) {
                if (ignoreNextQueryUpdate) {
                    ignoreNextQueryUpdate = false
                } else {
                    // closePlaceCard()
                }

                lifecycleScope.launchWhenStarted {
                    originPlaceAutocompleteUiAdapter.search(text.toString())
                    originResultsView.isVisible = text.isNotEmpty()
                }
            }

            override fun afterTextChanged(s: Editable?) {
                // Nothing
            }
        })

        originEditText2.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(text: CharSequence?, start: Int, count: Int, after: Int) {
                // Nothing
            }

            override fun onTextChanged(text: CharSequence, start: Int, before: Int, count: Int) {
                if (ignoreNextQueryUpdate) {
                    ignoreNextQueryUpdate = false
                } else {
                    // closePlaceCard()
                }
                lifecycleScope.launchWhenStarted {
                    originPlaceAutocompleteUiAdapter2.search(text.toString())
                    originResultsView2.isVisible = text.isNotEmpty()
                }
            }

            override fun afterTextChanged(s: Editable?) {
                // Nothing
            }

        })

        originResultsView = findViewById(R.id.origin_results_view)
        originResultsView.initialize(
            SearchResultsView.Configuration(
                commonConfiguration = CommonSearchViewConfiguration()
            )
        )

        originResultsView2 = findViewById(R.id.origin_results_view2)
        originResultsView2.initialize(
            SearchResultsView.Configuration(
                commonConfiguration = CommonSearchViewConfiguration()
            ))

        destPlaceAutocompleteUiAdapter = PlaceAutocompleteUiAdapter(
            view = destResultsView,
            placeAutocomplete = placeAutocomplete
        )

        destPlaceAutocompleteUiAdapter2 = PlaceAutocompleteUiAdapter(
            view = destResultsView2,
            placeAutocomplete = placeAutocomplete
        )


        originPlaceAutocompleteUiAdapter = PlaceAutocompleteUiAdapter(
            view = originResultsView,
            placeAutocomplete = placeAutocomplete
        )

        originPlaceAutocompleteUiAdapter2 = PlaceAutocompleteUiAdapter(
            view = originResultsView2,
            placeAutocomplete = placeAutocomplete
        )

        originPlaceAutocompleteUiAdapter.addSearchListener(object : PlaceAutocompleteUiAdapter.SearchListener {
            override fun onSuggestionsShown(suggestions: List<PlaceAutocompleteSuggestion>) {
                // Nothing to do
            }

            override fun onSuggestionSelected(suggestion: PlaceAutocompleteSuggestion) {
                originEditText.setText(suggestion.name)
                originResultsView.isVisible = false
                originEditText2.setText(suggestion.name)


                // Update the origin point
                lifecycleScope.launch {
                    placeAutocomplete.select(suggestion)
                        .onValue { result ->
                            origin = result.coordinate
                        }

                    updateRoute() // update your route using the new destination
                }
            }

            override fun onPopulateQueryClick(suggestion: PlaceAutocompleteSuggestion) {
                originEditText.setText(suggestion.name)
            }

            override fun onError(e: Exception) {
                // Nothing to do
            }



        })

        originPlaceAutocompleteUiAdapter2.addSearchListener(object : PlaceAutocompleteUiAdapter.SearchListener {
            override fun onSuggestionsShown(suggestions: List<PlaceAutocompleteSuggestion>) {
                // Nothing to do
            }
            override fun onSuggestionSelected(suggestion: PlaceAutocompleteSuggestion) {
                originEditText2.setText(suggestion.name)
                originResultsView2.isVisible = false

                // Update the destination point
                lifecycleScope.launch {
                    placeAutocomplete.select(suggestion)
                        .onValue { result ->
                            origin = result.coordinate
                        }

                    updateRoute()
                }
            }
            override fun onPopulateQueryClick(suggestion: PlaceAutocompleteSuggestion) {
                originEditText2.setText(suggestion.name)
            }
            override fun onError(e: Exception) {
                // Nothing to do
            }
        })

        // Listen for suggestions from the autocomplete service
        destPlaceAutocompleteUiAdapter.addSearchListener(object : PlaceAutocompleteUiAdapter.SearchListener {

            override fun onSuggestionsShown(suggestions: List<PlaceAutocompleteSuggestion>) {
                // Nothing to do
            }

            // Show place card when suggestion is selected
            override fun onSuggestionSelected(suggestion: PlaceAutocompleteSuggestion) {
                destEditText.setText(suggestion.name)
                destResultsView.isVisible = false
                destEditText2.setText(suggestion.name)

                // Update the destination point
                lifecycleScope.launch {
                    placeAutocomplete.select(suggestion)
                        .onValue { result ->
                            goingTo = result.coordinate
                        }

                    updateRoute()
                }
            }

            override fun onPopulateQueryClick(suggestion: PlaceAutocompleteSuggestion) {
                destEditText.setText(suggestion.name)
            }

            override fun onError(e: Exception) {
                // Nothing to do
            }

        })

        destPlaceAutocompleteUiAdapter2.addSearchListener(object : PlaceAutocompleteUiAdapter.SearchListener {
            override fun onSuggestionsShown(suggestions: List<PlaceAutocompleteSuggestion>) {
                // Nothing to do
            }

            override fun onSuggestionSelected(suggestion: PlaceAutocompleteSuggestion) {
                destEditText2.setText(suggestion.name)
                destResultsView2.isVisible = false

                // Update the destination point
                lifecycleScope.launch {
                    placeAutocomplete.select(suggestion)
                        .onValue { result ->
                            goingTo = result.coordinate
                        }

                    updateRoute()
                }
            }

            override fun onPopulateQueryClick(suggestion: PlaceAutocompleteSuggestion) {
                destEditText2.setText(suggestion.name)
            }

            override fun onError(e: Exception) {
                // Nothing to do
            }
        })





//        // Your Location
//        yourLocationEditText.addTextChangedListener(textWatcher)
//        yourLocationEditText1.addTextChangedListener(textWatcher)
//        yourLocationEditText2.addTextChangedListener(textWatcher)
//        // Your Destination
//        yourDestinationEditText.addTextChangedListener(destinationTextWatcher)
//        yourDestinationEditText1.addTextChangedListener(destinationTextWatcher)
//        yourDestinationEditText2.addTextChangedListener(destinationTextWatcher)

        /*yourLocationEditText.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                origin = locationMap[s.toString().lowercase()]
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {

            }
        })*/

        /*yourDestinationEditText.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                destination = locationMap[s.toString().lowercase()]
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {

            }
        })*/

        /// Update the route to include all stops
        startButton.setOnClickListener {
            //initNavigation()

            // Temp test code to simulate navigation
            val route = mapboxNavigation.getNavigationRoutes().first().directionsRoute
            stepsLayout.visibility = View.GONE
            routeMapInfo.visibility = View.GONE
            avoidanceWaypointScreen.visibility = View.GONE
            drivingScreen.visibility = View.VISIBLE
            maneuverView.visibility = VISIBLE
            replayData = replayRouteMapper.mapDirectionsRouteGeometry(route)
            mapboxNavigation.mapboxReplayer.clearEvents()
            mapboxNavigation.mapboxReplayer.pushEvents(replayData)
            mapboxNavigation.mapboxReplayer.seekTo(replayData[0])
            mapboxNavigation.mapboxReplayer.play()


            /*if (origin != null && destination != null) {
                val waypoints = mutableListOf(origin!!)
                waypoints.addAll(additionalStops)
                waypoints.add(destination!!)

                mapboxNavigation.requestRoutes(
                    RouteOptions.builder()
                        .applyDefaultNavigationOptions()
                        .profile(DirectionsCriteria.PROFILE_DRIVING_TRAFFIC)
                        .alternatives(true)
                        .coordinatesList(waypoints)
                        .build(),
                    object : NavigationRouterCallback {
                        override fun onCanceled(routeOptions: RouteOptions, routerOrigin: String) {}
                        override fun onFailure(reasons: List<RouterFailure>, routeOptions: RouteOptions) {}
                        override fun onRoutesReady(routes: List<NavigationRoute>, routerOrigin: String) {
                            mapboxNavigation.setNavigationRoutes(routes)
                            navigationCamera.requestNavigationCameraToOverview()
                        }
                    }
                )
            } else {
                Toast.makeText(this, "Please enter valid locations", Toast.LENGTH_SHORT).show()
             }*/
        }

        startButton1.setOnClickListener {
            //initNavigation()
            routeMapInfo.visibility = View.GONE
            stepsLayout.visibility = View.GONE
            avoidanceWaypointScreen.visibility = View.GONE
            drivingScreen.visibility = View.VISIBLE
            maneuverView.visibility = VISIBLE
            // Temp test code to simulate navigation
            val route = mapboxNavigation.getNavigationRoutes().first().directionsRoute
            replayData = replayRouteMapper.mapDirectionsRouteGeometry(route)
            mapboxNavigation.mapboxReplayer.clearEvents()
            mapboxNavigation.mapboxReplayer.pushEvents(replayData)
            mapboxNavigation.mapboxReplayer.seekTo(replayData[0])
            mapboxNavigation.mapboxReplayer.play()
        }


        // Center the map around a specific location
        /*mapView = findViewById(R.id.mapView)
        mapView.mapboxMap.setCamera(
            CameraOptions.Builder()
                .center(Point.fromLngLat(-84.47905053161172, 42.725151212929184)) // Centered at MSU
                .zoom(14.0)
                .build()
        )*/
        // Route Selection switching/Functionality
        fun setupRouteButton(button: Button?, routeSelection: View, otherRouteSelection: View, isRouteTwoButton: Boolean = false) {
            button?.setOnClickListener {
                stepsLayout.visibility = View.GONE
                if (isRouteTwoButton) {

                    if (mapboxNavigation.getNavigationRoutes().size > 1) {

                        routeSelection.visibility = VISIBLE
                        otherRouteSelection.visibility = INVISIBLE

                        val secondRoute = navRoutes[1]
                        val newListOfRoutes = mutableListOf<NavigationRoute>(secondRoute)

                        if (mapboxNavigation.getNavigationRoutes().size > 1) {
                            val firstRoute = navRoutes[0]
                            newListOfRoutes.add(firstRoute)
                        }

                        mapboxNavigation.setNavigationRoutes(newListOfRoutes)
                    }
                }
                else {
                    routeSelection.visibility = VISIBLE
                    otherRouteSelection.visibility = INVISIBLE

                    val firstRoute = navRoutes[0]
                    val newListOfRoutes = mutableListOf<NavigationRoute>(firstRoute)

                    if (mapboxNavigation.getNavigationRoutes().size > 1) {
                        val secondRoute = navRoutes[1]
                        newListOfRoutes.add(secondRoute)
                    }

                    mapboxNavigation.setNavigationRoutes(newListOfRoutes)
                }
            }
        }

        setupRouteButton(routeOneButton, routeOneSelection, routeTwoSelection)
        setupRouteButton(routeTwoButton, routeTwoSelection, routeOneSelection, true)
        setupRouteButton(routeOneButton1, routeOneSelection1, routeTwoSelection1)
        setupRouteButton(routeTwoButton1, routeTwoSelection1, routeOneSelection1, true)

        // Route Selection Functionality
        /*routeOneButton?.setOnClickListener() {
            routeOneSelection.visibility = VISIBLE
            routeTwoSelection.visibility = INVISIBLE

            val firstRoute = navRoutes[0]

            val newListOfRoutes = mutableListOf<NavigationRoute>(firstRoute)

            if (mapboxNavigation.getNavigationRoutes().size > 1){
                val secondRoute = navRoutes[1]

                newListOfRoutes.add(secondRoute)
            }

            mapboxNavigation.setNavigationRoutes(newListOfRoutes)
        }*/

        /*routeTwoButton?.setOnClickListener() {
            if (mapboxNavigation.getNavigationRoutes().size > 1){
                routeOneSelection.visibility = INVISIBLE
                routeTwoSelection.visibility = VISIBLE

                val firstRoute = navRoutes[0]
                val secondRoute = navRoutes[1]

                val newListOfRoutes = mutableListOf<NavigationRoute>(secondRoute, firstRoute)

                mapboxNavigation.setNavigationRoutes(newListOfRoutes)
            }
        }*/

        // Create Avoidance Waypoint Button Functionality
        avoidanceWaypointButton?.setOnClickListener(){
            createAvoidanceWaypoint()
        }

        // Delete Avoidance Waypoint Button Functionality
        deleteAvoidanceWaypointButton?.setOnClickListener() {
            deleteAvoidanceWaypoint()
        }

        // Reroute Button Functionality
        rerouteButton?.setOnClickListener() {
            //Log.i("SafetyResultsBeforeReroute", "Safety Results Before Reroute: $safetyResults")
            stepsLayout.visibility = View.GONE
            initNavigation()
        }
        rerouteButton1?.setOnClickListener() {
            initNavigation()
        }

        // Zoom In Button Functionality
        zoomInButton?.setOnClickListener() {
            zoomInCamera()
        }

        // Zoom Out Button Functionality
        zoomOutButton?.setOnClickListener() {
            zoomOutCamera()
        }

        // User Reported Hazard Functionality
        userReportedHazardButton?.setOnClickListener() {
            weatherDataVisibilityState = false
            userReportedHazardScrollView.visibility = VISIBLE
            userReportedHazardButton.visibility = INVISIBLE
            zoomInButton.visibility = INVISIBLE
            zoomOutButton.visibility = INVISIBLE
            gasButton.visibility = INVISIBLE
            evButton.visibility = INVISIBLE
            parkingButton.visibility = INVISIBLE
        }

        // Pothole Hazard Button Functionality
        hazardPotholeButton?.setOnClickListener() {
            userReportedHazardScrollView.visibility = GONE

            // Create the Pothole Event
            createUserReportedHazard(navigationLocationProvider, "pothole")
        }

        // Accident Hazard Button Functionality
        hazardAccidentButton?.setOnClickListener() {
            userReportedHazardScrollView.visibility = GONE

            // Create the Accident Event
            createUserReportedHazard(navigationLocationProvider, "accident")
        }

        // Stopped Car Hazard Button Functionality
        hazardStoppedCarButton?.setOnClickListener() {
            userReportedHazardScrollView.visibility = GONE

            // Create the Stopped Car Event
            createUserReportedHazard(navigationLocationProvider, "stopped car")
        }

        // Police Hazard Button Functionality
        hazardPoliceButton?.setOnClickListener() {
            userReportedHazardScrollView.visibility = GONE

            // Create the Police Event
            createUserReportedHazard(navigationLocationProvider, "police")
        }

        // Other Hazard Button Functionality
        hazardOtherButton?.setOnClickListener() {
            userReportedHazardScrollView.visibility = GONE

            // Create the Other Event
            createUserReportedHazard(navigationLocationProvider, "other")
        }

        // Hazard Menu Back Button Functionality
        hazardBackButton?.setOnClickListener() {
            userReportedHazardScrollView.visibility = GONE
            userReportedHazardButton.visibility = VISIBLE
            weatherDataVisibilityState = true
            zoomInButton.visibility = VISIBLE
            zoomOutButton.visibility = VISIBLE
            gasButton.visibility = VISIBLE
            evButton.visibility = VISIBLE
            parkingButton.visibility = VISIBLE
        }

        setupWeatherData()
    }

    private fun showAddStopDialog(stop: Point, name: String?) {
        AlertDialog.Builder(this)
            .setTitle("Add Stop")
            .setMessage("Do you want to add '${name ?: "this location"}' as a stop?")
            .setPositiveButton("Yes") { _, _ ->
                addStopToRoute(stop)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDeleteStopDialog(stop: Point, name: String?) {
        AlertDialog.Builder(this)
            .setTitle("Remove Stop")
            .setMessage("Do you want to remove '${name ?: "this location"}' as a stop?")
            .setPositiveButton("Yes") { _, _ ->
                removeStopFromRoute(stop)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // add an intermediate stop to the route
    private fun addStopToRoute(stop: Point) {
        // Add the stop to our list of intermediate stops.
        intermediateStops.add(stop)

        // Build the new list of coordinates:
        // Order: origin -> intermediate stops -> destination.
        val newRouteCoordinates = mutableListOf<Point>()
        origin?.let { newRouteCoordinates.add(it) }
        newRouteCoordinates.addAll(intermediateStops)
        goingTo?.let { newRouteCoordinates.add(it) }

        // Build new route options
        val routeOptions = RouteOptions.builder()
            .applyDefaultNavigationOptions()
            .profile(DirectionsCriteria.PROFILE_DRIVING_TRAFFIC)
            .coordinatesList(newRouteCoordinates)
            .geometries(DirectionsCriteria.GEOMETRY_POLYLINE6)
            .build()

        mapboxNavigation.requestRoutes(routeOptions, object : NavigationRouterCallback {
            override fun onRoutesReady(routes: List<NavigationRoute>, routerOrigin: String) {
                // Update the active route in the navigation session.
                mapboxNavigation.setNavigationRoutes(routes)
                Toast.makeText(this@AndroidAutoActivity, "Stop added!", Toast.LENGTH_SHORT).show()
            }

            override fun onFailure(reasons: List<RouterFailure>, routeOptions: RouteOptions) {
                Toast.makeText(this@AndroidAutoActivity, "Failed to add stop", Toast.LENGTH_SHORT).show()
            }

            override fun onCanceled(routeOptions: RouteOptions, routerOrigin: String) {
                // nothing to do here
            }
        })
    }

    private fun removeStopFromRoute(stop: Point) {
        // Remove the stop from our list of intermediate stops.
        intermediateStops.remove(stop)
        // Build the new list of coordinates:
        // Order: origin -> intermediate stops -> destination.
        val newRouteCoordinates = mutableListOf<Point>()
        origin?.let { newRouteCoordinates.add(it) }
        newRouteCoordinates.addAll(intermediateStops)
        goingTo?.let { newRouteCoordinates.add(it) }

        // Build new route options
        val routeOptions = RouteOptions.builder()
            .applyDefaultNavigationOptions()
            .profile(DirectionsCriteria.PROFILE_DRIVING_TRAFFIC)
            .coordinatesList(newRouteCoordinates)
            .geometries(DirectionsCriteria.GEOMETRY_POLYLINE6)
            .build()

        mapboxNavigation.requestRoutes(routeOptions, object : NavigationRouterCallback {
            override fun onRoutesReady(routes: List<NavigationRoute>, routerOrigin: String) {
                // Update the active route in the navigation session.
                mapboxNavigation.setNavigationRoutes(routes)
                Toast.makeText(this@AndroidAutoActivity, "Stop removed!", Toast.LENGTH_SHORT).show()
            }
            override fun onFailure(reasons: List<RouterFailure>, routeOptions: RouteOptions) {
                Toast.makeText(this@AndroidAutoActivity, "Failed to remove stop", Toast.LENGTH_SHORT).show()
            }
            override fun onCanceled(routeOptions: RouteOptions, routerOrigin: String) {
                // nothing to do here
            }
        })

    }

    // Close search results view when tapping outside of it
    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        ev?.let { event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                // Dismiss origin search results if visible and tap is outside its bounds
                if (originResultsView.visibility == View.VISIBLE) {
                    val rect = Rect()
                    originResultsView.getGlobalVisibleRect(rect)
                    if (!rect.contains(event.rawX.toInt(), event.rawY.toInt())) {
                        originResultsView.visibility = View.GONE
                    }
                }
                // Do the same for destination search results
                if (destResultsView.visibility == View.VISIBLE) {
                    val rect = Rect()
                    destResultsView.getGlobalVisibleRect(rect)
                    if (!rect.contains(event.rawX.toInt(), event.rawY.toInt())) {
                        destResultsView.visibility = View.GONE
                    }
                }

                if (originResultsView2.visibility == View.VISIBLE) {
                    val rect = Rect()
                    originResultsView2.getGlobalVisibleRect(rect)
                    if (!rect.contains(event.rawX.toInt(), event.rawY.toInt())) {
                        originResultsView2.visibility = View.GONE
                    }
                }

                if (destResultsView2.visibility == View.VISIBLE) {
                    val rect = Rect()
                    destResultsView2.getGlobalVisibleRect(rect)
                    if (!rect.contains(event.rawX.toInt(), event.rawY.toInt())) {
                        destResultsView2.visibility = View.GONE
                    }
                }
            }
        }
        return super.dispatchTouchEvent(ev)
    }

    private fun initializeMapComponents() {
        setContentView(R.layout.act_androidauto)
//        setContentView(R.layout.activity_main)
        mapView = findViewById(R.id.mapView)
        gasMarkersManager = MapMarkersManager(mapView).apply {
            // set a click listener for markers
            onResultClickListener = { discoverResult ->
                // Prompt to add or remove gas station as stop
                val stop = discoverResult.coordinate
                if (intermediateStops.contains(stop)){
                    showDeleteStopDialog(stop, discoverResult.name)
                }
                else{
                    showAddStopDialog(stop, discoverResult.name)
                }
            }
        }
        evMarkersManager = MapMarkersManager(mapView).apply {
            // set a click listener for markers
            onResultClickListener = { discoverResult ->
                // Prompt to add or remove charging station as stop
                val stop = discoverResult.coordinate
                if (intermediateStops.contains(stop)){
                    showDeleteStopDialog(stop, discoverResult.name)
                }
                else{
                    showAddStopDialog(stop, discoverResult.name)
                }
            }
        }
        parkingMarkersManager = MapMarkersManager(mapView).apply {
            // set a click listener for markers
            onResultClickListener = { discoverResult ->
                // Prompt to add or remove parking location as stop
                val stop = discoverResult.coordinate
                if (intermediateStops.contains(stop)){
                    showDeleteStopDialog(stop, discoverResult.name)
                }
                else{
                    showAddStopDialog(stop, discoverResult.name)
                }
            }
        }

        mapView.mapboxMap.setCamera(
            CameraOptions.Builder()
                .center(Point.fromLngLat(-84.47905053161172, 42.725151212929184)) // Akers Hall Location
                .zoom(14.0)
                .build()
        )

        mapView.location.apply {
            setLocationProvider(navigationLocationProvider)
            locationPuck = LocationPuck2D()
            enabled = true
        }


        viewportDataSource = MapboxNavigationViewportDataSource(mapView.mapboxMap)
        val pixelDensity = this.resources.displayMetrics.density
        viewportDataSource.overviewPadding = EdgeInsets(
            50.0 * pixelDensity,
            250.0 * pixelDensity,
            50.0 * pixelDensity,
            0.0 * pixelDensity
        )
        viewportDataSource.followingPadding =
            EdgeInsets(180.0 * pixelDensity, 40.0 * pixelDensity, 150.0 * pixelDensity, 40.0 * pixelDensity)

        navigationCamera = NavigationCamera(mapView.mapboxMap, mapView.camera, viewportDataSource)
        routeLineApi = MapboxRouteLineApi(MapboxRouteLineApiOptions.Builder().build())
        val customColors = RouteLineColorResources.Builder().routeDefaultColor(android.graphics.Color.parseColor("green")).build()
        val routeLineViewOptions = MapboxRouteLineViewOptions.Builder(this).routeLineColorResources(customColors).build()
        routeLineView = MapboxRouteLineView(routeLineViewOptions)

        // Initialize ManeuverView
        maneuverView = findViewById<MapboxManeuverView>(R.id.maneuverView)


        val annotationApi = mapView.annotations
        avoidanceWaypointAnnotationManager = annotationApi.createCircleAnnotationManager()
        avoidanceWaypointAnnotationManager.addDragListener(object : OnCircleAnnotationDragListener {
            override fun onAnnotationDrag(annotation: Annotation<*>) {
                // Nothing
            }

            override fun onAnnotationDragStarted(annotation: Annotation<*>) {
                // Nothing
            }

            override fun onAnnotationDragFinished(annotation: Annotation<*>) {
                val annotationGeometry = annotation.geometry
                val annotationData = annotationGeometry.toString()

                if (annotationGeometry.type() == "Point") {
                    val openBracketIndex = annotationData.indexOf("[")
                    val commaIndex = annotationData.indexOf(",", openBracketIndex)
                    val closeBracketIndex = annotationData.indexOf("]")

                    val annotationLong = annotationData.substring(openBracketIndex + 1, commaIndex).toDouble()
                    val annotationLat = annotationData.substring(commaIndex + 1, closeBracketIndex).toDouble()

                    if (mapView.mapboxMap.cameraState.zoom < 18.0) {
                        val cameraOptions = CameraOptions.Builder()
                            .center(Point.fromLngLat(annotationLong, annotationLat))
                            .zoom(16.0)
                            .build()

                        mapView.mapboxMap.easeTo(
                            cameraOptions,
                            MapAnimationOptions.mapAnimationOptions {
                                duration(1_000)
                            }
                        )
                    }
                }
            }
        })

        userReportedHazardAnnotationManager = annotationApi.createCircleAnnotationManager()
        userReportedHazardAnnotationManager.addClickListener(object :
            OnCircleAnnotationClickListener {
            override fun onAnnotationClick(annotation: CircleAnnotation): Boolean {
                val eventType = annotation.getData()
                if (eventType != null) {
                    val eventString = eventType.toString()
                    Toast.makeText(baseContext, eventString, LENGTH_SHORT).show()
                }

                return true
            }
        })

        createWeatherComposeView()
    }

    private val routesObserver = RoutesObserver { routeUpdateResult ->
        if (routeUpdateResult.navigationRoutes.isNotEmpty()) {
            routeLineApi.setNavigationRoutes(routeUpdateResult.navigationRoutes) { value ->
                mapView.mapboxMap.style?.apply {
                    routeLineView.renderRouteDrawData(this, value)
                    routeLineView.showAlternativeRoutes(this)
                }
            }

            viewportDataSource.onRouteChanged(routeUpdateResult.navigationRoutes.first())
            viewportDataSource.evaluate()
            navigationCamera.requestNavigationCameraToOverview()
        }
    }

    private val locationObserver = object : LocationObserver {
        override fun onNewRawLocation(rawLocation: Location) {}

        override fun onNewLocationMatcherResult(locationMatcherResult: LocationMatcherResult) {
            val enhancedLocation = locationMatcherResult.enhancedLocation
            navigationLocationProvider.changePosition(
                location = enhancedLocation,
                keyPoints = locationMatcherResult.keyPoints,
            )

            viewportDataSource.onLocationChanged(enhancedLocation)
            viewportDataSource.evaluate()
            navigationCamera.requestNavigationCameraToFollowing()

            if (Math.random() < 0.05) {
                setupWeatherData()
            }
        }
    }

    @OptIn(ExperimentalPreviewMapboxNavigationAPI::class)
    private val mapboxNavigation: MapboxNavigation by requireMapboxNavigation(
        onResumedObserver = object : MapboxNavigationObserver {
            @SuppressLint("MissingPermission")
            override fun onAttached(mapboxNavigation: MapboxNavigation) {
                mapboxNavigation.registerRoutesObserver(routesObserver)
                mapboxNavigation.registerLocationObserver(locationObserver)
                mapboxNavigation.registerRouteProgressObserver(routeProgressObserver)

                replayProgressObserver =
                    ReplayProgressObserver(mapboxNavigation.mapboxReplayer)
                mapboxNavigation.registerRouteProgressObserver(replayProgressObserver)
                mapboxNavigation.startReplayTripSession()

            }

            override fun onDetached(mapboxNavigation: MapboxNavigation) {}
        },
        onInitialize = this::initNavigation
    )

    @OptIn(ExperimentalPreviewMapboxNavigationAPI::class)
    private fun initNavigation() {
        MapboxNavigationApp.setup(NavigationOptions.Builder(this).build())

        mapView.location.apply {
            setLocationProvider(navigationLocationProvider)
            this.locationPuck = createDefault2DPuck()
            enabled = true
        }

        // Attach a listener to update the origin whenever the location changes
        mapView.location.addOnIndicatorPositionChangedListener { point ->
            // point is a Mapbox GeoJSON Point containing longitude and latitude
            origin = point
            Log.d("LocationUpdate", "Origin updated: $origin")
        }

        val waypoints = mutableListOf(origin).apply {
            addAll(additionalStops)
            add(goingTo)
        }

        //val origin = Point.fromLngLat(-84.49559884506826, 42.731708328566086)
        //val destination = Point.fromLngLat(-84.46474011623201, 42.72445719623155)
//        val annArbor = Point.fromLngLat(-83.73905940719929, 42.28220679177205)
//        val eastLansing = Point.fromLngLat(-84.48326133892063, 42.737285604030966)
//        val brody = Point.fromLngLat(-84.49559884506826, 42.731708328566086)
//        val akers = Point.fromLngLat(-84.46474011623201, 42.72445719623155)

        val allPointsToExlude = mutableListOf<Point>()
        for (annotation in avoidanceWaypointAnnotationManager.annotations) {
            allPointsToExlude.add(annotation.point)
        }

        var exclusionPoints: Exclude? = null
        if (allPointsToExlude.isNotEmpty()) {
            exclusionPoints = Exclude.builder()
                .points(allPointsToExlude)
                .build()
        }

        mapboxNavigation.requestRoutes(

            RouteOptions.builder()
                .applyDefaultNavigationOptions()
                .profile(DirectionsCriteria.PROFILE_DRIVING_TRAFFIC)
                .alternatives(true)
                .apply {
                    if (exclusionPoints != null) {
                        excludeObject(exclusionPoints)
                    }
                }
                //.coordinatesList(listOf(origin, destination))
                .coordinatesList(waypoints)
                .build(),
            object : NavigationRouterCallback {
                override fun onCanceled(routeOptions: RouteOptions, routerOrigin: String) {}

                override fun onFailure(reasons: List<RouterFailure>, routeOptions: RouteOptions) {}

                override fun onRoutesReady(routes: List<NavigationRoute>, routerOrigin: String) {
                    mapboxNavigation.setNavigationRoutes(routes)
                    navRoutes = routes

                    // For the steps
//                    mapboxNavigation.getNavigationRoutes().first().directionsRoute.legs().forEach { leg ->
//                        leg.steps().forEach { step ->
//                            println(step.maneuver().instruction())
//                        }
//                    }
                    
                    // Calculate distance and duration
                    val route = routes.firstOrNull()?.directionsRoute
                    if (route != null) {
                        val distance = route.distance() / 1609.34 // Convert meters to miles
                        val duration = route.duration() / 60 // Convert seconds to minutes

                        // Update the TextView with the distance and duration
                        val routeOneText: TextView = findViewById(R.id.routeOneText)
                        val routeOneText1: TextView = findViewById(R.id.routeOneText1)
                        routeOneText.text = String.format("%.1f miles (%.1f min)", distance, duration)
                        routeOneText1.text = String.format("%.1f miles (%.1f min)", distance, duration)
                    }

                    val routeTwoText = findViewById<TextView>(R.id.routeTwoText)
                    val routeTwoText1 = findViewById<TextView>(R.id.routeTwoText1)
                    if (routes.size > 1){
                        val distance = routes[1].directionsRoute.distance() / 1609.34 // Convert meters to miles
                        val duration = routes[1].directionsRoute.duration() / 60 //Convert seconds to minutes

                        // Update the TextView
                        routeTwoText.text = String.format("%.1f miles (%.1f min)", distance, duration)
                        routeTwoText1.text = String.format("%.1f miles (%.1f min)", distance, duration)
                    }
                    else {
                        routeTwoText.text = "No Routes Found."
                        routeTwoText1.text = "No Routes Found."
                    }


                    safteyScore = calcSafetyScoresNew(navRoutes)
                    Log.i("SafetyResults", "Safety Results: $safteyScore")

                    // Reset Button UI While Calculating new scores
                    val routeOneButton = findViewById<Button>(R.id.routeOneButton)
                    val routeTwoButton = findViewById<Button>(R.id.routeTwoButton)
                    val routeOneButtonAvoidance = findViewById<Button>(R.id.routeOneButton1)
                    val routeTwoButtonAvoidance = findViewById<Button>(R.id.routeTwoButton1)


                    routeOneButton.text = "Pending..."
                    routeTwoButton.text = "Pending..."
                    routeOneButtonAvoidance.text = "Pending..."
                    routeTwoButtonAvoidance.text = "Pending..."

                    routeOneButton.backgroundTintList = ColorStateList.valueOf(AndroidColor.parseColor("#808080"))
                    routeOneButtonAvoidance.backgroundTintList = ColorStateList.valueOf(AndroidColor.parseColor("#808080"))
                    routeTwoButton.backgroundTintList = ColorStateList.valueOf(AndroidColor.parseColor("#808080"))
                    routeTwoButtonAvoidance.backgroundTintList = ColorStateList.valueOf(AndroidColor.parseColor("#808080"))

                }
            }
        )
    }

    private fun updateRoute() {
        // Make sure both coordinates are available.

        if (origin != null && goingTo != null) {
            val coordinates = listOf(origin!!, goingTo!!)
            val routeOptions = RouteOptions.builder()
                .applyDefaultNavigationOptions()
                .profile(DirectionsCriteria.PROFILE_DRIVING_TRAFFIC)
                .coordinatesList(coordinates)
                .geometries(DirectionsCriteria.GEOMETRY_POLYLINE6)
                .build()

            // Request new routes with the updated options.
            mapboxNavigation.requestRoutes(routeOptions, object : NavigationRouterCallback {
                override fun onRoutesReady(routes: List<NavigationRoute>, routerOrigin: String) {
                    // Set the new route so navigation updates accordingly.
                    mapboxNavigation.setNavigationRoutes(routes)

                    // Redraw the route line.
                    routeLineApi.setNavigationRoutes(routes) { value ->
                        mapView.mapboxMap.style?.apply {
                            routeLineView.renderRouteDrawData(this, value)
                            routeLineView.showAlternativeRoutes(this)
                        }
                    }

                    // Update the camera viewport to account for the new route.
                    viewportDataSource.onRouteChanged(routes.first())
                    viewportDataSource.evaluate()

                    navigationCamera.requestNavigationCameraToOverview()
                    Toast.makeText(this@AndroidAutoActivity, "New route generated", Toast.LENGTH_SHORT).show()
                }
                override fun onFailure(reasons: List<RouterFailure>, routeOptions: RouteOptions) {
                    Toast.makeText(this@AndroidAutoActivity, "Failed to generate route", Toast.LENGTH_SHORT).show()
                }
                override fun onCanceled(routeOptions: RouteOptions, routerOrigin: String) {
                    // Handle if necessary
                }
            })
        } else {
            Toast.makeText(this, "Please set both origin and destination.", Toast.LENGTH_SHORT).show()
        }

    }

    // Function that creates the avoidance waypoints
    private fun createAvoidanceWaypoint() {
        // Limit the amount of avoidance waypoints the user can place to 10
        if (avoidanceWaypointAnnotationManager.annotations.size < 10) {
            val spawnPoint = mapView.mapboxMap.cameraState.center

            var zoomAmount = mapView.mapboxMap.cameraState.zoom
            // Setup the zoom amount, don't zoom in farther than 14
            if (mapView.mapboxMap.cameraState.zoom < 14.0) {
                zoomAmount = mapView.mapboxMap.cameraState.zoom + 2.0
            }

            // Setup the Waypoint
            val waypointAnnotationOptions: CircleAnnotationOptions = CircleAnnotationOptions()
                .withPoint(spawnPoint)
                .withCircleRadius(8.0)
                .withCircleColor("#AA0000")
                .withCircleOpacity(0.5)
                .withCircleStrokeWidth(2.0)
                .withCircleStrokeColor("#ffffff")
                .withDraggable(true)

            // Add the waypoint object to the annotation manager
            avoidanceWaypointAnnotationManager.create(waypointAnnotationOptions)

            // Move the camera to focus on the newly create waypoint
            val cameraOptions = CameraOptions.Builder()
                .center(spawnPoint)
                .zoom(zoomAmount)
                .build()

            mapView.mapboxMap.easeTo(
                cameraOptions,
                MapAnimationOptions.mapAnimationOptions {
                    duration(1_000)
                }
            )
        }
        else {
            Toast.makeText(this, "Only a Maximum of 10 Avoidance Waypoints Can be Placed", LENGTH_SHORT).show()
        }
    }

    // Function the deletes the avoidance waypoints
    // deletes the most recently created waypoint
    private fun deleteAvoidanceWaypoint() {
        if (avoidanceWaypointAnnotationManager.annotations.isNotEmpty()){
            avoidanceWaypointAnnotationManager.delete(avoidanceWaypointAnnotationManager.annotations.last())
            Toast.makeText(this, "Avoidance Waypoint Deleted", LENGTH_SHORT).show()
        }
    }

    // Function that zooms the camera in
    private fun zoomInCamera() {
        val mapboxCamera = mapView.mapboxMap.cameraState
        val cameraOptions = CameraOptions.Builder()
            .center(mapboxCamera.center)
            .zoom(mapboxCamera.zoom + 2.0)
            .build()

        mapView.mapboxMap.easeTo(
            cameraOptions,
            MapAnimationOptions.mapAnimationOptions {
                duration(1_000)
            }
        )
    }

    private fun zoomOutCamera() {
        val mapboxCamera = mapView.mapboxMap.cameraState
        val cameraOptions = CameraOptions.Builder()
            .center(mapboxCamera.center)
            .zoom(mapboxCamera.zoom - 2.0)
            .build()

        mapView.mapboxMap.easeTo(
            cameraOptions,
            MapAnimationOptions.mapAnimationOptions {
                duration(1_000)
            }
        )
    }

    @SuppressLint("CoroutineCreationDuringComposition")
    //@Composable
    // Function that get the safety scores for the routes
    private fun calcSafetyScoresNew(routes: List<NavigationRoute>): RouteSafetyResponse? {
        var count = 0
        var routesMap: MutableMap<String, List<Coordinate>> = mutableMapOf()
        for (route in routes){
            count += 1
            val routeLegs = route.directionsRoute.legs()
            var listOfPoints = mutableListOf<Coordinate>()
            if (routeLegs != null) {
                for (leg in routeLegs) {
                    if (leg.steps() != null){
                        for (step in leg.steps()!!) {
                            if (step.intersections() != null) {
                                for (intersection in step.intersections()!!) {
                                    val currCoordinate = Coordinate(
                                        lat = intersection.location().latitude().toFloat(),
                                        lng = intersection.location().longitude().toFloat()
                                    )

                                    listOfPoints.add(currCoordinate)
                                }
                            }
                        }
                    }
                }

                routesMap += "route $count" to listOfPoints
            }
        }

        val routesCoordinate = RouteCoordinates(
            routeCoordinates = routesMap
        )

        lifecycleScope.launch {
            try {
                val result = backendApiInterface.getRouteSafetyNew(routesCoordinate)
                Log.i("SafetyCalculation","Safety Score Returned: $result")
                safteyScore = result

                // Call updateRouteButtons on the main thread after we have the result
                runOnUiThread {
                    updateRouteButtons()
                }
            } catch (e: Exception) {
                Log.i("SafetyCalculation","Error calculating safety score: ${e.message}")
            }
        }

        return null
    }

    val safetyColorMap = mapOf(
        "Very Safe" to "#00AA00",     // Green
        "Safe" to "#66BB6A",          // Light Green
        "Moderate" to "#FFEB3B",      // Yellow
        "Unsafe" to "#FF9800",        // Orange
        "Very Unsafe" to "#F44336"    // Red
    )

    private fun getSafetyColor(safetyRating: String): Int {
        val colorHex = safetyColorMap[safetyRating] ?: "#CCCCCC" // Light grey
        return AndroidColor.parseColor(colorHex)
    }

    private fun updateRouteButtons() {
        val safeButton = findViewById<Button>(R.id.routeOneButton)
        val dangerButton = findViewById<Button>(R.id.routeTwoButton)
        val safeButtonAvoidance = findViewById<Button>(R.id.routeOneButton1)
        val dangerButtonAvoidance = findViewById<Button>(R.id.routeTwoButton1)


        val route1Text = safteyScore?.routeSeverities?.get("route 1")?.safetyRating
            ?: "Unsure"

        val route2Text = safteyScore?.routeSeverities?.get("route 2")?.safetyRating
            ?: "Unsure"

        safeButton.text = route1Text
        safeButtonAvoidance.text = route1Text
        dangerButton.text = route2Text
        dangerButtonAvoidance.text = route2Text

        safeButton.backgroundTintList =  ColorStateList.valueOf(getSafetyColor(route1Text))
        safeButtonAvoidance.backgroundTintList =  ColorStateList.valueOf(getSafetyColor(route1Text))
        dangerButton.backgroundTintList =  ColorStateList.valueOf(getSafetyColor(route2Text))
        dangerButtonAvoidance.backgroundTintList =  ColorStateList.valueOf(getSafetyColor(route2Text))
    }


    // Creates a user reported hazard annotation so user reported hazards can be displayed
    // on the map
    private fun createUserReportedHazardAnnotation(lon: Double, lat: Double, event: JsonElement) {
        val userReportedHazardAnnotation: CircleAnnotationOptions = CircleAnnotationOptions()
            .withPoint(Point.fromLngLat(lon, lat))
            .withCircleRadius(8.0)
            .withCircleColor("#DC6F1A")
            .withCircleOpacity(0.5)
            .withCircleStrokeWidth(2.0)
            .withCircleStrokeColor("#ffffff")
            .withData(event)

        userReportedHazardAnnotationManager.create(userReportedHazardAnnotation)
    }

    // Creates a user reported hazard and pushes it to the database
    private fun createUserReportedHazard(locationProvider: NavigationLocationProvider, passedType: String) {
        val lat = locationProvider.lastLocation?.latitude?.toFloat()!!
        val lng = locationProvider.lastLocation?.longitude?.toFloat()!!

        val event = Event(
            type = passedType,
            latitude = lat,
            longitude = lng,
            timestamp = Timestamp.now().seconds.toInt() + 1000
        )

        lifecycleScope.launch {
            try {
                val result = backendApiInterface.createEvent(event)
                Log.i("HazardCreation", "Event created with ID: ${result.id}")
            } catch (e: Exception) {
                Log.i("HazardCreation", "Error creating event: ${e.message}")
            }
        }
    }

    // maneuver instructions
    private val routeProgressObserver = object : RouteProgressObserver {
        override fun onRouteProgressChanged(routeProgress: RouteProgress) {
            val maneuvers = maneuverApi.getManeuvers(routeProgress)
            maneuverView?.renderManeuvers(maneuvers)

            // Variables for ETA, Duration, and Distance
            val etaTextView: TextView = findViewById(R.id.etaTextView)
            val arrTimeTextView: TextView = findViewById(R.id.arrTimeTextView)
            val milesLeftTextView: TextView = findViewById(R.id.milesLeftTextView)
            val remainingDuration: Long = routeProgress.durationRemaining.toLong()
            val remainingDistance = routeProgress.distanceRemaining

            // Calculate remaining time and distance
            val hours = (remainingDuration / 3600).toInt()
            val minutes = ((remainingDuration % 3600) / 60).toInt()
            val milesRemaining = remainingDistance / 1609.34

            // Calculate Estimated Time of Arrival (ETA)
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = System.currentTimeMillis() + remainingDuration * 1000
            etaTextView.text = DateFormat.format("h:mm a", calendar).toString()

            // Calculate Duration Left (Time)
            arrTimeTextView.text = when {
                hours > 0 -> "${hours}h ${minutes}min"
                minutes > 0 -> "${minutes}min"
                else -> "Less than 1min"
            }

            // Calculate Distance Left
            milesLeftTextView.text = String.format("%.1f mi", milesRemaining)

        }
    }

    private fun setupWeatherData() {
        Log.d("WeatherDebug", "Setting up weather data")
        lifecycleScope.launch {
            val location = navigationLocationProvider.lastLocation
            var latitude: Double = 0.0
            var longitude: Double = 0.0
            if (origin?.latitude() != null) {
                latitude = origin!!.latitude()
            }
            if (origin?.longitude() != null) {
                longitude = origin!!.longitude()
            }
            //val latitude = location?.latitude ?: origin?.latitude()
            //val longitude = location?.longitude ?: origin?.longitude()


            Log.d("WeatherDebug", "Fetching weather for: $latitude, $longitude")

            val data = MainActivity.fetchWeatherData(this@AndroidAutoActivity, latitude, longitude)
            Log.d("WeatherDebug", "Weather data received: ${data != null}")
            weatherData = data

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                MainActivity.getAddressFromLocation(this@AndroidAutoActivity, latitude, longitude) { address ->
                    locationName = address
                    Log.d("WeatherDebug", "Location name received: $address")
                }
            }
        }
    }

    private fun createWeatherComposeView() {
        if (weatherDataVisibility.value == true) {
            val weatherComposeView = ComposeView(this).apply {
                id = View.generateViewId()
                elevation = 1000f
                translationZ = 1000f
            }

            setupWeatherUI(weatherComposeView)

            val rootView = findViewById<View>(android.R.id.content) as ViewGroup

            val layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.BOTTOM or Gravity.END
                bottomMargin = (-8 * resources.displayMetrics.density).toInt()
                rightMargin = (50 * resources.displayMetrics.density).toInt()
            }

            rootView.addView(weatherComposeView, layoutParams)

            Log.d("WeatherDebug", "Weather ComposeView added to layout")
        }
    }

    private fun setupWeatherUI(composeView: ComposeView) {
            composeView.setContent {
                if (weatherDataVisibility.value == true) {
                Log.d(
                    "WeatherDebug",
                    "Setting up weather UI content, data available: ${weatherData != null}"
                )

                if (weatherData == null) {
                    Card(
                        modifier = Modifier
                            .padding(16.dp)
                            .wrapContentWidth(),
                        shape = RoundedCornerShape(10.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f))
                    ) {
                        Text(
                            text = "Loading weather...",
                            modifier = Modifier.padding(12.dp),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                } else {
                    val data = weatherData!!
                    val temperature = data["temperature"] as Double
                    val aqi = data["air_quality_index"] as Int
                    val aqiColor = MainActivity.getAqiColor(aqi)

                    Card(
                        modifier = Modifier
                            .padding(16.dp)
                            .wrapContentWidth(),
                        shape = RoundedCornerShape(10.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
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
                                    text = MainActivity.formatTemperature(temperature, unitSystem),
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

                                val weatherId = (data["weather_id"] as? Number)?.toInt() ?: 800
                                val visibility = (data["visibility"] as? Number)?.toInt() ?: 10000
                                val windSpeed = (data["wind_speed"] as? Number)?.toDouble() ?: 0.0

                                val drivabilityRating = DrivabilityRatingUtil.determineDrivabilityRating(
                                    weatherId = weatherId,
                                    visibility = visibility,
                                    windSpeed = windSpeed
                                )

                                CompactDrivabilityRating(
                                    rating = drivabilityRating,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        maneuverApi.cancel()
        mapboxNavigation.unregisterRouteProgressObserver(routeProgressObserver)
    }


    /*// This function gets the safety ratings for the routes returned
    private fun calcSafetyRatings(routes: List<NavigationRoute>): SafetyReturnData? {
        var routeCount = 0
        var routesMap: MutableMap<String, List<Coordinate>> = mutableMapOf()

        // Add the points from each route to a list so we can pass it to the ML model
        for (route in routes) {
            routeCount += 1
            var routeLegs = route.directionsRoute.legs()
            var listOfCoordinates = mutableListOf<Coordinate>()
            if (routeLegs != null) {
                for (leg in routeLegs) {
                    if (leg.steps() != null) {
                        for (step in leg.steps()!!) {
                            if (step.intersections() != null) {
                                for (intersection in step.intersections()!!) {
                                    val currCoordinate = Coordinate(
                                        lat = intersection.location().latitude().toFloat(),
                                        lng = intersection.location().longitude().toFloat()
                                    )

                                    // Add to the list
                                    listOfCoordinates.add(currCoordinate)
                                }
                            }
                        }
                    }
                }

                // Add to the routesMap
                routesMap += "route $routeCount" to listOfCoordinates
            }
        }

        val routeCoordinates = RouteCoordinates(
            routeCoordinates = routesMap
        )

        var result: SafetyReturnData? = null
        lifecycleScope.launch {
            try {
                result = backendApiInterface.getRouteSafety(routeCoordinates)
                Log.i("SafetyCalculation", "Safety Score Returned: $result")
                safetyResults = result
                updateRouteButtons()
            } catch (e: Exception) {
                Log.i("SafetyCalculation", "Error Calculating Safety Score: ${e.message}")
            }
        }

        return result
    }*/

    // This Function updates the route selection button UI when the safety score is returned by
    // the ML model
    /*private fun updateRouteButtons() {
        val routeOneButton = findViewById<Button>(R.id.routeOneButton)
        val routeTwoButton = findViewById<Button>(R.id.routeTwoButton)
        val routeOneButton1 = findViewById<Button>(R.id.routeOneButton)
        val routeTwoButton1 = findViewById<Button>(R.id.routeTwoButton)

        var routeOneSafety: Double? = 0.0
        for (item in safetyResults?.routeSeverities?.get("route 1")!!) {
            routeOneSafety = routeOneSafety!! + item.severity
        }

        routeOneSafety = routeOneSafety!! / safetyResults?.routeSeverities?.get("route 1")?.size!!

        var routeTwoSafety: Double? = 0.0
        if (navRoutes.size > 1) {
            for (item in safetyResults?.routeSeverities?.get("route 2")!!) {
                routeTwoSafety = routeTwoSafety!! + item.severity
            }

            routeTwoSafety = routeTwoSafety!! / safetyResults?.routeSeverities?.get("route 2")?.size!!
        }

        // Update UI
        routeOneButton.text = String.format("%.2f", routeOneSafety)
        routeTwoButton.text = String.format("%.2f", routeTwoSafety)
        routeOneButton1.text = String.format("%.2f", routeOneSafety)
        routeTwoButton1.text = String.format("%.2f", routeTwoSafety)

        // Calculate The Color Based on the Score
        // For now default to green
        routeOneButton.setBackgroundColor(Color.parseColor("#00AA00"))
        routeTwoButton.setBackgroundColor(Color.parseColor("#00AA00"))
        routeOneButton1.setBackgroundColor(Color.parseColor("#00AA00"))
        routeTwoButton1.setBackgroundColor(Color.parseColor("#00AA00"))
    }*/
}