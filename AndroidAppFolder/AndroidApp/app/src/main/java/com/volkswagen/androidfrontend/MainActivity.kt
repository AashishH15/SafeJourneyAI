/*
* Most of this code (The code that follows a predetermined route and then simulates it)
* comes from this page in the Mapbox Documentation and Examples:
* https://docs.mapbox.com/android/navigation/guides/install/
*
* TODO:
*  Find a way to pass coordinates as opposed to predetermined ones
*  Find a way to pass and access user location
*
*
*
* */

package com.volkswagen.androidfrontend


// Fetching and Drawing a Single Route Imports


import CrimeAlertPrompt

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.location.Geocoder
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.text.format.DateFormat
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.view.View.GONE
import android.view.View.INVISIBLE
import android.view.View.VISIBLE
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.widget.Toast.LENGTH_LONG
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.cardview.widget.CardView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Snowflake
import com.google.android.gms.location.LocationServices
import com.google.firebase.Timestamp
import com.google.gson.JsonElement
import com.google.gson.JsonPrimitive
import com.mapbox.api.directions.v5.DirectionsCriteria
import com.mapbox.api.directions.v5.models.Exclude
import com.mapbox.api.directions.v5.models.RouteOptions
import com.mapbox.common.location.Location
import com.mapbox.geojson.LineString
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.EdgeInsets
import com.mapbox.maps.MapView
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
import com.mapbox.navigation.core.replay.route.ReplayProgressObserver
import com.mapbox.navigation.core.replay.route.ReplayRouteMapper
import com.mapbox.navigation.core.trip.session.LocationMatcherResult
import com.mapbox.navigation.core.trip.session.LocationObserver
import com.mapbox.navigation.core.trip.session.RouteProgressObserver
import com.mapbox.navigation.tripdata.maneuver.api.MapboxManeuverApi
import com.mapbox.navigation.tripdata.progress.api.MapboxTripProgressApi
import com.mapbox.navigation.tripdata.progress.model.DistanceRemainingFormatter
import com.mapbox.navigation.tripdata.progress.model.TimeRemainingFormatter
import com.mapbox.navigation.tripdata.progress.model.TripProgressUpdateFormatter
import com.mapbox.navigation.tripdata.shield.model.RouteShieldCallback
import com.mapbox.navigation.ui.components.maneuver.view.MapboxManeuverView
import com.mapbox.navigation.ui.components.tripprogress.view.MapboxTripProgressView
import com.mapbox.navigation.ui.maps.camera.NavigationCamera
import com.mapbox.navigation.ui.maps.camera.data.MapboxNavigationViewportDataSource
import com.mapbox.navigation.ui.maps.location.NavigationLocationProvider
import com.mapbox.navigation.ui.maps.route.arrow.api.MapboxRouteArrowApi
import com.mapbox.navigation.ui.maps.route.arrow.api.MapboxRouteArrowView
import com.mapbox.navigation.ui.maps.route.arrow.model.RouteArrowOptions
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
import com.volkswagen.androidfrontend.database.FirebaseListener
import com.volkswagen.androidfrontend.utils.BackendApiUtil
import com.volkswagen.androidfrontend.utils.CompactDrivabilityRating
import com.volkswagen.androidfrontend.utils.Coordinate
import com.volkswagen.androidfrontend.utils.DrivabilityRatingCard
import com.volkswagen.androidfrontend.utils.Event
import com.volkswagen.androidfrontend.utils.RouteCoordinates
import com.volkswagen.androidfrontend.utils.RouteSafetyResponse
import com.volkswagen.androidfrontend.utils.RouteUtils
import com.volkswagen.androidfrontend.utils.SafetyReturnData
import com.volkswagen.androidfrontend.utils.WeatherWarningUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Calendar
import java.util.Locale
import android.graphics.Color as AndroidColor
import android.location.Location as AndroidLocation
import android.view.inputmethod.InputMethodManager

// importing the volkswagen font into MainActivity
val vwFontFamily = FontFamily(
    Font(R.font.vwtext_regular, FontWeight.Normal),
    Font(R.font.vwtext_bold, FontWeight.SemiBold),
    Font(R.font.vwhead_regular, FontWeight.Medium),
    Font(R.font.vwhead_bold, FontWeight.Bold),
)

// Volkswagen font themes for composable functions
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

// color codes
val Orange = Color(0xFFFF9800)
val Purple = Color(0xFF673AB7)
val SectionBackgroundLight = Color(0xFFF8F9FA)
val HeaderBackground = Color(0xFF1F2F57)
val TemperatureBackground = Color(0xFFE1F5FE)
val DetailsBackground = Color(0xFFF5F5F5)
val AqiSectionBackground = Color(0xFFF5F5F5)
val ImperialActiveColor = Color(0xFFE1F5FE)
val MetricActiveColor = Color(0xFFE1F5FE)

// the backendApiInterface utility connection
private val backendApiInterface = BackendApiUtil()

// the route utility connection
private val routeUtils = RouteUtils()
// checking if the route has started
private val _isInroute = mutableStateOf<Boolean>(false)
private val isInRoute: State<Boolean> = _isInroute

// visibility state of weather icon
private val _weatherVisbility = mutableStateOf<Boolean>(true)

// visibility state of the city shown in the weather icon
private val _showCityName = mutableStateOf<Boolean>(true)

// visibility state of the settings icon on the main screen
private val _settingsVisibility = mutableStateOf<Boolean>(true)

// this function toggles whether the route has started or been paused from start and end route buttons
fun toggleIsInRoute () {
    _isInroute.value = !_isInroute.value
}

// sets the state of the visibility for the weather
fun setWeatherDataVisibilityForSettings(visibility : Boolean) {
    _weatherVisbility.value = visibility
}

// sets the state for the visibility of the settings button on the main page
fun toggleSettingsButtonVisibility(visibility : Boolean)
{
    _settingsVisibility.value = visibility
}

// our mainactivity where all the functionality and UI is displayed for the mobile application
public class MainActivity : ComponentActivity(), TripProgressListener, EmergencyContactListener {

    // setting the unit system for the user
    private enum class UnitSystem {
        IMPERIAL, METRIC
    }

    // variable for the destination the user has selected
    private lateinit var destResultsView: SearchResultsView

    // variable for auto complete when the user looks up a destination
    private lateinit var destPlaceAutocompleteUiAdapter: PlaceAutocompleteUiAdapter

    // variable to edit the destination selected
    private lateinit var destEditText: EditText

    // variable for viewing the origin location
    private lateinit var originResultsView: SearchResultsView

    // variable to handle the autocomplete for the origin
    private lateinit var originPlaceAutocompleteUiAdapter: PlaceAutocompleteUiAdapter

    // variable to edit the origin selected
    private lateinit var originEditText: EditText

    // variable to ignore updating the search field once a destination has been set
    private var ignoreNextQueryUpdate = false

    // variable to handle the map view
    private lateinit var mapView: MapView
    // variable to discover locations based on a query
    private lateinit var discover: Discover
    // variable for avoidance waypoint circle display
    private lateinit var circleAnnotationManager: CircleAnnotationManager

    // variable for crime avoidance waypoint circle display
    private lateinit var crimeCircleAnnotationManager: CircleAnnotationManager

    // variable for user reported hazard waypoint circle display
    private lateinit var userReportedHazardAnnotationManager: CircleAnnotationManager

    // variable for backend firebase listener
    lateinit var dataLister:FirebaseListener

    // variable for view of route
    private lateinit var viewportDataSource: MapboxNavigationViewportDataSource

    // variable to set the navigation camera to overview or following
    private lateinit var navigationCamera: NavigationCamera

    // variable to connect the route line to the MapboxRouteLineAPI
    private lateinit var routeLineApi: MapboxRouteLineApi

    // variblae to display the route line view
    private lateinit var routeLineView: MapboxRouteLineView

    // variable to connect the route arrow to the MapboxRouteArrowAPI
    private lateinit var routeArrowApi: MapboxRouteArrowApi

    // variable to display the route arrow view
    private lateinit var routeArrowView: MapboxRouteArrowView

    // variable to hold the updated states as the user goes along a route
    private lateinit var replayProgressObserver: ReplayProgressObserver

    // variable to hold the maneuver view display
    private var maneuverView: MapboxManeuverView? = null

    // variable that keeps track of the trip progress
    private var tripProgressView: MapboxTripProgressView? = null

    // variable that keeps track of the location of the user
    private var navigationLocationProvider = NavigationLocationProvider()

    // variable that keeps track of the route mapper
    private val replayRouteMapper = ReplayRouteMapper()

    // SAFE WALK: val that adds time for the user if they choose the add time
    val addTimeModel: AddTimeTimer by viewModels()

    // This variable is used to store the user's route selection
    // Defaults at 0 (The first route returned)
    private var selectedRoute: Int = 0

    // the route timer for safe walk timing from start of walking journey
    private val routeTimer = RouteTimer()

    // the state the driver is in during the route
    private val routeState = RouteState()

    // code for requesting call permissions
    private val ALERT_CONTACT_PERMISSION_REQUEST = 123

    // This variable is used so we can store the info about the route the user chose
    private lateinit var replayData: List<ReplayEventBase>
    // settings for contact info screen
    private var isSettingsVisible = mutableStateOf(true)
    // Safe walk UI and Progress Updates
    private var isSafeWalkEnabled = mutableStateOf(false)
    // variable to keep track of the trip progress for a user in walking mode
    private lateinit var safeWalkTripProgress: SafeWalkTripProgress
    // variable to remember if the yellow warning screen is displaying or not
    var showSafeWalkYellowState = mutableStateOf(false)
    // variable to remember if the red warning screen is displaying or not
    private var showSafeWalkRedState = mutableStateOf(false)

    // Emergency Contact Handling
    private lateinit var emergencyContactHandler: EmergencyContactHandler

    // This variable holds the routes returned so that we can manage what route the user has selected
    private lateinit var navRoutes: List<NavigationRoute>

    // Variable used to Hold the safety scores for each route
    private var safetyResults: SafetyReturnData? = null
    // variblae used to hold the current route safety score
    private var safteyScore: RouteSafetyResponse? = null

    // The conversion of Meters to Miles
    private val METERSTOMILES = 0.000621371

    // variable to hold the distance remaining in the route
    private val _distanceRemaining = mutableStateOf("")
    private val distanceRemaining: State<String> = _distanceRemaining
    // variable to hold the time remaining in the route
    private val _timeRemaining = mutableStateOf("")
    private val timeRemaining: State<String> = _timeRemaining
    // variable to hold the eta for the route
    private val _eta = mutableStateOf("")
    private val eta: State<String> = _eta


    // variable to hold the text display for the specific crime occuring on the route
    private val _crimeWindowText = mutableStateOf<String?>(null)
    private val crimeWindowText: State<String?> = _crimeWindowText

    // variables to hold the location of the crime occurring on the route
    private val _crimeWindowPoint = mutableStateOf<Point?>(null)
    private val crimeWindowPoint: State<Point?> = _crimeWindowPoint

    // function that sets the location of the crime to a lat long
    private fun setCrimeWindowPoint (point: Point?) {
        _crimeWindowPoint.value = point
    }

    // variables set to be excluded for avoidance waypoints
    private val _pointsToExclude = mutableStateOf<List<Point>>(emptyList())
    private val pointsToExclude: State<List<Point>> = _pointsToExclude

    // function that adds an avoidance waypoint to the route
    private fun addPointToExclude(point: Point?) {
        if (point != null) {
            _pointsToExclude.value += point
        }
    }

    // point variable for the destination lat, long
    private var goingTo: Point? = null
    // variable to hold the origin point
    private var origin: Point? = null
    // variable to hold the name of the destination
    private var destName: String? = null
    // variable to hold the name of the origin
    private var originName: String? = null
    // variable to rememeber if the state of the nearby gas stations are showing or not
    private var showingGas: Boolean = false
    // variable to remember if the state of the nearby ev stations are showing or not
    private var showingEv: Boolean = false
    // variable to remember if the state of the nearby parking lots are showing or not
    private var showingParking: Boolean = false

    lateinit var parkingMarkersManager: MapMarkersManager
    lateinit var gasMarkersManager: MapMarkersManager
    lateinit var evMarkersManager: MapMarkersManager
    // vals to remember the state of if the crime popup is being displayed or not
    private val _isCrimeWindowVisible = mutableStateOf(false)
    private val isCrimeWindowVisible: State<Boolean> = _isCrimeWindowVisible

    // function to toggle if the crime popup is visible or not
    private fun toggleCrimeVisible () {
        _isCrimeWindowVisible.value = !_isCrimeWindowVisible.value
    }

    // function to set the proper crime event occuring in the text
    private fun setCrimeWindowText (newText: String?){
        _crimeWindowText.value = newText
    }

    // value to format the distance
    private val formatterOptions: DistanceFormatterOptions by lazy {
        DistanceFormatterOptions.Builder(applicationContext).build()
    }

    // value to set up the maneuver view api
    private val maneuverApi: MapboxManeuverApi by lazy {
        MapboxManeuverApi(MapboxDistanceFormatter(formatterOptions))
    }

    // value to setup the routeShieldCallback display for maneuver view
    private val roadShieldCallback = RouteShieldCallback { shields ->
        maneuverView?.renderManeuverWith(shields)
    }

    // value that holds the stops added in the middle of the route
    private val intermediateStops = mutableListOf<Point>()

    // value to hold autocomplete for a location
    private lateinit var placeAutocomplete: PlaceAutocomplete


    // Activity result launcher for location permissions
    private val locationPermissionRequest =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
                permissions ->
            when {
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true -> {
                    initializeMapComponents()
                }
                else -> {
                    Toast.makeText(this, "Location permissions denied. Please enable permissions in settings.", LENGTH_LONG).show()
                }
            }
        }

    // gets the current location of the user
    @SuppressLint("MissingPermission")
    public fun getCurrentLocation(onLocationReceived: (AndroidLocation) -> Unit) {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        // using the last location of the user as the current location when the user is en route
        fusedLocationClient.lastLocation.addOnSuccessListener { location: AndroidLocation? ->
            location?.let {
                onLocationReceived(it)
            }
        }
    }

    // Define formatter options
    private val tripProgressFormatter: TripProgressUpdateFormatter by lazy {
        val distanceFormatterOptions =
            DistanceFormatterOptions.Builder(this).build()
        TripProgressUpdateFormatter.Builder(this)
            .distanceRemainingFormatter(DistanceRemainingFormatter(distanceFormatterOptions))
            .timeRemainingFormatter(TimeRemainingFormatter(this))
            .build()
    }


    // Create an instance of the trip progress API
    private val tripProgressApi: MapboxTripProgressApi by lazy {
        MapboxTripProgressApi(tripProgressFormatter)
    }

    // creating components and view for the application
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    @OptIn(ExperimentalPreviewMapboxNavigationAPI::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // assigning the emergency contact
        emergencyContactHandler = EmergencyContactHandler(this)
        emergencyContactHandler.setEmergencyContactListener(this)

        placeAutocomplete = PlaceAutocomplete.create()
        discover = Discover.create()
        // Destination from search activity
        goingTo = Point.fromLngLat(intent.getDoubleExtra("GOING_TO_LON", 0.0), intent.getDoubleExtra("GOING_TO_LAT", 0.0))
        origin = Point.fromLngLat(intent.getDoubleExtra("ORIGIN_LON", 0.0), intent.getDoubleExtra("ORIGIN_LAT", 0.0))
        destName = intent.getStringExtra("PLACE_NAME")
        originName = intent.getStringExtra("ORIGIN_NAME")

        // setting permissions for fine (exact) and coarse (estimated) location of the user
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 1)
        }


        dataLister = FirebaseListener()

        // collecting the location of the crime event, the severity, and the crime type
        dataLister.listenToCollection("crime-event"){ data ->
            val lat = data["latitude"].toString().toDouble()
            val lon = data["longitude"].toString().toDouble()
            val severity = data["severity"]
            val crime = data["type"]
            val crimePoint = Point.fromLngLat(lon, lat)
            val currentRoutes = mapboxNavigation.getNavigationRoutes()


            // Check if there are any active routes
            if (currentRoutes.isNotEmpty() && selectedRoute < currentRoutes.size) {

                //val route = currentRoutes[selectedRoute]
                val route = currentRoutes.first()
                val routeGeometry = route.directionsRoute.geometry()
                val routeCoordinates = if (routeGeometry != null) {
                    LineString.fromPolyline(routeGeometry, 6).coordinates()
                } else {
                    emptyList()
                }

                // if it is a valid location, display the crime popup with the event
                if (routeCoordinates.isNotEmpty() && routeUtils.isPointOnRoute(routeCoordinates, crimePoint)) {
                    toggleCrimeVisible()
                    val crimeText = "An Ongoing $crime has been detected on your route with severity: $severity"
                    setCrimeWindowText(crimeText.uppercase())
                    createCrimeWaypoint(lat, lon)
                    setCrimeWindowPoint(crimePoint)
                }
            }
        }

        // user reported location checker
        dataLister.listenToCollection("events"){ data ->
            val lat = data["latitude"]
            val lon = data["longitude"]
            val eventType = data["type"]

            val eventText = "$eventType detected ahead at lat: $lat lon: $lon"

            Toast.makeText(this, eventText, LENGTH_LONG).show()

            // Create the on-screen annotation
            val passLat = lat.toString().toDouble()
            val passLon = lon.toString().toDouble()
            val eventString = eventType.toString()
            val passEvent: JsonElement = JsonPrimitive(eventString)

            createUserReportedHazardAnnotation(passLon, passLat, passEvent)
        }


        // check/request location permissions
        if (
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            // Permissions are already granted
            // Grab User Location
            // Grab Destination Location
            initializeMapComponents()

        } else {
            // Request location permissions
            locationPermissionRequest.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION))
        }

        findViewById<ImageButton>(R.id.settingsImageButton).setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }

        findViewById<ImageButton>(R.id.helpImageButton).setOnClickListener {
            val intent = Intent(this, InfoActivity::class.java)
            startActivity(intent)
        }

        findViewById<Button>(R.id.welcomeButton).setOnClickListener {
            val intent = Intent(this, WelcomeScreenActivity::class.java)
            startActivity(intent)
        }

        val composeOverlay = findViewById<ComposeView>(R.id.compose_overlay)
        composeOverlay.setContent {
            var showWeatherAlert by remember { mutableStateOf(false)}
            var showCrimeAlert by remember {mutableStateOf(false)}
            var routeId by remember { mutableStateOf<String?>(null) }
            val navController = rememberNavController()

            var weatherData by remember { mutableStateOf<Map<String, Any>?>(null) }
            var weatherWarningTitle by remember { mutableStateOf("Weather Alert") }
            var weatherWarningMessage by remember { mutableStateOf("") }
            var weatherWarningIcon by remember { mutableStateOf(Lucide.Snowflake) }
            var compactView by remember { mutableStateOf(true) }
            var unitSystem by remember { mutableStateOf(UnitSystem.IMPERIAL) }
            var locationName by remember { mutableStateOf("") }
            val interactionSource = remember { MutableInteractionSource() }
//            var weatherDataVisibility by remember {mutableStateOf(true)}
            var isSafeWalkEnabledState by isSafeWalkEnabled
            var isSettingsVisibleState by isSettingsVisible

            val context = LocalContext.current

            // Add after existing button setup in onCreate
            val startNavButton = findViewById<Button>(R.id.startNav)
            val endRouteButton = findViewById<Button>(R.id.endRouteButton)

            val arrivalTimeView = findViewById<TextView>(R.id.tv_arrival)
            val distanceRemainingView = findViewById<TextView>(R.id.tv_distance)
            val timeRemainingView = findViewById<TextView>(R.id.tv_duration)

            arrivalTimeView.text = eta.value
            distanceRemainingView.text = distanceRemaining.value
            timeRemainingView.text = timeRemaining.value

            // normal driving progress bar at bottom is not visible when safewalk is enabled
            if (isSafeWalkEnabledState){
                arrivalTimeView.visibility = INVISIBLE
                distanceRemainingView.visibility = INVISIBLE
                timeRemainingView.visibility = INVISIBLE
                val bottomBar = findViewById<View>(R.id.bottom_bar)
                val color = AndroidColor.parseColor("#539B50")
                val alpha = 0
                val colorWithAlpha = AndroidColor.argb(alpha, AndroidColor.red(color), AndroidColor.green(color), AndroidColor.blue(color))
                bottomBar.setBackgroundColor(colorWithAlpha)
                findViewById<TextView>(R.id.tv_arrival_label).visibility = INVISIBLE
                findViewById<TextView>(R.id.tv_distance_label).visibility = INVISIBLE
                findViewById<TextView>(R.id.tv_duration_label).visibility = INVISIBLE
            }


            //destEditText.setText(destName)
            destEditText.hint = destName

            //originEditText.setText(originName)
            originEditText.hint = originName

            val avoidMenu = findViewById<LinearLayout>(R.id.waypointMenuContainer)
            val avoidMenuButton = findViewById<ImageButton>(R.id.waypointMenuButton)
            val avoidMenuBackButton = findViewById<ImageButton>(R.id.backWaypointButton)
            val waypointButton = findViewById<Button>(R.id.avoidWaypointButton)
            val deleteWaypointButton = findViewById<Button>(R.id.deleteWaypointButton)

            val safeButton = findViewById<Button>(R.id.safeButton)
            val dangerButton = findViewById<Button>(R.id.dangerButton)
            val backButton = findViewById<Button>(R.id.backButton)
            val gasButton = findViewById<ImageButton>(R.id.gasButton)
            val evButton = findViewById<ImageButton>(R.id.evButton)
            val parkingButton = findViewById<ImageButton>(R.id.parkingButton)
            val rerouteButton = findViewById<Button>(R.id.rerouteButton)
            val stepsButton = findViewById<Button>(R.id.stepsButton)
            val stepsBackButton = findViewById<Button>(R.id.stepsBackButton)

            val stepsView = findViewById<ScrollView>(R.id.stepsScrollView)
            val stepsLinearLayout = findViewById<LinearLayout>(R.id.stepsLinearLayout)

            val originBar = findViewById<CardView>(R.id.originBar)
            val destinationBar = findViewById<CardView>(R.id.destinationBar)

            // function to toggle visibility of buttons and icons based on the screen and what is clicked
            fun toggleUIButtonsVisibility(visible: Boolean) {
                val visibility = if (visible) VISIBLE else INVISIBLE
                // toggle visibility if route hasn't started
                if(!isInRoute.value || !_weatherVisbility.value){
                    safeButton?.visibility = visibility
                    dangerButton?.visibility = visibility
                    rerouteButton?.visibility = visibility
                    waypointButton?.visibility = visibility
                    deleteWaypointButton?.visibility = visibility
                    startNavButton?.visibility = visibility
                    stepsButton?.visibility = visibility
                    backButton?.visibility = visibility
                    originBar?.visibility = visibility
                    destinationBar?.visibility = visibility
                    avoidMenuButton?.visibility = visibility
                }

                gasButton?.visibility = visibility
                evButton?.visibility = visibility
                parkingButton?.visibility = visibility

                if (isInRoute.value) {
                    endRouteButton?.visibility = visibility
                }
            }

            val routeOneSelection = findViewById<View>(R.id.routeOneSelection)
            val routeTwoSelection = findViewById<View>(R.id.routeTwoSelection)

            // controlling if the main screen or settings screen is shown
            NavHost(
                navController = navController,
                startDestination = "MainScreen",
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None },
                popEnterTransition = { EnterTransition.None },
                popExitTransition = { ExitTransition.None },
                        builder={
                    composable("MainScreen") {
                        MainScreen(
                            navController = navController,
                            locationProvider = navigationLocationProvider,
                            emergencyContactHandler = emergencyContactHandler,
                            toggleUIButtonsVisibility = ::toggleUIButtonsVisibility
                        )
                    }
                    composable("SettingsScreen") {
                        SettingsScreen(
                            onNavigateBack = { navController.popBackStack() },
                            emergencyContactHandler = emergencyContactHandler,
                            toggleUIButtonsVisibility = ::toggleUIButtonsVisibility
                        )
                    }
                }
            )
            Column(modifier = Modifier.fillMaxSize()){
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Show Crime Alert",
                    modifier = Modifier
                        .size(0.dp) // THIS IS CHANGED
                        .clickable {
                            showCrimeAlert = true
                        },
                    tint = Color.Red
                )
                Icon(
                    imageVector = Lucide.Snowflake,
                    contentDescription = "Snow Alert",
                    modifier = Modifier
                        .size(0.dp) // THIS IS CHANGED
                        .clickable {
                            showWeatherAlert = true
                        },
                    tint = Color.Blue
                )
            }
            // weather alert message prompts
            if (showWeatherAlert) {
                WeatherAlertPrompt(
                    title = "Weather Alert",
                    message = "Snow is detected on your path. Would you like to be rerouted?",
                    onConfirm = {
                        showWeatherAlert = false
                    },
                    onCancel = {
                        showWeatherAlert = false
                    } // hiding popup for now
                )
            }

            // crime alert message prompts
            else if (showCrimeAlert or isCrimeWindowVisible.value) {
                val defaultTitle = "AN ONGOING CRIME SCENE HAS BEEN DETECTED NEAR/ON YOUR PATH."

                CrimeAlertPrompt(
                    title = crimeWindowText.value?: defaultTitle,
                    message = "Please proceed with caution.",
                    onConfirm = {
                        //routeUser(pointToExclude = crimeWindowPoint.value, includeAlternativeRoutes = true)
                        initNavigation()
                        Log.i("routeUser", "Crime window point: ${crimeWindowPoint.value}")

                        //This is clearing all data on the crime
                        showCrimeAlert = false
                        setCrimeWindowText(null)
                        setCrimeWindowPoint(null)
                        toggleCrimeVisible()
                    },
                    onCancel = {
                        showCrimeAlert = false
                        toggleCrimeVisible()
                        setCrimeWindowText(null)
                    } // hiding popup for now
                )
            }
            // weather data compose UI
            Box(modifier = Modifier.fillMaxSize()) {
                LaunchedEffect(Unit) {
                    getCurrentLocation { location ->
                        lifecycleScope.launch {
                            weatherData = fetchWeatherData(location.latitude, location.longitude)

                            getAddressFromLocation(
                                context,
                                location.latitude,
                                location.longitude
                            ) { address ->
                                locationName = address
                            }
                        }
                    }
                }
                if (_weatherVisbility.value) {
                    weatherData?.let { data ->
                        val temperature = data["temperature"] as Double
                        val aqi = data["air_quality_index"] as Int
                        val aqiColor = getAqiColor(aqi)
                        val drivabilityRating = data["drivability_rating"] as String

                        if (compactView) {
                            var isPressed by remember { mutableStateOf(false) }
                            val scale by animateFloatAsState(
                                targetValue = if (isPressed) 1.15f else 1f,
                            )

                            Card(
                                modifier = Modifier
                                    .align(Alignment.BottomStart) 
                                    .padding(start = 16.dp, bottom = 265.dp) 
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
                                                    toggleUIButtonsVisibility(false)
                                                }
                                                isPressed = false
                                            },
                                        )
                                    },
                                shape = RoundedCornerShape(10.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White.copy(
                                        alpha = 0.9f
                                    )
                                )
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    // Only show the location name when true
                                    if (_showCityName.value) {
                                        Text(
                                            text = locationName.split(",")[0],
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
                                    }

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(start = 8.dp)
                                    ) {
                                        Text(
                                            text = formatTemperature(temperature, unitSystem),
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

                                        // This is the UI thing for the drivability rating
                                        CompactDrivabilityRating(
                                            rating = drivabilityRating,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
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
                                        // Show UI buttons again when hiding weather details
                                        toggleUIButtonsVisibility(true)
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
                                                    modifier = Modifier.padding(
                                                        horizontal = 12.dp,
                                                        vertical = 8.dp
                                                    )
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
                                                                ImperialActiveColor else Color(
                                                                0xFFF5F5F5
                                                            ),
                                                            shadowElevation = if (unitSystem == UnitSystem.IMPERIAL) 4.dp else 0.dp,
                                                            border = BorderStroke(
                                                                1.dp,
                                                                Color.Black.copy(alpha = 0.1f)
                                                            )
                                                        ) {
                                                            Box(
                                                                modifier = Modifier.padding(
                                                                    vertical = 6.dp,
                                                                    horizontal = 8.dp
                                                                ),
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
                                                            // The params are in the Switch.kt if you wanna modify this
                                                            checked = unitSystem == UnitSystem.METRIC,
                                                            onCheckedChange = {
                                                                unitSystem =
                                                                    if (it) UnitSystem.METRIC else UnitSystem.IMPERIAL
                                                            },
                                                            colors = SwitchDefaults.colors(
                                                                checkedThumbColor = Color(0xFF4FC3F7),
                                                                checkedTrackColor = Color(0xFF81D4FA),
                                                                uncheckedThumbColor = Color(
                                                                    0xFFE0E0E0
                                                                ),
                                                                uncheckedTrackColor = Color(
                                                                    0xFFC2C2C2
                                                                )
                                                            ),
                                                            modifier = Modifier.scale(0.8f)
                                                        )

                                                        Surface(
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .padding(start = 8.dp),
                                                            shape = RoundedCornerShape(8.dp),
                                                            color = if (unitSystem == UnitSystem.METRIC)
                                                                MetricActiveColor else Color(
                                                                0xFFF5F5F5
                                                            ),
                                                            shadowElevation = if (unitSystem == UnitSystem.METRIC) 4.dp else 0.dp,
                                                            border = BorderStroke(
                                                                1.dp,
                                                                Color.Black.copy(alpha = 0.1f)
                                                            )
                                                        ) {
                                                            Box(
                                                                modifier = Modifier.padding(
                                                                    vertical = 6.dp,
                                                                    horizontal = 8.dp
                                                                ),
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
                                                        text = formatTemperature(
                                                            temperature,
                                                            unitSystem
                                                        ),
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
                                                    modifier = Modifier.padding(
                                                        horizontal = 16.dp,
                                                        vertical = 12.dp
                                                    )
                                                ) {
                                                    WeatherDetailRow(
                                                        label = "Humidity",
                                                        value = "${data["humidity"]}%"
                                                    )

                                                    // Divider.kt line 48
                                                    HorizontalDivider(
                                                        modifier = Modifier.padding(
                                                            vertical = 4.dp
                                                        )
                                                    )

                                                    WeatherDetailRow(
                                                        label = "Cloud Coverage",
                                                        value = "${data["clouds"]}%"
                                                    )

                                                    HorizontalDivider(
                                                        modifier = Modifier.padding(
                                                            vertical = 4.dp
                                                        )
                                                    )

                                                    WeatherDetailRow(
                                                        label = "Visibility",
                                                        value = formatVisibility(
                                                            data["visibility"] as Int,
                                                            unitSystem
                                                        )
                                                    )

                                                    HorizontalDivider(
                                                        modifier = Modifier.padding(
                                                            vertical = 4.dp
                                                        )
                                                    )

                                                    WeatherDetailRow(
                                                        label = "Wind Speed",
                                                        value = formatWindSpeed(
                                                            data["wind_speed"] as Double,
                                                            unitSystem
                                                        )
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
                                                            .padding(
                                                                horizontal = 16.dp,
                                                                vertical = 8.dp
                                                            )
                                                            .fillMaxWidth(),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = getAqiText(aqi),
                                                            color = Color(0xFF212121),
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 16.sp
                                                        )
                                                    }
                                                }
                                            }

                                            // UI for the expanded view
                                            DrivabilityRatingCard(
                                                rating = drivabilityRating,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

            }
            // safe walk button XML
            val safeWalkButton = findViewById<Button>(R.id.safewalk_button)
            val drawable: Drawable? = ContextCompat.getDrawable(this, R.drawable.circle_background)

            if (drawable != null) {
                drawable.alpha = (255 * 0.3).toInt()
                safeWalkButton.background = drawable
            }

            // fixing opacity of buttons
            val backDrawable: Drawable? = ContextCompat.getDrawable(this, R.drawable.rounded_corners)

            if (backDrawable != null) {
                backDrawable.alpha = (255 * 0.3).toInt()
                backButton.background = null // Set to null instead of backDrawable to make it transparent
            }

            // safe walk button functionality
            safeWalkButton?.setOnClickListener()
            {
                // when turning off safe walk
                if (isSafeWalkEnabled.value == true)
                {
                    isSafeWalkEnabled.value = false
                    routeTimer.resetTimer()
                    routeTimer.stopTimer()
                    // Get the new drawable
                    val newDrawable = ContextCompat.getDrawable(this, R.drawable.person_walking)
                    newDrawable?.setBounds(newDrawable.bounds.left, newDrawable.bounds.top + 10, newDrawable.bounds.right, newDrawable.bounds.bottom)
                    val walkingButton = findViewById<Button>(R.id.safewalk_button)
                    // Set the new drawable at the top of the button
                    walkingButton.setCompoundDrawablesWithIntrinsicBounds(null, newDrawable, null, null)
                    enableDrivingUI()
                }
                // when turning on safe walk
                else
                {
                    isSafeWalkEnabled.value = true
                    routeTimer.resetTimer()
                    routeTimer.startTimer()
                    val carButton = findViewById<Button>(R.id.safewalk_button)

                    // Get the new drawable
                    val newDrawable = ContextCompat.getDrawable(this, R.drawable.car_icon)
                    newDrawable?.setBounds(newDrawable.bounds.left, newDrawable.bounds.top + 10, newDrawable.bounds.right, newDrawable.bounds.bottom)


                    // Set the new drawable at the top of the button
                    carButton.setCompoundDrawablesWithIntrinsicBounds(null, newDrawable, null, null)
                    enableSafeWalkUI()
                }

                // lat,longs of origin and destination locations
                val originLat: Double = navigationLocationProvider.lastLocation?.latitude ?: 0.0
                val originLong: Double = navigationLocationProvider.lastLocation?.longitude ?: 0.0
                val safeWalkOrigin = Point.fromLngLat(originLong,originLat)
                val safeWalkDestination = goingTo ?: Point.fromLngLat(0.0,0.0)
                Log.d("SafeWalkOrigin", safeWalkOrigin.toString())
                switchToWalkingMode(safeWalkOrigin, safeWalkDestination)

            }
            // SAFE WALK: Handling dialog alerts for when user doesn't respond
            if (isSafeWalkEnabledState) {
                var showSafeWalkRed by showSafeWalkRedState
                var showSafeWalkYellow by showSafeWalkYellowState
                SafeWalkScreenLayout(
                    content = {
                            Box(modifier = Modifier.fillMaxSize()) {
                                Column {
                                    Spacer(modifier = Modifier.height(870.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.volkswagen_logo),
                                            contentDescription = "Volkswagen logo",
                                            modifier = Modifier.size(48.dp).padding(8.dp)
                                        )
                                        Text(
                                            text = "Safe Walk",
                                            modifier = Modifier.align(Alignment.CenterVertically),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 24.sp,
                                            color = Color(0xFF001E50)
                                        )
                                    }
                                }
                            }
                    },
                    showDialogRed = showSafeWalkRed,
                    showDialogYellow = showSafeWalkYellow,// Show dialog based on state
                    onDismissRequestRed = {
                        showSafeWalkRed = false
                    }, // Dismiss on outside click
                    onDismissRequestYellow = { showSafeWalkYellow = false },
                    dialogContentRed = { // Content of the dialog
                        SafeWalkPromptRed(
                            title = "Recent actions indicate you may be in danger.",
                            message = "Contacting emergency contact in",
                            timeoutSeconds = 5,
                            onEndRoute = { showSafeWalkRed = false }, // Close dialog
                            onCancelCall = { showSafeWalkRed = false }, // Close dialog
                            onTimeout = {
                                println("Timeout, calling emergency contact")
                                emergencyContactHandler.grantContactPermissions()
                            }
                        )
                    },
                    dialogContentYellow = {
                        SafeWalkPromptYellow(
                            title = "Need more time?",
                            message = "You should have arrived by now.",
                            timeoutSeconds = 10,
                            onEndRoute = { showSafeWalkYellow = false }, // Close dialog
                            onContactEmergency = {
                                showSafeWalkYellow = false
                                emergencyContactHandler.grantContactPermissions()
                            }, // Close dialog
                            onDismissRequest = { showSafeWalkYellow = false },
                            onTimeout = {
                                showSafeWalkYellow = false
                                showSafeWalkRed = true
                            },
                            onAddTime = { addedMinutes ->
                                grantMoreTime(addedMinutes)
                                showSafeWalkYellow = false
                            }

                        )
                    }
                )

                LaunchedEffect(showSafeWalkRed) {
                    if (showSafeWalkRed) {
                        triggerFinalWarning()
                    }
                }

                safeWalkTripProgress = SafeWalkTripProgress(this)
                safeWalkTripProgress.setTripProgressListener(this)

                observeTimerState()
            }

            // Route 1 Selection Button Functionality (old name Safe Button)
            // What the safeButton variable actually represents is the first route selection button
            // navRoutes, which is a list of the routes returned from the Mapbox Navigation API
            // is accessed to manipulate the current navigation routes by creating a new list and
            // setting the current Navigation routes to the newly created list
            safeButton?.setOnClickListener()
            {

                routeOneSelection.visibility = VISIBLE
                routeTwoSelection.visibility = INVISIBLE

                selectedRoute = 0

                val firstRoute = navRoutes[0]

                val newListOfRoutes = mutableListOf<NavigationRoute>(firstRoute)

                if (mapboxNavigation.getNavigationRoutes().size > 1)
                {
                    val secondRoute = navRoutes[1]

                    newListOfRoutes.add(secondRoute)
                }

                mapboxNavigation.setNavigationRoutes(newListOfRoutes)

            }

            // Route 2 Selection Button Functionality (old name Danger Button)
            // What the dangerButton variable actually represents is the second route selection button
            // navRoutes, which is a list of the routes returned from the Mapbox Navigation API
            // is accessed to manipulate the current navigation routes by creating a new list and
            // setting the current Navigation routes to the newly created list
            dangerButton?.setOnClickListener()
            {
                if (mapboxNavigation.getNavigationRoutes().size > 1)
                {
                    routeOneSelection.visibility = INVISIBLE
                    routeTwoSelection.visibility = VISIBLE

                    selectedRoute = 1

                    val firstRoute = navRoutes[0]
                    val secondRoute = navRoutes[1]

                    val newListOfRoutes = mutableListOf<NavigationRoute>(secondRoute, firstRoute)

                    mapboxNavigation.setNavigationRoutes(newListOfRoutes)
                }
            }

            // progress bottom bar UI
            val bottomBar = findViewById<View>(R.id.bottom_bar)

            // ending route button functionality & UI visibility reset
            endRouteButton?.setOnClickListener()
            {
                // when you click end route the city name will show up again
                _showCityName.value = true

                // stopping any timer set from safe walk
                routeTimer.resetTimer()
                routeTimer.stopTimer()
                addTimeModel.cancelTimer()

                // stopping route from moving
                mapboxNavigation.mapboxReplayer.stop()
                navigationCamera.requestNavigationCameraToOverview()
                findViewById<View>(R.id.view).visibility = VISIBLE

                if (avoidMenuButton.visibility != VISIBLE){
                    avoidMenuButton.visibility = VISIBLE
                }

                bottomBar.visibility = GONE
                safeWalkButton.visibility = INVISIBLE

                findViewById<View>(R.id.view2).visibility = VISIBLE
                findViewById<ImageView>(R.id.imageView).visibility = VISIBLE
                findViewById<EditText>(R.id.destinationQuery_text).visibility = VISIBLE
                findViewById<EditText>(R.id.originQuery_text).visibility = VISIBLE
                originBar.visibility = VISIBLE
                destinationBar.visibility = VISIBLE
                findViewById<ImageView>(R.id.imageView2).visibility = VISIBLE
                findViewById<ImageView>(R.id.imageView3).visibility = VISIBLE
                findViewById<ImageView>(R.id.imageView4).visibility = VISIBLE
                findViewById<TextView>(R.id.textView5).visibility = VISIBLE
                findViewById<TextView>(R.id.textView6).visibility = VISIBLE
                findViewById<MapboxManeuverView>(R.id.maneuverView).visibility = INVISIBLE
                findViewById<Button>(R.id.endRouteButton).visibility = INVISIBLE
                rerouteButton.visibility = VISIBLE
                backButton.visibility = VISIBLE
                safeButton.visibility = VISIBLE
                dangerButton.visibility = VISIBLE
                waypointButton.visibility = VISIBLE
                deleteWaypointButton.visibility = VISIBLE
                startNavButton.visibility = VISIBLE
                stepsButton.visibility = VISIBLE
                evButton.visibility = VISIBLE
                parkingButton.visibility = VISIBLE
                gasButton.visibility = VISIBLE
                backButton.visibility = VISIBLE
                findViewById<MapboxManeuverView>(R.id.maneuverView).visibility = INVISIBLE
                if (isSafeWalkEnabledState){
                    disableSafeWalkUI()
                }
                // toggle the route to turn off
                toggleIsInRoute()
            }
            // start nav button functionality & UI visibility
            startNavButton?.setOnClickListener()
            {
                // Hide city name in weather display when navigation starts
                _showCityName.value = false

                if(avoidMenu.visibility == VISIBLE){
                    avoidMenu.visibility = GONE
                    evButton.visibility = VISIBLE
                    parkingButton.visibility = VISIBLE
                    gasButton.visibility = VISIBLE
                }

                if (avoidMenuButton.visibility == VISIBLE){
                    avoidMenuButton.visibility = GONE
                    Log.i("Test","test")
                }

                bottomBar.visibility = VISIBLE
                safeWalkButton.visibility = VISIBLE

                findViewById<EditText>(R.id.originQuery_text).visibility = INVISIBLE
                // Set all on-screen elements to be invisible outside of the MapView
                // DO NOT REMOVE THIS AT ALL COSTS
                findViewById<View>(R.id.mapOverlayView).setBackgroundColor(AndroidColor.parseColor("#00000000"))
                findViewById<View>(R.id.view).visibility = INVISIBLE
                findViewById<View>(R.id.view2).visibility = INVISIBLE
                findViewById<View>(R.id.view10).visibility = INVISIBLE
                originBar.visibility = INVISIBLE
                destinationBar.visibility = INVISIBLE

                routeOneSelection.visibility = INVISIBLE
                routeTwoSelection.visibility = INVISIBLE
                findViewById<ImageView>(R.id.imageView).visibility = INVISIBLE
                findViewById<ImageView>(R.id.imageView2).visibility = INVISIBLE
                findViewById<ImageView>(R.id.imageView3).visibility = INVISIBLE
                findViewById<ImageView>(R.id.imageView4).visibility = INVISIBLE
                findViewById<TextView>(R.id.textView5).visibility = INVISIBLE
                findViewById<TextView>(R.id.textView6).visibility = INVISIBLE
                findViewById<MapboxManeuverView>(R.id.maneuverView).visibility = VISIBLE
                findViewById<Button>(R.id.endRouteButton).visibility = VISIBLE
                rerouteButton.visibility = INVISIBLE
                safeButton.visibility = INVISIBLE
                dangerButton.visibility = INVISIBLE
                waypointButton.visibility = INVISIBLE
                deleteWaypointButton.visibility = INVISIBLE
                stepsButton.visibility = INVISIBLE
                backButton.visibility = INVISIBLE

                startNavButton.visibility = INVISIBLE
                findViewById<MapboxManeuverView>(R.id.maneuverView).visibility = VISIBLE

                toggleIsInRoute()

                val route = mapboxNavigation.getNavigationRoutes().first().directionsRoute

                replayData = replayRouteMapper.mapDirectionsRouteGeometry(route)
                mapboxNavigation.mapboxReplayer.pushEvents(replayData)
                mapboxNavigation.mapboxReplayer.seekTo(replayData[0])
                mapboxNavigation.mapboxReplayer.playbackSpeed(1.0)
                mapboxNavigation.mapboxReplayer.play()
                navigationCamera.requestNavigationCameraToFollowing()
                routeTimer.resetTimer()
                if (isSafeWalkEnabledState){
                    enableSafeWalkUI()
                    routeTimer.startTimer()

                }
            }

            // hide the vw logo for normal modes
            findViewById<ImageView>(R.id.imageView4).visibility = INVISIBLE

            // Helper function: returns (minLat, minLon, maxLat, maxLon)
            fun createBoundingBoxForRoute(routeCoordinates: List<Point>): Pair<Pair<Double, Double>, Pair<Double, Double>> {
                var minLat = Double.MAX_VALUE
                var minLon = Double.MAX_VALUE
                var maxLat = -Double.MAX_VALUE
                var maxLon = -Double.MAX_VALUE

                for (point in routeCoordinates) {
                    val lat = point.latitude()
                    val lon = point.longitude()
                    if (lat < minLat) minLat = lat
                    if (lat > maxLat) maxLat = lat
                    if (lon < minLon) minLon = lon
                    if (lon > maxLon) maxLon = lon
                }
                return (minLat to minLon) to (maxLat to maxLon)
            }

            // checking if back button to default search screen has been clicked
            backButton?.setOnClickListener() {
                intent = Intent(this, SearchByText::class.java)
                startActivity(intent)
            }

            // adding/removing avoidance waypoint button menu screen
            avoidMenuButton?.setOnClickListener(){
                if(avoidMenu.visibility != VISIBLE){
                    avoidMenu.visibility = VISIBLE

                    gasButton.visibility = GONE
                    parkingButton.visibility = GONE
                    evButton.visibility = GONE
                    avoidMenuButton.visibility = GONE
                }
            }
            // hiding the adding/removing avoidance waypoint button menu screen
            avoidMenuBackButton?.setOnClickListener(){
                if(avoidMenu.visibility == VISIBLE){
                    avoidMenu.visibility = GONE

                    gasButton.visibility = VISIBLE
                    parkingButton.visibility = VISIBLE
                    evButton.visibility = VISIBLE
                    avoidMenuButton.visibility = VISIBLE
                }
            }

            // nearby gas stations are populated when the gas button is selected
            gasButton?.setOnClickListener() {
                val currentRoutes = mapboxNavigation.getNavigationRoutes()
                val route = currentRoutes[selectedRoute]
                val routeGeometry = route.directionsRoute.geometry()
                val routeCoordinates =
                    routeGeometry?.let { it1 -> LineString.fromPolyline(it1, 6).coordinates() }
                if (routeCoordinates != null) {
                    Log.d("GasSearch", "Route points count: ${routeCoordinates.size}")
                }


                val gasDrawable = ContextCompat.getDrawable(this, R.drawable.gas_station_icon)
                val gasBitmap = gasDrawable?.toBitmap(width = 85, height = 85)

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

            // allowing nearby EV buttons to populate when ev button is clicked
            evButton?.setOnClickListener() {

                val currentRoutes = mapboxNavigation.getNavigationRoutes()
                val route = currentRoutes[selectedRoute]
                val routeGeometry = route.directionsRoute.geometry()
                val routeCoordinates =
                    routeGeometry?.let { it1 -> LineString.fromPolyline(it1, 6).coordinates() }
                if (routeCoordinates != null) {
                    Log.d("ParkingSearch", "Route points count: ${routeCoordinates.size}")
                }


                val evDrawable = ContextCompat.getDrawable(this, R.drawable.ev_charging_station_icon)
                val evBitmap = evDrawable?.toBitmap(width = 85, height = 85)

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
            // populating nearby parkingg lots when the parking button is clicked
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

            // Setup Reroute Button to update the routes
            rerouteButton?.setOnClickListener() {
                Log.i("SafetyResultsBeforeReroute", "SafetyResults Before Reroute: $safetyResults")
                initNavigation()
            }

            // Create Avoidance Waypoint Button Functionality
            waypointButton?.setOnClickListener() {
                createAvoidanceWaypoints()
            }

            // Delete Avoidance Waypoint Button Functionality
            deleteWaypointButton?.setOnClickListener() {
                deleteAvoidanceWaypoints()
            }

            // These variables are used to store the number of instructions listed for removable
            // once the step menu is closed
            var textViewsAdded = mutableListOf<TextView>()
            var viewsAdded = mutableListOf<View>()


            // Setup Steps Button Functionality
            stepsButton?.setOnClickListener() {
                setWeatherDataVisibilityForSettings(false)
                toggleSettingsButtonVisibility(false)

                // Hide all other buttons from the screen
                safeButton.visibility = INVISIBLE
                dangerButton.visibility = INVISIBLE
                waypointButton.visibility = INVISIBLE
                deleteWaypointButton.visibility = INVISIBLE
                rerouteButton.visibility = INVISIBLE
                startNavButton.visibility = INVISIBLE
                gasButton.visibility = INVISIBLE
                evButton.visibility = INVISIBLE
                parkingButton.visibility = INVISIBLE
                backButton.visibility = INVISIBLE
                originBar.visibility = INVISIBLE
                destinationBar.visibility = INVISIBLE

                // Obtain the current Route Legs of the currently selected Naviagtion Route
                val currRouteLegs = mapboxNavigation.getNavigationRoutes().first().directionsRoute.legs()
                if (currRouteLegs != null) {
                    for (leg in currRouteLegs){
                        if (leg.steps() != null){
                            for (step in leg.steps()!!){
                                // Create the TextView Object for this step
                                val stepTextView = TextView(this)
                                stepTextView.layoutParams = LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.WRAP_CONTENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT
                                )

                                val stepManeuverText = step.maneuver().instruction()
                                val stepManeuverDistance = step.distance() * METERSTOMILES
                                val stepManeuverDistanceString = String.format("%.2f", stepManeuverDistance)

                                var stepText = "In $stepManeuverDistanceString miles, $stepManeuverText"
                                if (stepManeuverDistanceString == "0.00"){
                                    stepText = "$stepManeuverText"
                                }

                                stepTextView.text = stepText
                                stepTextView.setTextColor(AndroidColor.parseColor("#FFFFFF"))
                                stepTextView.textSize = 24.0f
                                stepTextView.setPadding(40, 20, 40, 20)

                                // Add the stepTextView object to the layout
                                stepsLinearLayout?.addView(stepTextView)
                                textViewsAdded.add(stepTextView)


                                // Create the Divider
                                val stepDivider = View(this)
                                stepDivider.layoutParams = LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.WRAP_CONTENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT
                                )

                                val dividerParams = stepDivider.layoutParams as ViewGroup.MarginLayoutParams
                                dividerParams.setMargins(20, 0, 20, 0)
                                stepDivider.layoutParams.height = 4

                                stepDivider.setBackgroundColor(AndroidColor.parseColor("#FFFFFF"))


                                // Add the Divider object to the layout
                                stepsLinearLayout?.addView(stepDivider)
                                viewsAdded.add(stepDivider)
                            }
                        }
                    }
                }
                stepsButton.visibility = INVISIBLE
                stepsView.visibility = VISIBLE
            }

            // Setup Steps Scroll View Back Button Functionality
            stepsBackButton?.setOnClickListener() {
                setWeatherDataVisibilityForSettings(true)
                toggleSettingsButtonVisibility(true)
                // Un-hide all buttons
                safeButton.visibility = VISIBLE
                dangerButton.visibility = VISIBLE
                waypointButton.visibility = VISIBLE
                deleteWaypointButton.visibility = VISIBLE
                rerouteButton.visibility = VISIBLE
                startNavButton.visibility = VISIBLE
                gasButton.visibility = VISIBLE
                evButton.visibility = VISIBLE
                parkingButton.visibility = VISIBLE
                backButton.visibility = VISIBLE
                originBar.visibility = VISIBLE
                destinationBar.visibility = VISIBLE

                for (view in textViewsAdded){
                    stepsLinearLayout.removeView(view)
                }
                for (view in viewsAdded){
                    stepsLinearLayout.removeView(view)
                }

                stepsButton.visibility = VISIBLE
                stepsView.visibility = INVISIBLE
            }
        }

        destEditText = findViewById(R.id.destinationQuery_text)
        originEditText = findViewById(R.id.originQuery_text)


        // Initialize destResultsView and its adapter
        destResultsView = findViewById(R.id.dest_results_view)
        destResultsView.initialize(
            SearchResultsView.Configuration(
                commonConfiguration = CommonSearchViewConfiguration()
            )
        )

        originResultsView = findViewById(R.id.origin_results_view)
        originResultsView.initialize(
            SearchResultsView.Configuration(
                commonConfiguration = CommonSearchViewConfiguration()
            )
        )

        destPlaceAutocompleteUiAdapter = PlaceAutocompleteUiAdapter(
            view = destResultsView,
            placeAutocomplete = placeAutocomplete
        )

        originPlaceAutocompleteUiAdapter = PlaceAutocompleteUiAdapter(
            view = originResultsView,
            placeAutocomplete = placeAutocomplete
        )

        originPlaceAutocompleteUiAdapter.addSearchListener(object : PlaceAutocompleteUiAdapter.SearchListener {
            override fun onSuggestionsShown(suggestions: List<PlaceAutocompleteSuggestion>) {
                // Nothing to do
            }

            override fun onSuggestionSelected(suggestion: PlaceAutocompleteSuggestion) {
                ignoreNextQueryUpdate = true  // Set flag BEFORE setting text
                originEditText.setText(suggestion.name)
                originEditText.clearFocus()
                originEditText.hideKeyboard()
                originResultsView.visibility = GONE
                
                // Update the origin point
                lifecycleScope.launch {
                    placeAutocomplete.select(suggestion)
                        .onValue { result ->
                            origin = result.coordinate
                        }
                    
                    initNavigation() // update your route using the new destination
                }
            }

            override fun onPopulateQueryClick(suggestion: PlaceAutocompleteSuggestion) {
                originEditText.setText(suggestion.name)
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
                ignoreNextQueryUpdate = true  // Set flag BEFORE setting text
                destEditText.setText(suggestion.name)
                destEditText.clearFocus()
                destEditText.hideKeyboard()
                destResultsView.visibility = GONE
                
                // Update the destination point
                lifecycleScope.launch {
                    placeAutocomplete.select(suggestion)
                        .onValue { result ->
                            goingTo = result.coordinate
                        }
                    
                    initNavigation()
                }
            }

            override fun onPopulateQueryClick(suggestion: PlaceAutocompleteSuggestion) {
                destEditText.setText(suggestion.name)
            }

            override fun onError(e: Exception) {
                // Nothing to do
            }

        })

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

            }
        })

    }

// routes the user to their desintation
    @OptIn(ExperimentalPreviewMapboxNavigationAPI::class)
    @SuppressLint("MissingPermission")
    private fun routeUser(includeAlternativeRoutes: Boolean = false, pointToExclude: Point? = null) {
        val destination = goingTo

    // if waypoints have been added, avoid them on the route
        if (pointToExclude != null){
            Log.i("routeUser", "adding a point to exclude $pointToExclude")
            addPointToExclude(pointToExclude)
        }

        val allPointsToExclude = mutableListOf<Point>()

        for (annotation in circleAnnotationManager.annotations) {
            allPointsToExclude.add(annotation.point)
        }

        for (point in pointsToExclude.value){
            allPointsToExclude.add(point)
        }


        var exclusionPoints: Exclude? = null
        if (allPointsToExclude.isNotEmpty()) {

            exclusionPoints = Exclude.builder()
                .points(allPointsToExclude)
                .build()
        }

        Log.i("routeUser", "Here is the exclude points $exclusionPoints")
// route requrested based on whether safe walk is enabled or not
        mapboxNavigation.requestRoutes(
        if (isSafeWalkEnabled.value == true) {
                RouteOptions.builder()
                    .applyDefaultNavigationOptions()
                    .profile(DirectionsCriteria.PROFILE_WALKING)
                    .alternatives(true)
                    .coordinatesList(listOf(origin, destination))
                    .apply {
                        if (exclusionPoints != null) {
                            excludeObject(exclusionPoints)
                        }
                    }
                    .layersList(listOf(mapboxNavigation.getZLevel(), null))
                    .build()
            }
            else {
                RouteOptions.builder()
                    .applyDefaultNavigationOptions()
                    .profile(DirectionsCriteria.PROFILE_DRIVING_TRAFFIC)
                    .alternatives(includeAlternativeRoutes)
                    .coordinatesList(listOf(origin, destination))
                    .apply {
                        if (exclusionPoints != null) {
                            excludeObject(exclusionPoints)
                        }
                    }
                    .build()
                 },
            object : NavigationRouterCallback {
                override fun onCanceled(routeOptions: RouteOptions, routerOrigin: String) {}

                override fun onFailure(reasons: List<RouterFailure>, routeOptions: RouteOptions) {}

                override fun onRoutesReady(routes: List<NavigationRoute>, routerOrigin: String) {
                    // Update the navigation session with the new routes.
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
                    if (isSafeWalkEnabled.value == false){ // this affects safe walk somehow
                         navigationCamera.requestNavigationCameraToOverview()
                    }

                    // Optionally, if you're replaying the route simulation,
                    // stop the old replay, push the new events, and start replaying.
                    val replayData = replayRouteMapper.mapDirectionsRouteGeometry(routes.first().directionsRoute)
                    mapboxNavigation.mapboxReplayer.clearEvents()
                    mapboxNavigation.mapboxReplayer.pushEvents(replayData)
                    mapboxNavigation.mapboxReplayer.seekTo(replayData.first())
                }
            }
        )
    }

    // function to display the weather UI details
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

    // function to get the AQI text
    private fun getAqiText(aqi: Int): String {
        return when (aqi) {
            1 -> "Good"
            2 -> "Fair"
            3 -> "Moderate"
            4 -> "Poor"
            5 -> "Very Poor"
            else -> "Unknown"
        }
    }

    // function to get the associated AQI color
    private fun getAqiColor(aqi: Int): Color {
        return when (aqi) {
            1 -> Color.Green
            2 -> Color.Yellow
            3 -> Orange
            4 -> Color.Red
            5 -> Purple
            else -> Color.Gray
        }
    }

    // function to fetch the weather data
    private suspend fun fetchWeatherData(lat: Double, lon: Double): Map<String, Any>? {
        val apiKey = getString(R.string.openweather_api_key)
        val weatherUrlString = "https://api.openweathermap.org/data/2.5/weather?lat=$lat&lon=$lon&appid=$apiKey&units=imperial"
        val pollutionUrlString = "https://api.openweathermap.org/data/2.5/air_pollution?lat=$lat&lon=$lon&appid=$apiKey"
        return withContext(Dispatchers.IO) {
            try {
                val weatherUrl = URL(weatherUrlString)
                val pollutionUrl = URL(pollutionUrlString)
                
                val weatherConnection = weatherUrl.openConnection() as HttpURLConnection
                weatherConnection.connectTimeout = 10000
                weatherConnection.readTimeout = 10000
                
                val pollutionConnection = pollutionUrl.openConnection() as HttpURLConnection
                pollutionConnection.connectTimeout = 10000
                pollutionConnection.readTimeout = 10000
                
                weatherConnection.requestMethod = "GET"
                pollutionConnection.requestMethod = "GET"
                
                if (weatherConnection.responseCode == 200 && pollutionConnection.responseCode == 200) {
                    val weatherResponse = weatherConnection.inputStream.bufferedReader().readText()
                    val pollutionResponse = pollutionConnection.inputStream.bufferedReader().readText()
                    val weatherData = JSONObject(weatherResponse)
                    val pollutionData = JSONObject(pollutionResponse)

                    val weatherId = weatherData.getJSONArray("weather").getJSONObject(0).getInt("id")
                    val weatherMain = weatherData.getJSONArray("weather").getJSONObject(0).getString("main")
                    val weatherDesc = weatherData.getJSONArray("weather").getJSONObject(0).getString("description")
                    Log.d("WeatherData", "ID: $weatherId, Main: $weatherMain, Description: $weatherDesc")
                    
                    val backendRating = try {
                        fetchDrivabilityRating(lat, lon)
                    } catch (e: Exception) {
                        Log.w("WeatherData", "Backend unavailable, using local determination")
                        null
                    }

                    val drivabilityRating = backendRating ?: determineLocalDrivabilityRating(
                        weatherId,
                        weatherData.optInt("visibility", 10000),
                        weatherData.getJSONObject("wind").getDouble("speed")
                    )
                    
                    Log.d("WeatherData", "Final drivability rating used in UI: $drivabilityRating")

                    // Check for dangerous conditions right after obtaining the weather data
                    if (drivabilityRating.equals("dangerous", ignoreCase = true)) {
                        Log.d("WeatherAlert", "Dangerous driving conditions detected")
                    }

                    return@withContext mapOf(
                        "temperature" to weatherData.getJSONObject("main").getDouble("temp"),
                        "humidity" to weatherData.getJSONObject("main").getInt("humidity"),
                        "clouds" to weatherData.getJSONObject("clouds").getInt("all"),
                        "visibility" to weatherData.optInt("visibility", -1),
                        "wind_speed" to weatherData.getJSONObject("wind").getDouble("speed"),
                        "weather_ids" to weatherId,
                        "air_quality_index" to pollutionData.getJSONArray("list").getJSONObject(0).getJSONObject("main").getInt("aqi"),
                        "drivability_rating" to drivabilityRating
                    )
                } else {
                    Log.e("WeatherData", "Failed to fetch weather data, status codes: Weather=${weatherConnection.responseCode}, Pollution=${pollutionConnection.responseCode}")
                    null
                }
            } catch (e: Exception) {
                Log.e("WeatherData", "Error fetching weather data: ${e.message}", e)
                null
            }
        }
    }

    // function to determine the weather safety rating
    private fun determineLocalDrivabilityRating(weatherId: Int, visibility: Int, windSpeed: Double): String {
        Log.d("WeatherData", "Determining rating locally: ID=$weatherId, visibility=$visibility, windSpeed=$windSpeed")

        if ((weatherId in 200..299) ||
            (weatherId in listOf(502, 503, 504, 522, 531)) ||
            (weatherId in listOf(602, 622, 611, 612, 613)) ||
            (weatherId == 511) ||
            (weatherId in listOf(741, 751, 761, 762, 771, 781)) ||
            (visibility < 1000) ||
            (windSpeed > 20)) {

            Log.d("WeatherData", "Local determination: DANGEROUS")
            return "dangerous"
        } else if ((weatherId in listOf(500, 501, 520, 521)) ||
            (weatherId in 300..399) ||
            (weatherId in listOf(600, 601, 620, 621)) ||
            (weatherId in listOf(701, 721)) ||
            (visibility in 1000 until 5000) ||
            (windSpeed in 10.0..20.0)) {

            Log.d("WeatherData", "Local determination: CAUTION")
            return "caution"
        } else {
            Log.d("WeatherData", "Local determination: SAFE")
            return "safe"
        }
    }

    // function to determine the general safety rating of a route
    private suspend fun fetchDrivabilityRating(lat: Double, lon: Double): String {
        return try {
            val backendApiInterface = BackendApiUtil()
            val coordinate = Coordinate(lat.toFloat(), lon.toFloat())
            val response = backendApiInterface.getPointSafety(coordinate)

            // Check to see whats actually returned from the backend
            val rating = response.drivabilityRating ?: "safe"
            Log.d("FetchDrivability", "Raw drivability rating from backend: $rating")
            
            rating
        } catch (e: Exception) {
            Log.e("FetchDrivability", "Error fetching drivability rating: ${e.message}", e)
            throw e
        }
    }

    // The stuff down here is all just imperial/metric conversions
    private fun formatTemperature(tempF: Double, unitSystem: UnitSystem): String {
        return if (unitSystem == UnitSystem.IMPERIAL) {
            "${tempF.toInt()}°F"
        } else {
            val tempC = (tempF - 32) * 5 / 9
            "${tempC.toInt()}°C"
        }
    }

    // This one is a bit more cuz having like 0.02 miles is a bit weird
    // so we just convert it to feet same with km but like metric stuff is easy to understand
    // regardless of km or m but to keep it consistent with imperial did it for metric too
    @SuppressLint("DefaultLocale")
    private fun formatVisibility(visibilityInMeters: Int, unitSystem: UnitSystem): String {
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

    // formating speed units based on unit system selected
    @SuppressLint("DefaultLocale")
    private fun formatWindSpeed(speedMph: Double, unitSystem: UnitSystem): String {
        return if (unitSystem == UnitSystem.IMPERIAL) {
            String.format("%.1f mph", speedMph)
        } else {
            val speedKmh = speedMph * 1.60934
            String.format("%.1f km/h", speedKmh)
        }
    }

    // function to get the address from the location
    // used the android geocoder instead of Mapbox geocoder
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun getAddressFromLocation(context: Context, latitude: Double, longitude: Double, callback: (String) -> Unit) {
        // Geocoder.java line 94
        val geocoder = Geocoder(context, Locale.getDefault())

        // again this stuff came right from Geocoder.java so go to that file line 164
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

    // dialog content to confirm a user wants to add a specific stop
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

    // dialog content to confirm a user wants to remove a specific added stop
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

    // actually removing the stop from the route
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
                Toast.makeText(this@MainActivity, "Stop removed!", Toast.LENGTH_SHORT).show()
            }
            override fun onFailure(reasons: List<RouterFailure>, routeOptions: RouteOptions) {
                Toast.makeText(this@MainActivity, "Failed to remove stop", Toast.LENGTH_SHORT).show()
            }
            override fun onCanceled(routeOptions: RouteOptions, routerOrigin: String) {
                // nothing to do here
            }
        })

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
                Toast.makeText(this@MainActivity, "Stop added!", Toast.LENGTH_SHORT).show()
            }

            override fun onFailure(reasons: List<RouterFailure>, routeOptions: RouteOptions) {
                Toast.makeText(this@MainActivity, "Failed to add stop", Toast.LENGTH_SHORT).show()
            }

            override fun onCanceled(routeOptions: RouteOptions, routerOrigin: String) {
                // nothing to do here
            }
        })
    }

    // initializing all the map components for the route
    private fun initializeMapComponents() {

        // create a new Mapbox map
        setContentView(R.layout.activity_main)
        safeWalkTripProgress = SafeWalkTripProgress(this)
        //setContentView(R.layout.activity_main)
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


        // get the user's current location first
        getCurrentLocation { location ->
            // Set camera to user's location
            mapView.mapboxMap.setCamera(
                CameraOptions.Builder()
                    .center(Point.fromLngLat(location.longitude, location.latitude))
                    .zoom(14.0)
                    .build()
            )
        }

        // Initialize location puck using navigationLocationProvider as its data source
        mapView.location.apply {
            setLocationProvider(navigationLocationProvider)
            locationPuck = LocationPuck2D()
            enabled = true
        }

        // set viewportDataSource, which tells the navigationCamera where to look
        viewportDataSource = MapboxNavigationViewportDataSource(mapView.mapboxMap)

        // set padding for the navigation camera
        val pixelDensity = this.resources.displayMetrics.density
        viewportDataSource.followingPadding =
            EdgeInsets(
                180.0 * pixelDensity,
                40.0 * pixelDensity,
                400.0 * pixelDensity,
                40.0 * pixelDensity
            )

        viewportDataSource.overviewPadding =
                EdgeInsets(
                    400.0 * pixelDensity,
                    40.0 * pixelDensity,
                    400.0 * pixelDensity,
                    40.0 * pixelDensity
                )

        // initialize a NavigationCamera
        navigationCamera = NavigationCamera(mapView.mapboxMap, mapView.camera, viewportDataSource)

        // Initialize Route Line API and View for drawing the Route on map
        routeLineApi = MapboxRouteLineApi(MapboxRouteLineApiOptions.Builder().build())
        val customColors = RouteLineColorResources.Builder()
            .routeDefaultColor(AndroidColor.parseColor("green"))
            //.routeCasingColor(AndroidColor.parseColor("green"))
            //.alternativeRouteCasingColor(AndroidColor.parseColor("red"))
            .build()

        val routeLineViewOptions = MapboxRouteLineViewOptions.Builder(this)
            .routeLineColorResources(customColors)
            .build()
        routeLineView = MapboxRouteLineView(routeLineViewOptions)

        // Create the Annotation Managers the Manage the Avoidance Waypoints and Real-Time Crime Points
        val annotationApi = mapView.annotations
        circleAnnotationManager = annotationApi.createCircleAnnotationManager()
        circleAnnotationManager.addDragListener(object : OnCircleAnnotationDragListener {
            override fun onAnnotationDrag(annotation: Annotation<*>) {
                // Nothing for now
            }

            override fun onAnnotationDragStarted(annotation: Annotation<*>) {
                // Nothing for now
            }

            override fun onAnnotationDragFinished(annotation: Annotation<*>) {
                val annotationGeometry = annotation.geometry
                val annotationData = annotationGeometry.toString()

                if (annotationGeometry.type() == "Point")
                {
                    val openBracketIndex = annotationData.indexOf("[")
                    val commaIndex = annotationData.indexOf(",", openBracketIndex)
                    val closeBracketIndex = annotationData.indexOf("]")

                    val annotationLong = annotationData.substring(openBracketIndex + 1, commaIndex).toDouble()
                    val annotationLat = annotationData.substring(commaIndex + 1, closeBracketIndex).toDouble()

                    if (mapView.mapboxMap.cameraState.zoom < 18.0)
                    {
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

        // waypoint functionality
        crimeCircleAnnotationManager = annotationApi.createCircleAnnotationManager()
        userReportedHazardAnnotationManager = annotationApi.createCircleAnnotationManager()
        userReportedHazardAnnotationManager.addClickListener(object : OnCircleAnnotationClickListener {
            override fun onAnnotationClick(annotation: CircleAnnotation): Boolean {
                val eventType = annotation.getData()
                if (eventType != null) {
                    val eventString = eventType.toString()
                    Toast.makeText(baseContext, eventString, LENGTH_LONG).show()
                }
                return true
            }
        })

        routeArrowApi = MapboxRouteArrowApi()
        val routeArrowOptions = RouteArrowOptions.Builder(this)
            .withArrowColor(AndroidColor.BLUE)
            .build()
        routeArrowView = MapboxRouteArrowView(routeArrowOptions)

        maneuverView = findViewById(R.id.maneuverView)

    }

    // Routes Observer Draws a Route Line and Origin & Destination Circles
    private val routesObserver = RoutesObserver { routeUpdateResult ->
        if (routeUpdateResult.navigationRoutes.isNotEmpty()) {
            // Generate route geometries and render them
            routeLineApi.setNavigationRoutes(routeUpdateResult.navigationRoutes) { value ->
                mapView.mapboxMap.style?.apply {
                    routeLineView.renderRouteDrawData(this, value)
                    routeLineView.showAlternativeRoutes(this)
                }
            }

            // Update viewportSourceData to include the new Route
            viewportDataSource.onRouteChanged(routeUpdateResult.navigationRoutes.first())
            viewportDataSource.evaluate()

            // Set the navigationCamera to OVERVIEW (THIS CONFLICTS W SAFE WALK ??)
            if (isSafeWalkEnabled.value == false && isInRoute.value == false) {
                navigationCamera.requestNavigationCameraToOverview()
            }
        }
    }


    // locationObserver updates the location puck and camera to follow the user's location
    private val locationObserver =
        object : LocationObserver {
            override fun onNewRawLocation(rawLocation: Location) {}

            override fun onNewLocationMatcherResult(locationMatcherResult: LocationMatcherResult) {
                val enhancedLocation = locationMatcherResult.enhancedLocation
                // update location puck's position on the map
                navigationLocationProvider.changePosition(
                    location = enhancedLocation,
                    keyPoints = locationMatcherResult.keyPoints,
                )

                // Temp code to test updating the user location
                origin = Point.fromLngLat(enhancedLocation.longitude, enhancedLocation.latitude)

                // update viewportDataSource to trigger camera to follow the location
                viewportDataSource.onLocationChanged(enhancedLocation)
                viewportDataSource.evaluate()

            }
        }

    // define MapboxNavigation
    @OptIn(ExperimentalPreviewMapboxNavigationAPI::class)
    private val mapboxNavigation: MapboxNavigation by
    requireMapboxNavigation(
        onResumedObserver =
        object : MapboxNavigationObserver {
            @SuppressLint("MissingPermission")
            override fun onAttached(mapboxNavigation: MapboxNavigation) {
                // Register observers
                mapboxNavigation.registerRoutesObserver(routesObserver)
                mapboxNavigation.registerLocationObserver(locationObserver)
                mapboxNavigation.registerRouteProgressObserver(routeProgressObserver)

                replayProgressObserver =
                    ReplayProgressObserver(mapboxNavigation.mapboxReplayer)
                mapboxNavigation.registerRouteProgressObserver(replayProgressObserver)
                mapboxNavigation.startReplayTripSession()
            }

            // unregister
            override fun onDetached(mapboxNavigation: MapboxNavigation) {
                // Unregister observers
                mapboxNavigation.unregisterRoutesObserver(routesObserver)
                mapboxNavigation.unregisterLocationObserver(locationObserver)
                mapboxNavigation.unregisterRouteProgressObserver(routeProgressObserver)
                mapboxNavigation.unregisterRouteProgressObserver(replayProgressObserver)
                mapboxNavigation.mapboxReplayer.stop()
                mapboxNavigation.stopTripSession()

            }
        },
        onInitialize = this::initNavigation
    )


    // on initialization of MapboxNavigation, request a route between two fixed points
    @OptIn(ExperimentalPreviewMapboxNavigationAPI::class)
    private fun initNavigation() {
        MapboxNavigationApp.setup(NavigationOptions.Builder(this).build())

        // initialize location puck
        mapView.location.apply {
            setLocationProvider(navigationLocationProvider)
            this.locationPuck = createDefault2DPuck()
            enabled = true
        }

        // Attach a listener to update the origin whenever the location changes
        mapView.location.addOnIndicatorPositionChangedListener { point ->
            val originEditText = findViewById<EditText>(R.id.originQuery_text)
            if (originEditText.text?.isEmpty() == true)
            {
                // point is a Mapbox GeoJSON Point containing longitude and latitude
                origin = point
                Log.d("LocationUpdate", "Origin updated: $origin")
            }
        }
        val destination = goingTo
        val allPointsToExclude = mutableListOf<Point>()

        // add avoidance waypoints and crime avoidance areas for route
        for (annotation in circleAnnotationManager.annotations) {
            allPointsToExclude.add(annotation.point)
        }

        for (annotation in crimeCircleAnnotationManager.annotations) {
            allPointsToExclude.add(annotation.point)
        }

        var exclusionPoints: Exclude? = null
        if (allPointsToExclude.isNotEmpty()) {
            exclusionPoints = Exclude.builder()
                .points(allPointsToExclude)
                .build()
        }

        // set the route to driving once route is selected
        mapboxNavigation.requestRoutes(
            RouteOptions.builder()
                .applyDefaultNavigationOptions()
                .profile(DirectionsCriteria.PROFILE_DRIVING_TRAFFIC)
                .alternatives(true)
                .coordinatesList(listOf(origin, destination))
                .apply {
                    if (exclusionPoints != null) {
                        excludeObject(exclusionPoints)
                    }
                }
                .layersList(listOf(mapboxNavigation.getZLevel(), null))
                .build(),
            object : NavigationRouterCallback {
                override fun onCanceled(routeOptions: RouteOptions, routerOrigin: String) {}
                override fun onFailure(reasons: List<RouterFailure>, routeOptions: RouteOptions) {}
                override fun onRoutesReady(routes: List<NavigationRoute>, routerOrigin: String) {
                    mapboxNavigation.setNavigationRoutes(routes)
                    Log.d("RouteSetup", "Routes set: ${routes.size}")

                    // Store the routes returned for later use
                    navRoutes = routes

                    // Log the first route's maneuvers
                    val firstRoute = routes.firstOrNull()
                    if (firstRoute != null) {
                        Log.d("RouteSetup", "First route maneuvers: ${firstRoute.directionsRoute.legs()?.firstOrNull()?.steps()}")
                    }

                    // Calc Safety Scores
                    safteyScore = calcSafetyScoresNew(navRoutes)
                    Log.i("SafetyResults", "Safety Results: $safteyScore")

                    // Reset Button UI While Calculating new scores
                    val routeOneButton = findViewById<Button>(R.id.safeButton)
                    val routeTwoButton = findViewById<Button>(R.id.dangerButton)

                    routeOneButton.text = "Pending..."
                    routeTwoButton.text = "Pending..."
                    routeOneButton.setBackgroundColor(AndroidColor.parseColor("#808080"))
                    routeTwoButton.setBackgroundColor(AndroidColor.parseColor("#808080"))

                    findViewById<View>(R.id.routeOneSelection).visibility = VISIBLE
                    findViewById<View>(R.id.routeTwoSelection).visibility = INVISIBLE

                    // Grab the UI Text Elements to update the Route Descriptions
                    val routeOneText = findViewById<TextView>(R.id.textView5)
                    val routeTwoText = findViewById<TextView>(R.id.textView6)

                    val routeOneDuration = routes.first().directionsRoute.duration() / 60
                    val routeOneDistance = routes.first().directionsRoute.distance() * METERSTOMILES
                    val routeOneDurationString = String.format("%.0f", routeOneDuration)
                    val routeOneDistanceString = String.format("%.2f", routeOneDistance)
                    routeOneText.text = "$routeOneDurationString mins ($routeOneDistanceString miles)"

                    if (routes.size > 1)
                    {
                        val routeTwoDuration = routes[1].directionsRoute.duration() / 60
                        val routeTwoDistance = routes[1].directionsRoute.distance() * METERSTOMILES
                        val routeTwoDurationString = String.format("%.0f", routeTwoDuration)
                        val routeTwoDistanceString = String.format("%.2f", routeTwoDistance)
                        routeTwoText.text = "$routeTwoDurationString mins ($routeTwoDistanceString miles)"
                    }
                    else
                    {
                        routeTwoText.text = "No Routes Found."
                    }

                    // start simulated user movement
                    val replayData =
                        replayRouteMapper.mapDirectionsRouteGeometry(routes.first().directionsRoute)
                    mapboxNavigation.mapboxReplayer.pushEvents(replayData)
                    mapboxNavigation.mapboxReplayer.seekTo(replayData[0])
                }
            }
        )
    }

    // update the route when needed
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
                    if (isSafeWalkEnabled.value == false){ // this affects safe walk somehow
                        navigationCamera.requestNavigationCameraToOverview()
                    }
                    Toast.makeText(this@MainActivity, "New route generated", Toast.LENGTH_SHORT).show()
                }
                override fun onFailure(reasons: List<RouterFailure>, routeOptions: RouteOptions) {
                    Toast.makeText(this@MainActivity, "Failed to generate route", Toast.LENGTH_SHORT).show()
                }
                override fun onCanceled(routeOptions: RouteOptions, routerOrigin: String) {
                    // Handle if necessary
                }
            })
        } else {
            Toast.makeText(this, "Please set both origin and destination.", Toast.LENGTH_SHORT).show()
        }

    }

    // SAFE WALK: This function updates the navigation & routes when safe walk is triggered
    @OptIn(ExperimentalPreviewMapboxNavigationAPI::class)
    private fun updateNavigationProfile(profile: String, origin: Point, destination: Point) {
        val routeOptions = RouteOptions.builder()
            .applyDefaultNavigationOptions()
            .coordinatesList(listOf(origin, destination))
            .profile(profile)
            .alternatives(true)
            .build()
        mapboxNavigation.requestRoutes(routeOptions, object : NavigationRouterCallback {
            override fun onCanceled(routeOptions: RouteOptions, routerOrigin: String) {}
            override fun onFailure(reasons: List<RouterFailure>, routeOptions: RouteOptions) {
            Log.e("SafeWalkRouteSetup", "Route calculation failed: $reasons") }
            override fun onRoutesReady(routes: List<NavigationRoute>, routerOrigin: String) {
                if (routes.isNotEmpty()) {
                    mapboxNavigation.setNavigationRoutes(routes) // Set the routes

                    handleSafeWalkStart()
                    // Setup a route progress observer.
                    mapboxNavigation.registerRouteProgressObserver(object: RouteProgressObserver {
                        override fun onRouteProgressChanged(routeProgress: RouteProgress) {
                            safeWalkTripProgress.updateTripProgress(routeProgress)
                        }
                    })
                    mapboxNavigation.startReplayTripSession() // Start navigation
                } else {
                    // Handle no routes found
                }
            }
        })
    }

    // SAFE WALK: this function calls updateNavigationProfile once safe walk has been enabled
    fun switchToWalkingMode(origin: Point, destination: Point) {
        if (isSafeWalkEnabled.value == true) {
            updateNavigationProfile(DirectionsCriteria.PROFILE_WALKING, origin, destination)
        }
        else
        {
            updateNavigationProfile(DirectionsCriteria.PROFILE_DRIVING_TRAFFIC, origin, destination)
        }
    }

    // creating the crime waypoint to be visible
    private fun createCrimeWaypoint(lat: Double, lon: Double) {
        // Set options for the resulting circle layer.
        val circleAnnotationOptions: CircleAnnotationOptions = CircleAnnotationOptions()
            .withPoint(Point.fromLngLat(lon, lat))
            // Style the circle that will be added to the map.
            .withCircleRadius(8.0)
            .withCircleColor("#EED202")
            .withCircleStrokeWidth(2.0)
            .withCircleStrokeColor("#000000")
        crimeCircleAnnotationManager.create(circleAnnotationOptions)
    }
    // Add near other navigation-related functions as the user moves along the route
    private val routeProgressObserver = object : RouteProgressObserver {
        override fun onRouteProgressChanged(routeProgress: RouteProgress) {
            routeState.setState(routeProgress.currentState.toString())
            var state = routeState.getState().toString()
            Log.d("CheckState", state)

            // updating the maneuver view to display the drive route updates
            val maneuvers = maneuverApi.getManeuvers(routeProgress)
            maneuverView?.renderManeuvers(maneuvers)
            tripProgressApi.getTripProgress(routeProgress).let { update ->
                tripProgressView?.render(update)

            }

            // calculating the distance left
            val distanceFormatter = MapboxDistanceFormatter(formatterOptions)
            _distanceRemaining.value = distanceFormatter.formatDistance(routeProgress.distanceRemaining.toDouble()).toString()
            if (isSafeWalkEnabled.value == false) {
                val timeRemainingInSeconds = routeProgress.durationRemaining.toInt()
                Log.i("RouteDistance", "Total Seconds : $timeRemainingInSeconds")
                val hours = timeRemainingInSeconds / 3600
                val minutes = (timeRemainingInSeconds % 3600) / 60
                _timeRemaining.value = when {
                    timeRemainingInSeconds <= 0 -> "Calculating..."
                    hours > 0 -> "${hours}h ${minutes}min"
                    minutes > 0 -> "${minutes}min"
                    else -> "Less than 1min"
                }

                // calculating the eta
                val calendar = Calendar.getInstance()
                calendar.timeInMillis = System.currentTimeMillis() + timeRemainingInSeconds * 1000
                _eta.value = DateFormat.format("h:mm a", calendar).toString()
            }
            state = routeState.getState().toString()
            if (state == "COMPLETE")
            {
                onArrivedSafely()
            }
        }
    }

    // SAFE WALK: set viewing
    @OptIn(ExperimentalPreviewMapboxNavigationAPI::class)
    private fun handleSafeWalkStart()
    {
        val pixelDensity = this.resources.displayMetrics.density
        viewportDataSource.followingPadding =
            EdgeInsets(
                180.0 * pixelDensity,
                40.0 * pixelDensity,
                250.0 * pixelDensity,
                40.0 * pixelDensity
            )

    }

    // on route completed stop the trip session and mapboxReplayer
    @OptIn(ExperimentalPreviewMapboxNavigationAPI::class)
    private fun handleRouteCompletion()
    {
        mapboxNavigation.mapboxReplayer.stop()
        mapboxNavigation.stopTripSession()
    }


    // Function Used to create avoidance waypoints
    private fun createAvoidanceWaypoints() {
        // Limit the Total amount of Avoidance Waypoints a user can place to 10
        if (circleAnnotationManager.annotations.size < 10)
        {
            // Define the Point at which to spawn the Avoidance Waypoint
            // Which is the current center of the screen in the map
            val spawnPoint = mapView.mapboxMap.cameraState.center

            // Create the Amount that we want to zoom the camera in by
            var zoomAmount = mapView.mapboxMap.cameraState.zoom
            // Don't zoom in farther than 14.0
            if (zoomAmount + 2.0 < 14.0) {
                zoomAmount += 2.0
            }

            // Set options for the resulting circle layer.
            val circleAnnotationOptions: CircleAnnotationOptions = CircleAnnotationOptions()
                // Define a geographic coordinate.
                //.withPoint(Point.fromLngLat(-84.48131335811162, 42.73438016715576))
                .withPoint(spawnPoint)
                // Style the circle that will be added to the map.
                .withCircleRadius(8.0)
                .withCircleColor("#AA0000")
                .withCircleOpacity(0.5)
                .withCircleStrokeWidth(2.0)
                .withCircleStrokeColor("#ffffff")
                .withDraggable(true)
            // Add the resulting circle to the map.
            circleAnnotationManager.create(circleAnnotationOptions)

            // Move the Camera to zoom out and clearly display the newly created waypoint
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

            // Display a message to tell the user the waypoint has been created
            Toast.makeText(this, "Avoidance Waypoint Created", LENGTH_LONG).show()
        }
        else
        {
            // Display a message to tell the user they cannot place more than 10 waypoints
            Toast.makeText(this, "You can only place a maximum of 10 Avoidance Waypoints", LENGTH_LONG).show()
        }
    }

    // Function used to delete avoidance waypoints
    // Deletes the most recently created waypoint
    private fun deleteAvoidanceWaypoints() {
        if (circleAnnotationManager.annotations.isNotEmpty())
        {
            circleAnnotationManager.delete(circleAnnotationManager.annotations.last())
            Toast.makeText(this, "Avoidance Waypoint Deleted", LENGTH_LONG).show()
        }
    }

    // is timer visible after warning pop up and adding time
    private var isTimerVisible = false
    // checks if warning pop up should trigger
    private var shouldTriggerWarning = true

    // SAFE WALK: adding more time after user took too long
    private fun grantMoreTime(addedMinutes: Int) {
        addTimeModel.startTimer(addedMinutes)
        isTimerVisible = true
    }
    // SAFE WALK: keep track of timer state after adding time warning pop up
    private fun observeTimerState() {
        lifecycleScope.launch {
            addTimeModel.timerState.collect { state ->
                if(isTimerVisible){
                    updateTimerDisplay(state.minutes, state.seconds)
                    if (state.finished) {
                        onTimerFinished()
                    }
                }

            }
        }
    }
    // SAFE WALK: Update timer display for after warning pop up
    private fun updateTimerDisplay(minutes: Long, seconds: Long) {
        safeWalkTripProgress.updateTimerDisplay(minutes, seconds) // Delegate to SafeWalkTripProgress
    }
    // SAFE WALK: alert timer has finished on adding time after warning
    private fun onTimerFinished() {
        isTimerVisible = false
        val state = routeState.getState()
        if (state == "COMPLETE")
        {
            onArrivedSafely()
        }
        else
        {
            onTriggerWarning()
        }
        cancelTimer()
    }
    // SAFE WALK: cancel adding extra time after warning timer
    private fun cancelTimer(){
        addTimeModel.cancelTimer()
    }

    // SAFE WALK: when the user has taken too long to reach their destination, warning alert dialog appears
    private fun triggerWarning(){
        // to avoid warning being triggered multiple times in one instance
        if (!shouldTriggerWarning)
        {
            return
        }
        val safewalkBar = findViewById<View>(R.id.safewalk_bar)
        val color = AndroidColor.parseColor("#F6BD16")
        val alpha = (255 * 0.5).toInt()
        val colorWithAlpha = AndroidColor.argb(alpha, AndroidColor.red(color), AndroidColor.green(color), AndroidColor.blue(color))
        safewalkBar.setBackgroundColor(colorWithAlpha)
        showSafeWalkYellowState.value = true
    }
    // SAFE WALK: when the user doesn't respond to the warning alert in time (red)
    private fun triggerFinalWarning(){
        val safewalkBar = findViewById<View>(R.id.safewalk_bar)
        val color = AndroidColor.parseColor("#A44343")
        val alpha = (255 * 0.8).toInt()
        val colorWithAlpha = AndroidColor.argb(alpha, AndroidColor.red(color), AndroidColor.green(color), AndroidColor.blue(color))
        safewalkBar.setBackgroundColor(colorWithAlpha)
    }

    // SAFE WALK: requests permission to call phone
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == ALERT_CONTACT_PERMISSION_REQUEST) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                emergencyContactHandler.alertEmergencyContact()
            } else {
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // SAFE WALK: enables safe walk UI
    private fun enableSafeWalkUI() {
        // Show safe walk UI components
        findViewById<TextView>(R.id.safewalk_waiting_text).visibility = VISIBLE
        findViewById<View>(R.id.safewalk_bar).visibility = VISIBLE
        findViewById<ImageView>(R.id.safewalk_walking_logo).visibility = VISIBLE
        findViewById<TextView>(R.id.safewalk_time_remaining).visibility = VISIBLE
        findViewById<TextView>(R.id.safewalk_eta).visibility = VISIBLE

        // Hide driving mode components
        findViewById<TextView>(R.id.tv_arrival).visibility = INVISIBLE
        findViewById<TextView>(R.id.tv_distance).visibility = INVISIBLE
        findViewById<TextView>(R.id.tv_duration).visibility = INVISIBLE
        findViewById<TextView>(R.id.tv_arrival_label).visibility = INVISIBLE
        findViewById<TextView>(R.id.tv_distance_label).visibility = INVISIBLE
        findViewById<TextView>(R.id.tv_duration_label).visibility = INVISIBLE

        val carButton = findViewById<Button>(R.id.safewalk_button)
        carButton.y = 1775f

        // Update bottomBar background with transparency
        val bottomBar = findViewById<View>(R.id.bottom_bar)
        bottomBar.visibility = VISIBLE
        val color = AndroidColor.parseColor("#FFC8C4C4")
        val alpha = 0 // Transparent
        val colorWithAlpha = AndroidColor.argb(alpha, AndroidColor.red(color), AndroidColor.green(color), AndroidColor.blue(color))
        bottomBar.setBackgroundColor(colorWithAlpha)

        val drivingBar = findViewById<LinearLayout>(R.id.bottom_bar)
        drivingBar.visibility = GONE
    }

    // DRIVING MODE: enables driving UI after safe walk mode
    private fun enableDrivingUI() {
        // Hide safe walk UI components
        findViewById<TextView>(R.id.safewalk_waiting_text).visibility = INVISIBLE
        findViewById<View>(R.id.safewalk_bar).visibility = INVISIBLE
        findViewById<ImageView>(R.id.safewalk_walking_logo).visibility = INVISIBLE
        findViewById<TextView>(R.id.safewalk_time_remaining).visibility = INVISIBLE
        findViewById<TextView>(R.id.safewalk_eta).visibility = INVISIBLE
        val safeWalkButton = findViewById<Button>(R.id.safewalk_button)
        safeWalkButton.y = 1990f

        // Show driving mode components
        findViewById<TextView>(R.id.tv_arrival).visibility = VISIBLE
        findViewById<TextView>(R.id.tv_distance).visibility = VISIBLE
        findViewById<TextView>(R.id.tv_duration).visibility = VISIBLE
        findViewById<TextView>(R.id.tv_arrival_label).visibility = VISIBLE
        findViewById<TextView>(R.id.tv_distance_label).visibility = VISIBLE
        findViewById<TextView>(R.id.tv_duration_label).visibility = VISIBLE

        // Update bottomBar background with color
        val bottomBar = findViewById<View>(R.id.bottom_bar)
        bottomBar.visibility = VISIBLE
        val color = AndroidColor.parseColor("#FFC8C4C4")
        val alpha = 255 // Fully opaque
        val colorWithAlpha = AndroidColor.argb(alpha, AndroidColor.red(color), AndroidColor.green(color), AndroidColor.blue(color))
        bottomBar.setBackgroundColor(colorWithAlpha)

        val drivingBar = findViewById<LinearLayout>(R.id.bottom_bar)
        drivingBar.visibility = VISIBLE 
    }

    // SAFE WALK: hides safe walk ui
    private fun disableSafeWalkUI(){
        findViewById<ImageView>(R.id.safewalk_walking_logo).visibility = INVISIBLE
        findViewById<View>(R.id.safewalk_bar).visibility = INVISIBLE
        findViewById<TextView>(R.id.safewalk_waiting_text).visibility = INVISIBLE
        findViewById<TextView>(R.id.safewalk_time_remaining).visibility = INVISIBLE
        findViewById<TextView>(R.id.safewalk_eta).visibility = INVISIBLE

    }
    // SAFE WALK: trigger warning dialog (yellow) & UI updates
    override fun onTriggerWarning() {
        triggerWarning()
    }

    // SAFE WALK: coroutine to reset safe walk UI once user has arrived safely
    private val scope = CoroutineScope(Dispatchers.Main)

    // SAFE WALK: reset and display when user has safely walked to their destination
    @OptIn(ExperimentalPreviewMapboxNavigationAPI::class)
    override fun onArrivedSafely() {
        findViewById<Button>(R.id.safewalk_button).visibility = GONE
        if (isSafeWalkEnabled.value == true) {
//              onTriggerWarning() // UNCOMMENT AND COMMENT OUT THE REST OF THE INSIDE OF THE IF STATEMENT TO CHECK FUNCTIONALITY OF TRIGGER WARNING
            findViewById<TextView>(R.id.safewalk_time_remaining).text = "Arrived."
            val safewalkBar = findViewById<View>(R.id.safewalk_bar)
            val color = AndroidColor.parseColor("#539B50")
            val alpha = (255 * 0.7).toInt()
            val colorWithAlpha = AndroidColor.argb(alpha, AndroidColor.red(color), AndroidColor.green(color), AndroidColor.blue(color))
            safewalkBar.setBackgroundColor(colorWithAlpha)
            isSafeWalkEnabled.value = false
            scope.launch {
                delay(3000)
                resetSafeWalkUI()
            }
        }
        mapboxNavigation.mapboxReplayer.stop()
        mapboxNavigation.stopTripSession()
        routeTimer.stopTimer()
        addTimeModel.cancelTimer()
    }
    // SAFE WALK: call phone to alert emergency contact
    override fun onEmergencyContactAlerted() {
        Log.d("MainActivity", "Emergency contact alerted callback received.")
        cancelTimer()
        routeTimer.stopTimer()
        addTimeModel.cancelTimer()
        shouldTriggerWarning = false
        resetSafeWalkUI()
        isSafeWalkEnabled.value = false
    }

    // SAFE WALK: reset UI once Safe Walk is turned off
    private fun resetSafeWalkUI() {
        showSafeWalkYellowState.value = false
        showSafeWalkRedState.value = false
        isTimerVisible = false
        shouldTriggerWarning = false
        findViewById<Button>(R.id.safewalk_button).visibility = INVISIBLE
        disableSafeWalkUI()
    }
    private fun loadSavedContactInfo() {
        val sharedPreferences = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        lifecycleScope.launch {
            val savedPhoneNumber = sharedPreferences.getString(EMERGENCY_PHONE_NUMBER_KEY, "") ?: ""
            val savedEmergencyFirstName = sharedPreferences.getString(EMERGENCY_FIRST_NAME_KEY, "") ?: ""
            val savedEmergencyLastName = sharedPreferences.getString(EMERGENCY_LAST_NAME_KEY, "") ?: ""
            val savedUserFirstName = sharedPreferences.getString(USER_FIRST_NAME_KEY, "") ?: ""
            val savedUserLastName = sharedPreferences.getString(USER_LAST_NAME_KEY, "") ?: ""

            emergencyContactHandler.setEmergencyContactNumber(savedPhoneNumber)
            emergencyContactHandler.setEmergencyContactName("$savedEmergencyFirstName $savedEmergencyLastName")
            emergencyContactHandler.setUserName("$savedUserFirstName $savedUserLastName")

            Log.d("MainActivity", "Loaded Phone: $savedPhoneNumber")
            Log.d("MainActivity", "Loaded Emergency Name: $savedEmergencyFirstName $savedEmergencyLastName")
            Log.d("MainActivity", "Loaded User Name: $savedUserFirstName $savedUserLastName")
        }
    }


    // Function that creates the user reported hazard annotations
    // NOTE: Circle annotations do not hold any text information so we'll have to use a
    // different annotation type to store information
    // The circle annotations are just a placeholder annotation type to ensure that
    // this approach would work for what we are trying to use it for
    // However it can hold JSON data, which we could use instead
    // Then set an onClickListener for this annotation type to display the kind of hazard
    // that the annotation is holding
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

        // Store the found coordinates
        val routesCoordinate = RouteCoordinates(
            routeCoordinates = routesMap
        )

        // Launch the backend safety score calculation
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
        "Moderate" to "#F2CB20",      // Yellow
        "Unsafe" to "#FF9800",        // Orange
        "Very Unsafe" to "#F44336"    // Red
    )

    // function to get the color associated with the safety rating
    private fun getSafetyColor(safetyRating: String): Int {
        val colorHex = safetyColorMap[safetyRating] ?: "#CCCCCC" // Light grey
        return AndroidColor.parseColor(colorHex)
    }

    // function to update the text and color for the route buttons and their safety ratings
    private fun updateRouteButtons() {
        val safeButton = findViewById<Button>(R.id.safeButton)
        val dangerButton = findViewById<Button>(R.id.dangerButton)

        val route1Text = safteyScore?.routeSeverities?.get("route 1")?.safetyRating
            ?: "Unsure"

        val route2Text = safteyScore?.routeSeverities?.get("route 2")?.safetyRating
            ?: "Unsure"

        safeButton.text = route1Text
        dangerButton.text = route2Text

        safeButton.setBackgroundColor(getSafetyColor(route1Text))
        dangerButton.setBackgroundColor(getSafetyColor(route2Text))
    }

    // destroy once route has been completed
    override fun onDestroy() {
        super.onDestroy()
        maneuverApi.cancel()
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        ev?.let { event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                // Dismiss origin search results if visible and tap is outside its bounds
                if (originResultsView.visibility == VISIBLE) {
                    val rect = Rect()
                    originResultsView.getGlobalVisibleRect(rect)
                    if (!rect.contains(event.rawX.toInt(), event.rawY.toInt())) {
                        originResultsView.visibility = GONE
                    }
                }
                // Do the same for destination search results
                if (destResultsView.visibility == VISIBLE) {
                    val rect = Rect()
                    destResultsView.getGlobalVisibleRect(rect)
                    if (!rect.contains(event.rawX.toInt(), event.rawY.toInt())) {
                        destResultsView.visibility = GONE
                    }
                }
            }
        }
        return super.dispatchTouchEvent(ev)
    }

    // Handle user interaction with a place suggestion
    @SuppressLint("RestrictedApi")
    private fun openPlaceCard(suggestion: PlaceAutocompleteSuggestion) {
        ignoreNextQueryUpdate = true

        lifecycleScope.launchWhenStarted {
            // The suggestion the user selected
            placeAutocomplete.select(suggestion).onValue { result ->
                origin = result.coordinate
            }
        }
    }

    @SuppressLint("ServiceCast")
    private fun View.hideKeyboard() {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(windowToken, 0)
    }
}


// Function Used to Create User Reported Events
fun createUserReportedEvent(lat: Float, lon: Float, typeOfEvent: String): Event {
    val event = Event(
        type = typeOfEvent,
        latitude = lat,
        longitude = lon,
        timestamp = Timestamp.now().seconds.toInt() + 1000
    )

    return event
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
// displays the main screen icons and bottom sheet for user reported hazards
fun MainScreen(navController: NavHostController,
               locationProvider: NavigationLocationProvider,
               emergencyContactHandler: EmergencyContactHandler,
               toggleUIButtonsVisibility: (Boolean) -> Unit) {
    // saving the bottom sheet state on whether it's been triggered or not
    val sheetState = rememberModalBottomSheetState()

    // state of whether user reported hazard screen is showing or not, default to hidden
    var showBottomSheet by remember { mutableStateOf(false) }

    // remembers if the current screen is on the MainContent or default search screen
    var currentScreen by remember { mutableStateOf("MainContent") }

    // buttons are circles
    val buttonShape = RoundedCornerShape(20.dp)

    // adding padding to buttons
    val buttonPadding = PaddingValues(4.dp)

    // temporary pop up to show hazard clicked
    val context = LocalContext.current

    // using volkswagen font for buttons
    val buttonTextStyle = TextStyle(
        fontFamily = vwFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 24.sp
    )

    val scope = rememberCoroutineScope()

    Box(Modifier.fillMaxSize()) { // Outer box to hold map and buttons
        when (currentScreen) {
            "MainContent" -> {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .align(Alignment.BottomEnd)
                        .offset(x = ((-8).dp), y= ((-173).dp))
                        .padding(16.dp, 16.dp, 16.dp, 110.dp)
                        .background(Color.Transparent),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {

                    if (isInRoute.value) {
                        ReportMainButton { showBottomSheet = true }
                    }
                    else if (_settingsVisibility.value == true) {
                        SettingsMainButton(navController = navController,
                            toggleUIButtonsVisibility = toggleUIButtonsVisibility)
                        Spacer(Modifier.height(410.dp))
                    }
                }

                // UI for Bottom Sheet
                if (showBottomSheet) {
                    ModalBottomSheet(
                        // when dragged down bottom sheet is hidden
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
                                .background(Color(0xFF001E50).copy(alpha = 0.6f))
                        )
                        Column(
                            Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "What would you like to report?",
                                color = Color(0xFF001E50),
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(20.dp))
                            Button(

                                onClick = {
                                    val passedType = "pothole"
                                    val passedLat =
                                        locationProvider.lastLocation?.latitude?.toFloat()!!
                                    val passedLon =
                                        locationProvider.lastLocation?.longitude?.toFloat()!!
                                    val event =
                                        createUserReportedEvent(passedLat, passedLon, passedType)
                                    Toast.makeText(context, "Pothole clicked!", Toast.LENGTH_SHORT)
                                        .show()

                                    scope.launch {
                                        try {
                                            val result = backendApiInterface.createEvent(event)
                                            Log.i(
                                                "HazardCreation",
                                                "Event created with ID: ${result.id}"
                                            )
                                        } catch (e: Exception) {
                                            Log.i(
                                                "HazardCreation",
                                                "Error creating event: ${e.message}"
                                            )
                                        }
                                    }
                                    showBottomSheet = false
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(
                                        0xFF001E50
                                    )
                                ),
                                shape = buttonShape,
                                contentPadding = buttonPadding, // Apply the padding
                                modifier = Modifier
                                    .width(342.dp)
                                    .height(74.dp),
                            ) {
                                Text("Pothole", style = buttonTextStyle)
                            }
                            Spacer(Modifier.height(46.dp))
                            Button(
                                onClick = {
                                    val passedType = "accident"
                                    val passedLat =
                                        locationProvider.lastLocation?.latitude?.toFloat()!!
                                    val passedLon =
                                        locationProvider.lastLocation?.longitude?.toFloat()!!
                                    val event =
                                        createUserReportedEvent(passedLat, passedLon, passedType)
                                    Toast.makeText(context, "Accident clicked!", Toast.LENGTH_SHORT)
                                        .show()

                                    scope.launch {
                                        try {
                                            val result = backendApiInterface.createEvent(event)
                                            Log.i(
                                                "HazardCreation",
                                                "Event created with ID: ${result.id}"
                                            )
                                        } catch (e: Exception) {
                                            Log.i(
                                                "HazardCreation",
                                                "Error creating event: ${e.message}"
                                            )
                                        }
                                    }
                                    showBottomSheet = false
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(
                                        0xFF001E50
                                    )
                                ),
                                shape = buttonShape,
                                contentPadding = buttonPadding, // Apply the padding
                                modifier = Modifier
                                    .width(342.dp)
                                    .height(74.dp)
                            ) {
                                Text("Accident", style = buttonTextStyle)
                            }
                            Spacer(Modifier.height(46.dp))
                            Button(
                                onClick = {
                                    val passedType = "stopped car"
                                    val passedLat =
                                        locationProvider.lastLocation?.latitude?.toFloat()!!
                                    val passedLon =
                                        locationProvider.lastLocation?.longitude?.toFloat()!!
                                    val event =
                                        createUserReportedEvent(passedLat, passedLon, passedType)

                                    Toast.makeText(
                                        context,
                                        "Stopped Car clicked!",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    scope.launch {
                                        try {
                                            val result = backendApiInterface.createEvent(event)
                                            Log.i(
                                                "HazardCreation",
                                                "Event created with ID: ${result.id}"
                                            )
                                        } catch (e: Exception) {
                                            Log.i(
                                                "HazardCreation",
                                                "Error creating event: ${e.message}"
                                            )
                                        }
                                    }
                                    showBottomSheet = false
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(
                                        0xFF001E50
                                    )
                                ),
                                shape = buttonShape, // Use the custom shape
                                contentPadding = buttonPadding, // Apply the padding
                                modifier = Modifier
                                    .width(342.dp)
                                    .height(74.dp)
                            ) {
                                Text("Stopped Car", style = buttonTextStyle)
                            }
                            Spacer(Modifier.height(46.dp))
                            Button(
                                onClick = {
                                    val passedType = "police"
                                    val passedLat =
                                        locationProvider.lastLocation?.latitude?.toFloat()!!
                                    val passedLon =
                                        locationProvider.lastLocation?.longitude?.toFloat()!!
                                    val event =
                                        createUserReportedEvent(passedLat, passedLon, passedType)

                                    Toast.makeText(context, "Police clicked!", Toast.LENGTH_SHORT)
                                        .show()

                                    scope.launch {
                                        try {
                                            val result = backendApiInterface.createEvent(event)
                                            Log.i(
                                                "HazardCreation",
                                                "Event created with ID: ${result.id}"
                                            )
                                        } catch (e: Exception) {
                                            Log.i(
                                                "HazardCreation",
                                                "Error creating event: ${e.message}"
                                            )
                                        }
                                    }
                                    showBottomSheet = false
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(
                                        0xFF001E50
                                    )
                                ),
                                shape = buttonShape, // Use the custom shape
                                contentPadding = buttonPadding, // Apply the padding
                                modifier = Modifier
                                    .width(342.dp)
                                    .height(74.dp)
                            ) {
                                Text("Police", style = buttonTextStyle)
                            }
                            Spacer(Modifier.height(46.dp))
                            Button(
                                onClick = {
                                    val passedType = "other"
                                    val passedLat =
                                        locationProvider.lastLocation?.latitude?.toFloat()!!
                                    val passedLon =
                                        locationProvider.lastLocation?.longitude?.toFloat()!!
                                    val event =
                                        createUserReportedEvent(passedLat, passedLon, passedType)

                                    Toast.makeText(context, "Other clicked!", Toast.LENGTH_SHORT)
                                        .show()

                                    scope.launch {
                                        try {
                                            val result = backendApiInterface.createEvent(event)
                                            Log.i(
                                                "HazardCreation",
                                                "Event created with ID: ${result.id}"
                                            )
                                        } catch (e: Exception) {
                                            Log.i(
                                                "HazardCreation",
                                                "Error creating event: ${e.message}"
                                            )
                                        }
                                    }
                                    showBottomSheet = false
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(
                                        0xFF001E50
                                    )
                                ),
                                shape = buttonShape, // Use the custom shape
                                contentPadding = buttonPadding, // Apply the padding
                                modifier = Modifier
                                    .width(342.dp)
                                    .height(74.dp)
                            ) {
                                Text("Other", style = buttonTextStyle)
                            }
                            Spacer(Modifier.height(25.dp))
                            Text(
                                "Thank you for helping us keep others safe.",
                                color = Color(0xFF001E50)
                            )
                        }
                    }
                }
            }
            "SettingsScreen" -> {
                SettingsScreen(
                    onNavigateBack = { currentScreen = "MainContent" },
                    emergencyContactHandler = emergencyContactHandler,
                    toggleUIButtonsVisibility = toggleUIButtonsVisibility)
            }
        }
    }
}

// displays the report user hazard button on the screen
@Composable
fun ReportMainButton(onClick: () -> Unit) { // when clicked the bottom sheet with the user reported hazards appear
    IconButton(onClick = onClick, modifier = Modifier.size(48.dp)) {
        Box(Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(Color(0xFFBEC8C4).copy())){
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

// displays the settings button on the main page
@Composable
fun SettingsMainButton(navController: NavHostController, toggleUIButtonsVisibility: (Boolean) -> Unit) {
    val context = LocalContext.current
    // when the settings button is clicked, the setup page is triggered
    IconButton(onClick = { navController.navigate("SettingsScreen")
        toggleUIButtonsVisibility(false)
        setWeatherDataVisibilityForSettings(false)
    }, modifier = Modifier.size(48.dp)) {
        Box(Modifier
            .fillMaxSize()
            .clip(CircleShape)) {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = "Settings",
                modifier = Modifier
                    .size(34.dp)
                    .align(Alignment.Center),
                tint = Color(0, 30, 80)
            )
        }

    }
}

//
//@Composable
//fun WelcomePage(navController: NavController) {
//    val context = LocalContext.current
//    IconButton(onClick = {
//        val intent = Intent(context, WelcomeScreenActivity::class.java)
//        context.startActivity(intent)
//        if(isInRoute.value){
//            toggleIsInRoute()
//        }
//
//    }, modifier = Modifier.size(48.dp)) {
//        Box(Modifier
//            .fillMaxSize()
//            .clip(CircleShape)
//            .background(Color(0xBEC8C4C4).copy(alpha = 0.3f))) {
//            Icon(
//                imageVector = Icons.Filled.Star,
//                contentDescription = "Welcome",
//                modifier = Modifier
//                    .size(34.dp)
//                    .align(Alignment.Center),
//                tint = Color(0, 30, 80)
//            )
//        }
//
//    }
//}
