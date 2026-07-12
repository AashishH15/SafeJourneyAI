# SafeJourneyAI quick start

Condensed setup for the MSU Volkswagen capstone stack: **Flask backend** + **Android app** + optional **Android Auto**.

## Prerequisites

- Python 3.11+
- Android Studio (latest stable)
- Mapbox account + downloads token
- OpenWeather API key
- Firebase project (Auth + Firestore)

## Backend (5 steps)

1. `cd Backend` and create a venv (`python -m venv venv`).
2. Activate venv and `pip install -r requirements.txt`.
3. Create `Backend/.env` with `OPEN_WEATHER_API_KEY`, `OPEN_WEATHER_API_URL`, `PORT=8000`.
4. Add `Backend/app/database/firebase-service-account.json` from Firebase Console.
5. Run `python -m app.main` — API on `http://localhost:8000`.

## Android app (4 steps)

1. Open `AndroidAppFolder/AndroidApp` in Android Studio.
2. Set `MAPBOX_DOWNLOADS_TOKEN` in `gradle.properties`.
3. Add `app/src/main/res/values/mapbox_access_token.xml` with Mapbox + OpenWeather keys.
4. Place `google-services.json` in `app/`.

### Emulator vs hosted backend

In `KtorClient.kt`:

- **Local backend:** `http://10.0.2.2:8000/api` (emulator → host machine)
- **Hosted:** `https://androidbackendapis.onrender.com/api` (default in repo)

## Android Auto

Open `AndroidAutoAppFolder/AndroidAutoApp` and repeat Mapbox + Firebase steps.

## Troubleshooting

| Problem | Fix |
|---------|-----|
| Gradle Mapbox download fails | Set `MAPBOX_DOWNLOADS_TOKEN` in `gradle.properties` |
| App cannot reach API | Match `BASE_URL` in `KtorClient.kt` to where backend runs |
| Weather widget empty | Verify `OPEN_WEATHER_API_KEY` in backend `.env` and Android XML |
| Firebase auth errors | Confirm `google-services.json` matches your Firebase project |

Full detail: [README.md](../README.md)
