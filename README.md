# Safe Journey AI 2.0

> **Quick start:** see [docs/QUICK_START.md](docs/QUICK_START.md) for a condensed Backend + Android checklist.

This is the Spring Semester 2025 Team Volkswagen's Capstone Project at Michigan State University

## Description

Safe Journey AI 2.0 is a navigation app that utilizes the Mapbox Navigation API and a custom Machine Learning model that dynamically provides safety ratings for routes to a user's destination. Safe Journey AI 2.0 takes into consideration the general crime statistics in the state of Michigan, social media groups and posts pertaining to oncoming crimes near the user's current location, and the weather conditions at the user's current location.

## Key Features:

- **Dynamic Route Safety Rating**: Each route returned by the Mapbox Navigation API is rated by our machine learning to determine its overall safety.
- **Real-Time Crime**: Safe Journey AI 2.0 utilizes a proof-of-concept AI social media scraper that gathers crime data from social media posts made by Facebook groups belonging to the areas that the user is currently close to in location.
- **Avoidance Waypoints**: Safe Journey AI 2.0 supports an Avoidance Waypoint feature. Avoidance Waypoints are waypoints that the user can place that represent areas that they wish to avoid for whatever reason, even if the area is safe. After the points are placed, the user is rerouted around the avoidance waypoints.
- **Weather Conditions**: Safe Journey AI 2.0 utilizes OpenWeatherAPI to display a custom widget that contains the weather conditions for the user's location so that the user can plan their trips accordingly. The custom weather widget also includes Road Condition Safety which is determined based on Thunderstorms, Rain, Snow, and other hazardous weather conditions.
- **Convenient Amenities Search**: Safe Journey AI 2.0 supports a feature that can find nearby gas stations, EV charging stations, and parking lots for the currently selected route.
- **Safe Walk**: Safe Walk is a feature that tracks the user from the final walk from their car to their destination. Users can register their name and the name and phone number of a desired emergency contact to be alerted in the event that the user does not make it to their final destination.

## Purpose

To work to ensure the safety of drivers throughout their day, both on the road and on the walk to their destination, helping them plan and make informed decisions so that they can be as safe as possible.

**[View App Screenshots](#images)**

# SafeJourneyAI Setup Guide

This guide will walk you through setting up both the frontend (Android app and Android Auto app) and backend components of SafeJourneyAI. The instructions are designed for users with minimal technical experience.

## Table of Contents
1. [Backend Setup](#backend-setup)
2. [Android App Setup](#android-app-setup)
3. [Android Auto App Setup](#android-auto-app-setup)
4. [Running the Application](#running-the-application)
   - [Running the Android App](#running-the-android-app)
   - [Using a Physical Device](#using-a-physical-device)
   - [Switching Between Local and Hosted Backend](#switching-between-local-and-hosted-backend)
5. [Troubleshooting](#troubleshooting)
6. [Hosting the Backend on Render](#hosting-the-backend-on-render)

## Backend Setup

### Python Download

1. **Python 3.11**
   - Install Python 3.11 for your operating system:
     - **Windows**: Download from [Python.org](https://www.python.org/downloads/release/python-3110/) and run the installer
     - **macOS**: Install via Homebrew: `brew install python@3.11`
     - **Linux**: Use your distribution's package manager (e.g., `sudo apt install python3.11`)

### Setting Up the Backend

1. **Extract the provided ZIP file and navigate to the Backend folder OR Clone the repository**

2. **Create a virtual environment**:
   
   **Windows**:
   ```
   py -3.11 -m venv venv
   ```
   
   **macOS/Linux**:
   ```
   python3.11 -m venv venv
   ```

3. **Activate the virtual environment**:
   
   **Windows**:
   ```
   venv\Scripts\activate
   ```
   
   If you encounter permission issues, you might need to change the execution policy:
   ```
   Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope Process
   ```
   
   **macOS/Linux**:
   ```
   source venv/bin/activate
   ```

4. **Create a `.env` file** in the Backend directory with the following variables:

   ```
   OPEN_WEATHER_API_KEY=your_openweather_api_key
   OPEN_WEATHER_API_URL=https://api.openweathermap.org/data/2.5/weather
   PORT=8000
   ```

   Replace `your_openweather_api_key` with an actual OpenWeather API key, which you can obtain from [OpenWeather](https://openweathermap.org/api).

5. **Add Firebase configuration**:
   
   Create a `firebase-service-account.json` file in the `Backend/app/database` folder. You can generate this file from the Firebase Console:
   - Go to Project Settings > Service Accounts
   - Click "Generate new private key"
   - Rename the downloaded file to `firebase-service-account.json`

6. **Install packages**:
   ```
   pip install -r requirements.txt
   ```

7. **Start the backend server**:
   ```
   python -m app.main
   ```

   The server will start on port 8000 by default.

## Android App Setup

### Android Studio Download

1. **Android Studio**
   - Download and install Android Studio from [developer.android.com](https://developer.android.com/studio)

### Setting Up the Android App

1. **Open the AndroidAppFolder/AndroidApp project in Android Studio**

2. **Configure Mapbox Access Token**:
   
   Create a file in `app/src/main/res/values/mapbox_access_token.xml` with the following content:
   ```xml
   <?xml version="1.0" encoding="utf-8"?>
   <resources>
       <string name="mapbox_access_token">YOUR_MAPBOX_ACCESS_TOKEN</string>
       <string name="openweather_api_key">YOUR_OPENWEATHER_API_KEY</string>
   </resources>
   ```
   
   Replace `YOUR_MAPBOX_ACCESS_TOKEN` with a token from your Mapbox account and `YOUR_OPENWEATHER_API_KEY` with the same OpenWeather API key used in the backend.

3. **Add Firebase Configuration**:
   
   - Download the `google-services.json` file from your Firebase project console
   - Place it in the `app` directory of your Android project

4. **Configure Backend URL**:
   
   In the file `app/src/main/java/com/volkswagen/androidfrontend/utils/KtorClient.kt`, you'll find:
   
   ```kotlin
   //private const val BASE_URL = "http://10.0.2.2:8000/api"
   private const val BASE_URL = "https://androidbackendapis.onrender.com/api"
   ```
   
   - When using the **hosted backend**, leave the second line uncommented
   - When running the backend **locally** on your machine, comment out the second line and uncomment the first line:
   
   ```kotlin
   private const val BASE_URL = "http://10.0.2.2:8000/api"
   //private const val BASE_URL = "https://androidbackendapis.onrender.com/api"
   ```
   
   Note: `10.0.2.2` is a special IP that Android emulators use to connect to the host machine's localhost.

## Android Auto App Setup

The setup for the Android Auto app is similar to the Android app:

1. **Open the AndroidAutoAppFolder/AndroidAutoApp project in Android Studio**

2. **Configure Mapbox Access Token**:
   
   Create a file in `app/src/main/res/values/mapbox_access_token.xml` with the same content as for the Android app.

3. **Add Firebase Configuration**:
   
   - Place the same `google-services.json` file in the `app` directory of your Android Auto project

4. **Configure Backend URL** in the KtorClient.kt file as described in the Android App section.

## Running the Application

### Running the Android App

1. **Set up an Android Emulator**:
   - In Android Studio, go to Tools > Device Manager
   - Click "Create Device" and follow the instructions to create a new virtual device
   - Choose a device with Google Play Services, Specifically the Google pixel 7 
   - Select a system image (Android version) and complete the setup

2. **Run the app**:
   - Click the "Run" button (green triangle) in Android Studio
   - Select the emulator you created
   - Wait for the app to build and launch on the emulator

### Using a Physical Device

If you want to test the app on a physical Android device instead of an emulator:

1. **Enable Developer options** on your Android device:
   - Go to Settings > About phone
   - Tap "Build number" seven times to enable Developer options
   - Go back to Settings, you should now see "Developer options"
   - Enable "USB debugging" in Developer options

2. **Connect your device** to your computer with a USB cable

3. **Configure Backend URL**:
   - When using a physical device, you MUST use the hosted backend URL in KtorClient.kt:
   ```kotlin
   private const val BASE_URL = "https://androidbackendapis.onrender.com/api"
   // private const val BASE_URL = "http://10.0.2.2:8000/api"
   ```
   - The local backend URL (10.0.2.2) only works with emulators
   - If the provided hosted URL is no longer active, refer to the [Hosting the Backend on Render](#hosting-the-backend-on-render) section to create your own hosted backend

4. **Run the app**:
   - Click the "Run" button in Android Studio
   - Select your physical device from the list
   - Wait for the app to build and install on your device

### Switching Between Local and Hosted Backend

To switch between using the local backend and the hosted backend:

1. Edit the KtorClient.kt file as described above
2. Rebuild and run the app

## Troubleshooting

### Virtual Environment Issues (Windows)

If you encounter permission errors when activating the virtual environment on Windows:
```
Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope Process
```

Then try activating the environment again.

### Python Command Not Found

If your system doesn't recognize the python command:
- **Windows**: Try using `py` or `python` instead of `python3.11`
- **macOS/Linux**: Try using `python3` instead of `python3.11`

### Android Studio Build Errors

If you encounter build errors:
1. Go to File > Sync Project with Gradle Files

### Connection Issues to Backend

If the app cannot connect to your local backend:
1. Make sure the backend is running (`python -m app.main`)
2. Verify that you've configured the correct URL in KtorClient.kt
3. Check that your firewall isn't blocking the connection 

## Hosting the Backend on Render

While running the backend locally is great for development, you may want to host it online for continuous availability. This section guides you through setting up a GitHub repository and deploying your backend to Render.com.

### Creating a GitHub Repository

1. **Create a GitHub Account**:
   - If you don't have one already, sign up at [GitHub](https://github.com/)

2. **Create a New Repository**:
   - Click the "+" icon in the top-right corner of GitHub and select "New repository"
   - Name your repository (e.g., "SafeJourneyAI-Backend")
   - Choose "Private" if you want to keep your code private
   - Click "Create repository"

3. **Push Your Backend Code to GitHub**:
   
   First, initialize a Git repository in your Backend folder:
   ```
   cd Backend
   git init
   git add .
   git commit -m "Initial commit"
   ```
   
   Then, connect to your GitHub repository and push the code:
   ```
   git remote add origin https://github.com/YOUR_USERNAME/YOUR_REPO_NAME.git
   git branch -M main
   git push -u origin main
   ```
   
   Replace `YOUR_USERNAME` and `YOUR_REPO_NAME` with your GitHub username and repository name.

### Deploying to Render.com

1. **Create a Render Account**:
   - Sign up at [Render](https://render.com/) (you can sign up with your GitHub account for easier integration)

2. **Create a New Web Service**:
   - From your Render dashboard, click "New" and select "Web Service"
   - Connect your GitHub repository (you'll need to authorize Render to access your GitHub)
   - Select the repository you created for your backend

3. **Configure Your Service**:
   - **Name**: Choose a name for your service (e.g., "safejourneyai-backend")
   - **Runtime**: Select "Python 3"
   - **Build Command**: `pip install -r requirements.txt`
   - **Start Command**: `python -m app.main`
   - **Plan**: Choose the "Free" plan for development (or an appropriate paid plan for production)

4. **Set Environment Variables**:
   - Scroll down to the "Environment" section
   - Click "Add Environment Variable" for each of these:
     - Key: `OPEN_WEATHER_API_KEY`, Value: your OpenWeather API key
     - Key: `OPEN_WEATHER_API_URL`, Value: `https://api.openweathermap.org/data/2.5/weather`
     - Key: `PORT`, Value: `10000` (Render will use this port internally)

5. **Add Secret Files**:
   - In the same "Environment" section, find "Secret Files"
   - Click "Add Secret File"
   - **Filename**: `app/database/firebase-service-account.json`
   - **File Contents**: Paste the entire contents of your Firebase service account JSON file
   - Click "Save"

6. **Deploy Your Service**:
   - Click "Create Web Service"
   - Render will start building and deploying your service (this may take a few minutes)
   - Once complete, you'll see a URL for your service (e.g., `https://safejourneyai-backend.onrender.com`)

7. **Update Your Android App**:
   - To use your hosted backend, update the `KtorClient.kt` file in your Android app:
   ```kotlin
   private const val BASE_URL = "https://YOUR_RENDER_URL.onrender.com/api"
   // private const val BASE_URL = "http://10.0.2.2:8000/api"
   ```
   
   Replace `YOUR_RENDER_URL` with your actual Render service name.

### Monitoring Your Render Service

- You can monitor logs, CPU usage, and memory from your Render dashboard
- If you need to make changes to your backend:
  1. Push the changes to your GitHub repository
  2. Render will automatically detect the changes and deploy them
  3. You can monitor the deployment progress in the "Events" tab of your service

### Troubleshooting Render Deployment

- **Build Failures**: Check the build logs for errors (usually missing dependencies)
- **Runtime Errors**: Check the service logs for application errors
- **Timeouts**: Free tier services may sleep after periods of inactivity. The first request after inactivity might take longer.

## Images

### Routes Screen
<img src="RoutesScreenShot.png" width="400" height="250" alt="Routes Screen">

### Crime Notification
<img src="CrimeNotificationScreenShot.png" width="400" height="250" alt="Crime Notification">

### Safe Walk Feature
<img src="SafeWalkScreenShot.png" width="400" height="250" alt="Safe Walk Feature">

### Android Auto Navigation
<img src="AndroidAutoRouteScreenShot.png" alt="Android Auto Navigation">