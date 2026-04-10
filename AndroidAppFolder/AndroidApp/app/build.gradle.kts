plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("com.google.gms.google-services")
    kotlin("plugin.serialization") version "1.9.22" // Use the appropriate version
}

android {
    namespace = "com.volkswagen.androidfrontend"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.volkswagen.androidfrontend"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    configurations.all {
        exclude(group = "com.intellij", module = "annotations")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(libs.autofill)
    implementation(libs.discover)
    implementation(libs.place.autocomplete)
    implementation(libs.offline)
    implementation(libs.mapbox.search.android)
    implementation(libs.mapbox.search.android.ui)
    implementation(libs.androidx.media3.common.ktx)

    val nav_version = "2.8.6"

    implementation(libs.android)
    implementation(libs.maps.compose)
    implementation(libs.mapbox.sdk.services)

    implementation(libs.firebase.firestore)

    implementation(libs.ktor.client.android)
    implementation(libs.ktor.client.content.negotiation )
    implementation(libs.ktor.serialization.kotlinx.json)

    implementation(libs.kotlinx.serialization.json)

    implementation(libs.navigation)
    implementation(libs.copilot)
    implementation(libs.ui.maps)
    implementation(libs.voice)
    implementation(libs.tripdata)
    implementation(libs.navigationcore.android)
    implementation(libs.ui.components)

    implementation(libs.androidx.navigation.compose)
    implementation(libs.icons.lucide)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)



    implementation("com.mapbox.maps:android:11.9.1")
    implementation("com.mapbox.extension:maps-compose:11.9.1")
    implementation("com.composables:icons-lucide:1.0.0")
    implementation("androidx.compose.material:material-icons-extended") // For Material Icons Extended
    implementation("com.mapbox.mapboxsdk:mapbox-sdk-services:7.3.1")

    implementation("com.mapbox.navigationcore:navigation:3.7.0-rc.1")
    implementation("com.mapbox.navigationcore:copilot:3.7.0-rc.1")
    implementation("com.mapbox.navigationcore:ui-maps:3.7.0-rc.1")
    implementation("com.mapbox.navigationcore:voice:3.7.0-rc.1")
    implementation("com.mapbox.navigationcore:tripdata:3.7.0-rc.1")
    implementation("com.mapbox.navigationcore:android:3.7.0-rc.1")
    implementation("com.mapbox.navigationcore:ui-components:3.7.0-rc.1")
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
//    implementation(libs.androidx.appcompat)
//    implementation(libs.material)
    implementation(libs.play.services.location)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}