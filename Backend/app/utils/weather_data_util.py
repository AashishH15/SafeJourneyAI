from dotenv import load_dotenv
import logging
import requests
import os

load_dotenv()

logger = logging.getLogger(__name__)


# This does not have the typing that the others have since this is not a public route and called by others
async def fetch_weather_data(lat, lon):
    try:
        base_url = os.getenv("OPEN_WEATHER_API_URL")
        full_url = f"{base_url}?lat={lat}&lon={lon}&appid={os.getenv('OPEN_WEATHER_API_KEY')}&units=imperial"

        logger.info(f"Fetching data from {base_url}")
        response = requests.get(full_url)
        logger.info(
            f"The api url {base_url} response data was received with status code {response.status_code}"
        )

        if response.status_code == 200:
            weather_data = response.json()

            weather_details = {
                "temperature": weather_data["main"]["temp"],
                "humidity": weather_data["main"]["humidity"],
                "clouds": weather_data["clouds"]["all"],
                "visibility": weather_data.get("visibility", None),
                "wind_speed": weather_data["wind"]["speed"],
                "weather_ids": weather_id,
            }
            
            # Calculate drivability rating and add it to the returned data
            drivability_rating = determine_drivability_rating(weather_details)
            weather_details["drivability_rating"] = drivability_rating
            
            return weather_details
        else:
            logger.error(
                f"Could not fetch weather data there was no error however we did have a bad status code: {response.status_code}"
            )
            return None

    except Exception as ex:
        logger.error(f"Error when trying to fetch some of the weather data: {str(ex)}")
        return None


# The whole purpose of this function is to give a rating based on like various factors
# https://openweathermap.org/weather-conditions
def determine_drivability_rating(weather_data):
    weather_id = weather_data["weather_ids"]
    visibility = weather_data.get("visibility", 10000)
    wind_speed = weather_data["wind_speed"]

    if (
            # Thunderstorms
            (weather_id >= 200 and weather_id < 300) or
            # Heavy rain
            (weather_id in [502, 503, 504, 522, 531]) or
            # Heavy snow
            (weather_id in [602, 622, 611, 612, 613]) or
            # Freezing rain
            (weather_id == 511) or
            # Dense fog, dust, sand, tornado, etc.
            (weather_id in [741, 751, 761, 762, 771, 781]) or
            # Very low visibility
            (visibility < 1000) or
            # High winds
            (wind_speed > 20)
    ):
        logger.info(f"Weather ID {weather_id} classified as DANGEROUS")
        return "dangerous"

    elif (
            # Light/moderate rain
            (weather_id in [500, 501, 520, 521]) or
            # Drizzle
            (weather_id >= 300 and weather_id < 400) or
            # Light/moderate snow
            (weather_id in [600, 601, 620, 621]) or
            # Mist, light fog
            (weather_id in [701, 721]) or
            # Reduced visibility
            (1000 <= visibility < 5000) or
            # Moderate winds
            (10 <= wind_speed <= 20)
    ):
        logger.info(f"Weather ID {weather_id} classified as CAUTION")
        return "caution"

    else:
        logger.info(f"Weather ID {weather_id} classified as SAFE")
        return "safe"