"""
This script processes crime, traffic, and weather data to create machine learning models for predicting danger severity.
It includes city-specific models for crime severity and a weather severity model based on various conditions.
"""

import pandas as pd
import numpy as np
from sklearn.ensemble import RandomForestRegressor
from sklearn.tree import DecisionTreeRegressor
from sklearn.neighbors import KNeighborsRegressor
from sklearn.model_selection import train_test_split
import os
import ast

# Load datasets
df_detroit = pd.read_csv(
    os.path.join(os.path.dirname(__file__), "../data/RMS_Crime_Incidents_detroit.csv"),
    low_memory=False,
)
df_ann_arbor = pd.read_csv(
    os.path.join(os.path.dirname(__file__), "../data/Crime_Ann_Arbor.csv")
)
df_east_lansing = pd.read_csv(
    os.path.join(os.path.dirname(__file__), "../data/el_crime_coordinate.csv")
)

# Standardize column names
df_detroit.rename(
    columns={
        "latitude": "Latitude",
        "longitude": "Longitude",
        "Crime_Severity_Percentage": "Crime_Severity",
    },
    inplace=True,
)
df_ann_arbor.rename(
    columns={
        "POINT_X": "Latitude",
        "POINT_Y": "Longitude",
        "CRIME_SEVERITY": "Crime_Severity",
    },
    inplace=True,
)
df_east_lansing.rename(
    columns={"Crime_Severity_Percentage": "Crime_Severity"}, inplace=True
)


# Traffic data with AADT and annual growth rates for each city
traffic_data = {
    "Detroit": {
        "AADT": [80693, 78953, 78873, 69223, 8105],
        "Annual_Growth": [2, 0, 14, -15, -12],
        "Population": 620376,
    },
    "Ann Arbor": {
        "AADT": [25552, 24904, 24536, 20917, 26179],
        "Annual_Growth": [3, 1, 17, -20, -1],
        "Population": 119875,
    },
    "East Lansing": {
        "AADT": [27194, 26505, 26113, 22946, 28719],
        "Annual_Growth": [3, 2, 14, -20, 0],
        "Population": 47340,
    },
}

# Calculate weighted average AADT based on growth for each city
for city, data in traffic_data.items():
    aadt_values = np.array(data["AADT"])
    growth_rates = np.array(data["Annual_Growth"])

    weighted_aadt = np.average(aadt_values, weights=(1 + growth_rates / 100))
    traffic_data[city]["Weighted_AADT"] = weighted_aadt

# Add city data to each dataset
city_datasets = []
for city, data in traffic_data.items():
    city_data_df = None
    if city == "Detroit":
        city_data_df = df_detroit
    elif city == "Ann Arbor":
        city_data_df = df_ann_arbor
    elif city == "East Lansing":
        city_data_df = df_east_lansing

    if city_data_df is not None:
        city_data_df["Population"] = data["Population"]
        city_data_df["Weighted_AADT"] = data["Weighted_AADT"]
        city_data_df["Annual_Growth"] = data["Annual_Growth"][
            0
        ]  # Set current growth for 2023
        city_data_df["City"] = city
        city_datasets.append(city_data_df)

# Concatenate datasets
df_combined = pd.concat(city_datasets, ignore_index=True)

# Ensure latitude and longitude are numeric and drop rows with NaN coordinates
df_combined["Latitude"] = pd.to_numeric(df_combined["Latitude"], errors="coerce")
df_combined["Longitude"] = pd.to_numeric(df_combined["Longitude"], errors="coerce")
df_combined.dropna(subset=["Latitude", "Longitude", "Crime_Severity"], inplace=True)

# Convert the Crime_Severity column to numeric, forcing any non-numeric values to NaN
df_combined["Crime_Severity"] = pd.to_numeric(
    df_combined["Crime_Severity"], errors="coerce"
)

# Scale Population and Weighted AADT for normalization at the city level
df_combined["Scaled_Population"] = (
    df_combined["Population"] - df_combined["Population"].mean()
) / df_combined["Population"].std()
df_combined["Scaled_Weighted_AADT"] = (
    df_combined["Weighted_AADT"] - df_combined["Weighted_AADT"].mean()
) / df_combined["Weighted_AADT"].std()
df_combined["Scaled_Annual_Growth"] = (
    df_combined["Annual_Growth"] - df_combined["Annual_Growth"].mean()
) / df_combined["Annual_Growth"].std()


def initialize_city_models(df_combined):
    """
    Initialize and train city-specific machine learning models based on input data.

    This function creates and trains regression models for predicting crime severity
    in different cities using city-specific features and regression algorithms. It
    splits the data for each city into training and testing sets, selects a model
    tailored to the city, and trains the model on the training data.

    Args:
        df_combined (pd.DataFrame): A pandas DataFrame containing combined data for
                                    all cities. It must include the following columns:
                                    'City', 'Latitude', 'Longitude', 'Scaled_Population',
                                    'Scaled_Weighted_AADT', 'Scaled_Annual_Growth', and
                                    'Crime_Severity'.

    Returns:
        dict: A dictionary where the keys are city names (str) and the values are the
              trained regression models (sklearn model objects) for each city.

    Models used:
        - 'Detroit': KNeighborsRegressor with 5 neighbors.
        - 'Ann Arbor': RandomForestRegressor with 100 estimators and max depth of 5.
        - 'East Lansing': DecisionTreeRegressor with max depth of 5.
    """

    # Dictionary to store trained models for each city
    city_models = {}

    for city in df_combined["City"].unique():
        city_data = df_combined[df_combined["City"] == city]

        X_city = city_data[
            [
                "Latitude",
                "Longitude",
                "Scaled_Population",
                "Scaled_Weighted_AADT",
                "Scaled_Annual_Growth",
            ]
        ]
        y_city = city_data["Crime_Severity"]

        X_city_train, X_city_test, y_city_train, y_city_test = train_test_split(
            X_city, y_city, test_size=0.2, random_state=42
        )

        # Select a model based on the city
        if city == "Detroit":
            city_model = KNeighborsRegressor(n_neighbors=5)
        elif city == "Ann Arbor":
            city_model = RandomForestRegressor(
                n_estimators=100, max_depth=5, random_state=42
            )
        elif city == "East Lansing":
            city_model = DecisionTreeRegressor(max_depth=5, random_state=42)

        # Train and store the model
        city_model.fit(X_city_train, y_city_train)
        city_models[city] = city_model

    return city_models


# Define severity levels for various crash types and weather conditions
severity = {1: 1.25, 2: 1.5, 3: 1.75, 4: 2.0}

weather_id_severity = {
    800: 0.0,
    801: 0.05,
    802: 0.05,
    803: 0.05,
    804: 0.09,
    200: 0.55,
    201: 0.6,
    202: 0.65,
    210: 0.55,
    211: 0.6,
    212: 0.65,
    221: 0.65,
    230: 0.5,
    231: 0.55,
    232: 0.6,
    600: 0.5,
    601: 0.6,
    602: 0.7,
    611: 0.7,
    612: 0.6,
    613: 0.7,
    615: 0.35,
    616: 0.5,
    620: 0.4,
    621: 0.5,
    622: 0.7,
    701: 0.4,
    711: 0.4,
    721: 0.25,
    731: 0.3,
    741: 0.5,
    751: 0.3,
    761: 0.5,
    762: 1.0,
    771: 1.0,
    781: 1.0,
    500: 0.3,
    501: 0.3,
    502: 0.4,
    503: 0.45,
    504: 0.5,
    511: 0.55,
    520: 0.3,
    521: 0.3,
    522: 0.35,
    531: 0.4,
    300: 0.2,
    301: 0.2,
    302: 0.2,
    310: 0.2,
    311: 0.2,
    312: 0.2,
    313: 0.2,
    314: 0.2,
    321: 0.2,
}

# Load and prepare the weather dataset
weather_data_df = pd.read_csv(
    os.path.join(os.path.dirname(__file__), "../data/processedtestdata.csv")
)

weather_data_df.rename(columns={"lat": "Latitude", "lon": "Longitude"}, inplace=True)


# Function to calculate weather severity based on weather_id
def assign_weather_severity(row):
    """
    Calculate the weather severity score for a given row in the weather dataset.

    This function evaluates the severity of weather conditions by analyzing multiple
    weather conditions (represented as IDs) and their associated severity levels. The final
    weather severity is calculated using predefined severity mappings and scaling weights.

    Args:
        row (pd.Series): A row from the weather dataset. Must contain the following columns:
                         - "weather_ids" (str): A string representation of a list of weather condition IDs.
                         - "severity" (str): A string key corresponding to a predefined severity weight.

    Returns:
        float: The calculated weather severity score for the given row.

    Models used:
        - DecisionTreeRegressor: Used for training a regression model to predict the severity of weather conditions
          based on features such as temperature, humidity, and visibility.
    """

    # Convert string representation of weather_id list to an actual list
    weather_ids = ast.literal_eval(row["weather_ids"])

    # Calculate the max severity among the weather conditions
    max_severity = max(
        weather_id_severity.get(int(weather_id), 0.1) for weather_id in weather_ids
    )
    return severity[row["severity"]] * max_severity * 100


# Add calculated Weather_Severity column
weather_data_df["Weather_Severity"] = weather_data_df.apply(
    assign_weather_severity, axis=1
)
# Features and target variable for model training
features = [
    "Latitude",
    "Longitude",
    "temperature",
    "humidity",
    "clouds",
    "visibility",
    "wind_speed",
]
X = weather_data_df[features]
y = weather_data_df["Weather_Severity"]

# Split the data into training and testing sets
X_train, X_test, y_train, y_test = train_test_split(
    X, y, test_size=0.2, random_state=42
)

# Train the Decision Tree Regressor model
weather_model = DecisionTreeRegressor(max_depth=5, random_state=42)
weather_model.fit(X_train, y_train)


# Function to predict weather severity
def get_weather_severity(
    lat, lon, temperature, humidity, clouds, visibility, wind_speed, weather_ids
):
    """
    Predict the weather severity score for a specific location and weather conditions.

    This function uses a trained DecisionTreeRegressor model to predict the severity
    of weather conditions based on input features such as location, temperature, and
    other weather parameters.

    Args:
        lat (float): Latitude of the location.
        lon (float): Longitude of the location.
        temperature (float): Temperature at the location (in degrees Celsius).
        humidity (float): Humidity level (as a percentage).
        clouds (float): Cloud coverage (as a percentage).
        visibility (float): Visibility level (in meters).
        wind_speed (float): Wind speed (in meters per second).
        weather_ids (list): List of weather condition IDs associated with the location (not used directly in this function).

    Returns:
        float: Predicted weather severity score for the given inputs.

    Model used:
        - DecisionTreeRegressor: A regression model trained on historical weather data
          to predict severity scores based on key weather features.
    """

    # Create a DataFrame for prediction
    weather_input = pd.DataFrame(
        {
            "Latitude": [lat],
            "Longitude": [lon],
            "temperature": [temperature],
            "humidity": [humidity],
            "clouds": [clouds],
            "visibility": [visibility],
            "wind_speed": [wind_speed],
        }
    )

    # Get weather severity prediction
    severity_prediction = weather_model.predict(weather_input)
    return severity_prediction[0]


# Calculate overall danger severity based on crime and weather severity levels
def calculate_danger_severity(crime_severity, weather_severity):
    """
    Calculate the overall danger severity by combining crime severity and weather severity.

    This function adjusts the input `crime_severity` based on the range of the input
    `weather_severity` and computes the total danger severity. The adjustment is based
    on predefined thresholds for `weather_severity`.

    Args:
        crime_severity (float): The crime severity score, typically predicted by a machine
                                learning model or derived from crime data.
        weather_severity (float): The weather severity score, predicted by a machine learning
                                  model or calculated based on weather conditions.

    Returns:
        float: The total danger severity score, combining both crime and weather factors.
               If an error occurs during calculation, the function returns `None`.

    Exceptions:
        If an error occurs during calculation, the function prints an error message
        and returns `None`.
    """

    try:
        # Define severity adjustment based on weather severity range
        if 0 <= weather_severity <= 50:
            additional_severity = 0
        elif 51 <= weather_severity <= 60:
            additional_severity = 5
        elif 61 <= weather_severity <= 70:
            additional_severity = 10
        elif 71 <= weather_severity <= 80:
            additional_severity = 15
        elif 81 <= weather_severity <= 90:
            additional_severity = 20
        elif 91 <= weather_severity <= 100:
            additional_severity = 25
        else:
            # Handle unexpected values for weather severity
            print("Warning: Weather severity is out of expected range (0-100).")
            additional_severity = 0

        # Calculate final danger severity by adding crime severity and weather adjustment
        danger_severity = crime_severity + additional_severity
        return danger_severity

    except Exception as e:
        print("Error in calculating danger severity:", e)
        return None


city_models = initialize_city_models(df_combined)


# Define city-specific box functions
def get_detroit_box_coordinates(center_lat, center_long, offset=0.001):
    """
    Calculate the bounding box coordinates for a region in Detroit.

    This function determines the latitude and longitude range for a bounding box
    centered at the specified location with a given offset. The bounding box is
    useful for defining a specific area of interest within Detroit for geographical
    analysis.

    Args:
        center_lat (float): Latitude of the center point of the bounding box.
        center_long (float): Longitude of the center point of the bounding box.
        offset (float, optional): Distance (in degrees) from the center to the
                                  edges of the bounding box. Default is 0.001.

    Returns:
        tuple: A tuple containing four floats representing:
               - min_lat (float): Minimum latitude.
               - max_lat (float): Maximum latitude.
               - min_long (float): Minimum longitude.
               - max_long (float): Maximum longitude.
    """

    min_lat = center_lat - offset
    max_lat = center_lat + offset
    min_long = center_long - offset
    max_long = center_long + offset
    return min_lat, max_lat, min_long, max_long


def get_ann_arbor_box_coordinates(center_lat, center_long, offset=0.0025):
    """
    Calculate the bounding box coordinates for a region in Ann Arbor.

    This function determines the latitude and longitude range for a bounding box
    centered at the specified location with a given offset. The bounding box is
    useful for defining a specific area of interest within Ann Arbor for geographical
    analysis.

    Args:
        center_lat (float): Latitude of the center point of the bounding box.
        center_long (float): Longitude of the center point of the bounding box.
        offset (float, optional): Distance (in degrees) from the center to the
                                  edges of the bounding box. Default is 0.0025.

    Returns:
        tuple: A tuple containing four floats representing:
               - min_lat (float): Minimum latitude.
               - max_lat (float): Maximum latitude.
               - min_long (float): Minimum longitude.
               - max_long (float): Maximum longitude.
    """

    min_lat = center_lat - offset
    max_lat = center_lat + offset
    min_long = center_long - offset
    max_long = center_long + offset
    return min_lat, max_lat, min_long, max_long


def get_east_lansing_box_coordinates(center_lat, center_long, offset=0.005):
    """
    Calculate the bounding box coordinates for a region in East Lansing.

    This function determines the latitude and longitude range for a bounding box
    centered at the specified location with a given offset. The bounding box is
    useful for defining a specific area of interest within East Lansing for
    geographical analysis.

    Args:
        center_lat (float): Latitude of the center point of the bounding box.
        center_long (float): Longitude of the center point of the bounding box.
        offset (float, optional): Distance (in degrees) from the center to the
                                  edges of the bounding box. Default is 0.005.

    Returns:
        tuple: A tuple containing four floats representing:
               - min_lat (float): Minimum latitude.
               - max_lat (float): Maximum latitude.
               - min_long (float): Minimum longitude.
               - max_long (float): Maximum longitude.
    """

    min_lat = center_lat - offset
    max_lat = center_lat + offset
    min_long = center_long - offset
    max_long = center_long + offset
    return min_lat, max_lat, min_long, max_long


# Identify the city based on coordinates
def identify_city(lat, long):
    """
    Identify the city based on the provided latitude and longitude coordinates.

    This function determines which city (Detroit, Ann Arbor, or East Lansing) a given
    set of geographic coordinates belongs to by checking if the coordinates fall
    within the bounding box of the city-specific dataframes. If the coordinates do
    not match any city's bounding box, the function returns `None`.

    Args:
        lat (float): The latitude of the location to identify.
        long (float): The longitude of the location to identify.

    Returns:
        str or None:
            - 'Detroit' if the coordinates are within the bounds of Detroit.
            - 'Ann Arbor' if the coordinates are within the bounds of Ann Arbor.
            - 'East Lansing' if the coordinates are within the bounds of East Lansing.
            - None if the coordinates do not match any of the cities.
    """

    if (
        df_detroit["Latitude"].min() <= lat <= df_detroit["Latitude"].max()
        and df_detroit["Longitude"].min() <= long <= df_detroit["Longitude"].max()
    ):
        return "Detroit"
    elif (
        df_ann_arbor["Latitude"].min() <= lat <= df_ann_arbor["Latitude"].max()
        and df_ann_arbor["Longitude"].min() <= long <= df_ann_arbor["Longitude"].max()
    ):
        return "Ann Arbor"
    elif (
        df_east_lansing["Latitude"].min() <= lat <= df_east_lansing["Latitude"].max()
        and df_east_lansing["Longitude"].min()
        <= long
        <= df_east_lansing["Longitude"].max()
    ):
        return "East Lansing"
    else:
        return None


# Prediction function tailored to each city's crime scaling
def calculate_crime_in_box(
    center_lat,
    center_long,
    temperature,
    humidity,
    clouds,
    visibility,
    wind_speed,
    weather_ids,
):
    """
    Calculate the severity of crime and danger within a specified bounding box for a given city.

    This function identifies the city corresponding to the input coordinates, determines the bounding
    box for the area, and calculates the average crime severity based on historical crime data and
    weather conditions. If no crimes are found or the city is not supported, it returns appropriate
    messages and results.

    Args:
        center_lat (float): Latitude of the central point for the bounding box.
        center_long (float): Longitude of the central point for the bounding box.
        temperature (float): Current temperature at the specified location (in degrees Celsius).
        humidity (float): Current humidity percentage at the location.
        clouds (float): Cloud coverage percentage at the location.
        visibility (float): Visibility at the location (in meters).
        wind_speed (float): Wind speed at the location (in meters/second).
        weather_ids (int): Weather condition ID (from OpenWeatherMap or a similar system).

    Returns:
        dict: A dictionary containing:
            - 'box': Tuple with bounding box coordinates `(min_lat, max_lat, min_long, max_long)`.
            - 'severity': Combined danger severity score (float) or `None` if no crimes are found
                          or calculation fails.
    """

    city = identify_city(center_lat, center_long)
    if not city:
        print("Coordinates do not match any supported city.")
        return (None, None), None

    # Define city-specific bounding box and scaling thresholds
    if city == "Detroit":
        min_lat, max_lat, min_long, max_long = get_detroit_box_coordinates(
            center_lat, center_long
        )
        scaling_thresholds = [75, 125, 175, 225]
    elif city == "Ann Arbor":
        min_lat, max_lat, min_long, max_long = get_ann_arbor_box_coordinates(
            center_lat, center_long
        )
        scaling_thresholds = [10, 25, 40, 65]
    elif city == "East Lansing":
        min_lat, max_lat, min_long, max_long = get_east_lansing_box_coordinates(
            center_lat, center_long
        )
        scaling_thresholds = [20, 40, 60, 80]
    else:
        print(f"City {city} not recognized for bounding box calculation.")
        return (None, None), None

    # Filter crimes within the bounding box
    crimes_in_box = df_combined[
        (df_combined["Latitude"] >= min_lat)
        & (df_combined["Latitude"] <= max_lat)
        & (df_combined["Longitude"] >= min_long)
        & (df_combined["Longitude"] <= max_long)
        & (df_combined["City"] == city)
    ]

    crime_count = len(crimes_in_box)
    print(f"Found {crime_count} crimes in the box for {city}")

    if crime_count > 0:
        X_box = crimes_in_box[
            [
                "Latitude",
                "Longitude",
                "Scaled_Population",
                "Scaled_Weighted_AADT",
                "Scaled_Annual_Growth",
            ]
        ]
        predictions = city_models[city].predict(X_box)
        avg_crime_severity = np.mean(predictions) * 100

        # Apply scaling based on the crime count and city-specific thresholds
        if crime_count < scaling_thresholds[0]:
            avg_crime_severity *= 0.8
        elif crime_count < scaling_thresholds[1]:
            avg_crime_severity *= 0.85
        elif crime_count < scaling_thresholds[2]:
            avg_crime_severity *= 0.9
        elif crime_count < scaling_thresholds[3]:
            avg_crime_severity *= 0.95

        print(f"Average Crime Severity after scaling: {avg_crime_severity}")

        # Set predefined severity if weather_id matches specific values
        if weather_ids == 781:
            danger_severity = 100
        elif weather_ids in [202, 212, 502, 504, 522]:
            danger_severity = 80
        elif weather_ids in [602, 622, 741]:
            danger_severity = 90
        else:
            # Calculate weather severity if weather_id is not in predefined list
            weather_severity = get_weather_severity(
                center_lat,
                center_long,
                temperature,
                humidity,
                clouds,
                visibility,
                wind_speed,
                weather_ids,
            )
            print("Weather Severity:", weather_severity)
            if weather_severity is not None:
                danger_severity = calculate_danger_severity(
                    avg_crime_severity, weather_severity
                )
            else:
                print("Weather severity calculation failed.")
                return {"box": (min_lat, max_lat, min_long, max_long), "severity": None}

        # Return results with combined severity if no issues
        return {
            "box": (min_lat, max_lat, min_long, max_long),
            "severity": danger_severity,
        }
    else:
        print("No crimes found in the area.")
        return {"box": (min_lat, max_lat, min_long, max_long), "severity": None}
