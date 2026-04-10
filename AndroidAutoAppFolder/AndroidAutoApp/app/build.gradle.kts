plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("com.google.gms.google-services")
    id("org.jetbrains.kotlin.plugin.serialization")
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
    implementation("com.mapbox.maps:android:11.9.1")
    implementation("com.mapbox.extension:maps-compose:11.9.1")
    implementation("com.mapbox.mapboxsdk:mapbox-sdk-services:7.3.1")

    implementation("com.mapbox.navigationcore:navigation:3.7.0-rc.1")
    implementation("com.mapbox.navigationcore:copilot:3.7.0-rc.1")
    implementation("com.mapbox.navigationcore:ui-maps:3.7.0-rc.1")
    implementation("com.mapbox.navigationcore:voice:3.7.0-rc.1")
    implementation("com.mapbox.navigationcore:tripdata:3.7.0-rc.1")
    implementation("com.mapbox.navigationcore:android:3.7.0-rc.1")
    implementation("com.mapbox.search:mapbox-search-android-ui:2.7.0")
    implementation("com.mapbox.search:discover:2.7.0")
    implementation("com.mapbox.navigationcore:ui-components:3.7.0-rc.1")

    implementation("com.google.firebase:firebase-firestore:24.10.2")

    implementation("io.ktor:ktor-client-android:2.3.7")
    implementation("io.ktor:ktor-client-content-negotiation:2.3.7" )
    implementation("io.ktor:ktor-serialization-kotlinx-json:2.3.7")

    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0")

    implementation("androidx.constraintlayout:constraintlayout:2.1.4")


    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.play.services.location)
    implementation(libs.androidx.appcompat)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}