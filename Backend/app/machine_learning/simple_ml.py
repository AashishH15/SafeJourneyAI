import pandas as pd
import numpy as np
import joblib
import argparse
import pathlib
import logging
from sklearn.model_selection import train_test_split
from xgboost import XGBRegressor
from sklearn.metrics import mean_squared_error, r2_score
from sklearn.preprocessing import StandardScaler
from numba import jit
from scipy.spatial import KDTree


logger = logging.getLogger(__name__)


@jit(nopython=True)
def haversine_distance(lat1, lon1, lat2, lon2):
    # https://www.movable-type.co.uk/scripts/latlong.html
    lat1, lon1, lat2, lon2 = map(np.radians, [lat1, lon1, lat2, lon2])
    dlon = lon2 - lon1
    dlat = lat2 - lat1
    a = np.sin(dlat / 2) ** 2 + np.cos(lat1) * np.cos(lat2) * np.sin(dlon / 2) ** 2
    c = 2 * np.arcsin(np.sqrt(a))
    return 6371 * c


class MichiganSafetyPredictor:
    def __init__(self):
        self.model = None
        self.scaler = StandardScaler()
        self.feature_names = None
        self.data = None
        self.processed_data = None
        self.feature_importances = None
        self.spatial_index = None
        self.location_indices = None

        self.important_cities = {
            "detroit": (42.3314, -83.0458),
            "grand_rapids": (42.9634, -85.6681),
            "warren": (42.4934, -83.0171),
            "sterling_heights": (42.5803, -83.0302),
            "ann_arbor": (42.2808, -83.7430),
            "lansing": (42.7325, -84.5555),
            "flint": (43.0126, -83.6874),
            "dearborn": (42.3223, -83.1763),
            "livonia": (42.3684, -83.3527),
            "troy": (42.6064, -83.1499),
        }

    def load_data(self, file_path):
        self.data = pd.read_csv(file_path)
        return self.data

    def preprocess_data(self, df=None):
        if df is None:
            if self.data is None:
                raise ValueError("No data loaded. Call load_data() first.")
            df = self.data

        data = df.copy()

        # Add log crime rate and distance to cities if not in dataset since this was an issue with some of the
        # data that we once had
        if "log_crime_rate" not in data.columns:
            data["log_crime_rate"] = np.log1p(data["total_crime_rate"])

        for city, (lat, lon) in self.important_cities.items():
            col_name = f"dist_to_{city}"
            if col_name not in data.columns:
                data[col_name] = haversine_distance(
                    data["latitude"].values, data["longitude"].values, lat, lon
                )

        # saving the verified data
        self.processed_data = data

        # Create spatial index this idx stuff will be confusing
        valid_coords = data[["latitude", "longitude"]].values
        self.spatial_index = KDTree(valid_coords)
        self.location_indices = np.arange(len(data))

        return data

    def extract_features(self, df=None):
        if df is None:
            if self.processed_data is None:
                raise ValueError("No preprocessed data. Call preprocess_data() first.")
            df = self.processed_data

        y = df["enhanced_safety_score"]

        feature_set = [
            "violent_crime_rate",
            "sexual_crime_rate",
            "property_crime_rate",
            "total_crime_rate",
            "log_crime_rate",
            "population_density",
            "is_major_city",
            "entity_type",
        ]

        # just in case we change what are important cities
        for city in self.important_cities:
            feature_set.append(f"dist_to_{city}")

        # This seems dumb but i wanna make sure the model does not break if we add new features or the dataset gets broken
        available_features = [
            feature for feature in feature_set if feature in df.columns
        ]

        X = df[available_features].copy()

        # handle categorical features
        categorical_features = ["entity_type"] if "entity_type" in df.columns else []
        if categorical_features:
            X = pd.get_dummies(X, columns=categorical_features, drop_first=True)

        self.feature_names = X.columns.tolist()
        return X, y

    def train(self, test_size=0.2, random_state=42):
        X, y = self.extract_features()
        X_train, X_test, y_train, y_test = train_test_split(
            X, y, test_size=test_size, random_state=random_state
        )

        self.scaler = StandardScaler()
        X_train_scaled = self.scaler.fit_transform(X_train)

        self.model = XGBRegressor(
            n_estimators=200,
            learning_rate=0.05,
            max_depth=3,
            subsample=0.8,
            random_state=42,
            n_jobs=-1,
        )

        self.model.fit(X_train_scaled, y_train)

        X_test_scaled = self.scaler.transform(X_test)
        y_pred = self.model.predict(X_test_scaled)
        mse = mean_squared_error(y_test, y_pred)
        r2 = r2_score(y_test, y_pred)

        logger.info(f"Model Performance: R² = {r2:.4f}, RMSE = {np.sqrt(mse):.4f}")
        return {"r2": r2, "rmse": np.sqrt(mse)}

    def save(self, file_path):
        if self.model is None:
            raise ValueError("No trained model to save")

        model_data = {
            "model": self.model,
            "scaler": self.scaler,
            "feature_names": self.feature_names,
            "important_cities": self.important_cities,
        }
        joblib.dump(model_data, file_path)

    def load(self, file_path):
        model_data = joblib.load(file_path)
        self.model = model_data.get("model")
        self.scaler = model_data.get("scaler")
        self.feature_names = model_data.get("feature_names", [])
        self.important_cities = model_data.get("important_cities", {})
        self.feature_importances = model_data.get("feature_importances")

    def _find_nearest(self, lat, lon, n=5):
        nearest_distance = float("inf")
        nearby_locations = []

        # Try spatial index for finding nearby locations
        if self.spatial_index is not None and self.location_indices is not None:
            distances, indices = self.spatial_index.query(
                np.array([lat, lon]), k=min(n + 2, len(self.location_indices))
            )

            for i, distance_km in enumerate(distances):
                if distance_km > 50:
                    continue

                idx = self.location_indices[indices[i]]
                row = self.processed_data.iloc[idx]
                location_name = row.get("City/Township", str(idx))

                if i == 0 and distance_km <= 25:
                    nearest_distance = distance_km

                nearby_locations.append(
                    {
                        "name": location_name,
                        "distance": distance_km,
                        "safety_score": row["enhanced_safety_score"],
                        "idx": idx,  # Store the index for direct lookup
                    }
                )

        return nearest_distance, nearby_locations[:n]

    def predict(self, lat, lon):
        if self.model is None:
            raise ValueError("Model has not been trained yet")

        distance, nearby_locations = self._find_nearest(lat, lon)
        X_pred = self._create_prediction_features(lat, lon, nearby_locations)
        safety_score = self.model.predict(self.scaler.transform(X_pred))[0]

        # Adjust score base on nearby locations if available
        if nearby_locations and distance < 10:
            # this is ugly but i think it looks cleaner
            weights = [1 / max(0.1, loc["distance"]) for loc in nearby_locations]
            scores = [loc["safety_score"] for loc in nearby_locations]

            total_weight = sum(weights)

            if total_weight > 0:
                nearby_score = (
                    sum(w * s for w, s in zip(weights, scores)) / total_weight
                )

                # this just makes it value the real data when we are super close since
                # if we are right there why make the model guess when we already have the real data
                scale_factor = 0.8 if distance < 1 else 0.6 if distance < 5 else 0.4

                # this eventually needs to be removed cuz its spams tf out of the logs
                logger.debug(
                    f"nearby_score: {nearby_score}, safety_score: {safety_score}, blend_factor: {scale_factor}, nearby_locations: {nearby_locations}"
                )

                safety_score = (
                    scale_factor * nearby_score + (1 - scale_factor) * safety_score
                )

        # make sure scor4e is in the range
        safety_score = min(max(safety_score, 0), 100)

        return {
            "predicted_safety_score": safety_score,
            "safety_tier": self.get_safety_tier(safety_score),
        }

    def _create_prediction_features(self, lat, lon, nearby_locations=None):
        if not self.feature_names:
            raise ValueError("Feature names are not set")

        X_pred = pd.DataFrame(0, index=[0], columns=self.feature_names)
        feature_set = set(self.feature_names)

        # distances to cities
        city_distances = {}
        for city, (city_lat, city_lon) in self.important_cities.items():
            dist = haversine_distance(lat, lon, city_lat, city_lon)
            city_distances[city] = dist
            dist_col = f"dist_to_{city}"

            if dist_col in feature_set:
                X_pred[dist_col] = dist

        # Get crime features and entity type
        crime_feature_candidates = [
            "violent_crime_rate",
            "property_crime_rate",
            "sexual_crime_rate",
            "total_crime_rate",
            "log_crime_rate",
        ]

        crime_cols = []
        for col in crime_feature_candidates:
            if col in feature_set:
                crime_cols.append(col)

        entity_cols = [
            col for col in self.feature_names if col.startswith("entity_type_")
        ]

        # Only calculate if we have crime features and data
        # this whole section is gross due to the use of the spatial index
        if (crime_cols or entity_cols) and self.processed_data is not None:
            if nearby_locations is None:
                _, nearby_locations = self._find_nearest(lat, lon)

            # Process crime features from nearby locations
            if crime_cols and nearby_locations:
                crime_weights = {feature: 0 for feature in crime_cols}
                crime_values = {feature: 0 for feature in crime_cols}

                # Calculate weighted crime features
                for loc in nearby_locations:
                    weight = 1 / max(0.1, loc["distance"])
                    # Access row directly by stored index if available
                    if "idx" in loc:
                        row = self.processed_data.iloc[loc["idx"]]
                        for feature in crime_cols:
                            if feature in row:
                                crime_weights[feature] += weight
                                crime_values[feature] += row[feature] * weight

                for feature in crime_cols:
                    if crime_weights[feature] > 0:
                        X_pred[feature] = crime_values[feature] / crime_weights[feature]

            # Process entity type features
            if entity_cols and nearby_locations:
                if "idx" in nearby_locations[0]:
                    row = self.processed_data.iloc[nearby_locations[0]["idx"]]
                    entity_type = row.get("entity_type", "default")
                    entity_col = f"entity_type_{entity_type}"

                    if entity_col in entity_cols:
                        X_pred[entity_col] = 1

                    elif entity_cols:
                        X_pred[entity_cols[0]] = 1
                else:
                    # Default fallback
                    X_pred[entity_cols[0]] = 1

        return X_pred

    def get_safety_tier(self, safety_score):
        if safety_score >= 75:
            return "Very Safe"
        elif safety_score >= 65:
            return "Safe"
        elif safety_score >= 55:
            return "Moderate"
        elif safety_score >= 45:
            return "Unsafe"
        else:
            return "Very Unsafe"


_safety_model = None


def get_model():
    # I want to make sure the model is only loaded once
    global _safety_model

    if _safety_model is None:
        _safety_model = MichiganSafetyPredictor()

        ml_dir = pathlib.Path(__file__).parent
        model_path = ml_dir / "michigan_safety_model.joblib"
        data_path = ml_dir / "michigan_safety_data_pipelined.csv"

        if not model_path.exists() or not data_path.exists():
            raise FileNotFoundError(f"Model or data file not found at {model_path}")

        logger.info(f"Loading safety model from {model_path}")
        _safety_model.load(str(model_path))

        logger.info(f"Loading reference data from {data_path}")
        _safety_model.load_data(str(data_path))
        _safety_model.preprocess_data()

    return _safety_model


def main():
    # cli for training the model
    # USEAGE: python -m app.machine_learning.simple_ml train

    parser = argparse.ArgumentParser()
    parser.add_argument("mode", choices=["train"], help="Mode for the model")
    args = parser.parse_args()

    parent_dir = pathlib.Path(__file__).parent.parent
    data_file = parent_dir / "machine_learning" / "michigan_safety_data_pipelined.csv"
    model_file = parent_dir / "machine_learning" / "michigan_safety_model.joblib"

    try:
        if args.mode == "train":
            model = MichiganSafetyPredictor()
            model.load_data(str(data_file))
            model.preprocess_data()
            model.train()
            model.save(str(model_file))
            logger.info(f"Model saved to {model_file}")

    except Exception as e:
        logger.error(f"Error: {str(e)}")


if __name__ == "__main__":
    main()
