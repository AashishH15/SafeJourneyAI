import logging
from fastapi import APIRouter, HTTPException, Header
from pydantic import BaseModel
from typing import Dict, List, Tuple
from dotenv import load_dotenv
from app.database.firestore_db import (
    save_event,
    save_crime_event,
    EventCreate,
    CrimeDataCreate,
)
from app.utils.weather_data_util import fetch_weather_data
from app.machine_learning.simple_ml import MichiganSafetyPredictor, get_model
import asyncio
import time
from simplification.cutil import simplify_coords


logger = logging.getLogger(__name__)

router = APIRouter(prefix="/api/v1")

load_dotenv()


@router.post("/save/event", status_code=201)
async def create_event(data: dict, testing: bool = Header(False, alias="Testing")):
    try:
        logger.info(
            f"Testing is {'enabled' if testing else 'disabled'} for this api call"
        )

        event = EventCreate(**data)  # errors with unknown args
        event_id = await save_event(event, testing_api=testing)

        logger.info(f"the event with ID: {event_id} was created")

        return {"id": event_id}

    except Exception as ex:
        logger.error(f"Error creating event: {str(ex)}")
        raise HTTPException(status_code=400, detail=str(ex))


@router.post("/save/crime-event", status_code=201)
async def create_crime_event(
    data: dict, testing: bool = Header(False, alias="Testing")
):
    try:
        logger.info(
            f"Testing is {'enabled' if testing else 'disabled'}for this api call"
        )

        event = CrimeDataCreate(**data)  # errors with unknown args
        event_id = await save_crime_event(event, testing_api=testing)

        logger.info(f"the crime event with ID: {event_id} was created")

        return {"id": event_id}

    except Exception as ex:
        logger.error(f"Error creating crime event: {str(ex)}")
        raise HTTPException(status_code=400, detail=str(ex))


# Doint this so that we have types for fast api and pydantic basemodels are nice
class Coordinate(BaseModel):
    lat: float
    lng: float


class RouteCoordinates(BaseModel):
    routeCoordinates: Dict[str, List[Coordinate]]


@router.post("/drivability")
async def calculate_single_coordinate_severity(data: Coordinate):
    weather_data = await fetch_weather_data(data.lat, data.lng)
    if not weather_data:
        return {"drivabilityRating": None}

    return {
        "drivabilityRating": weather_data["drivability_rating"],
    }


@router.post("/point-safety")
async def get_point_safety(data: Coordinate):
    logger.info(f"Received point-safety request for lat: {data.lat}, lng: {data.lng}")
    weather_data = await fetch_weather_data(data.lat, data.lng)

    if not weather_data:
        logger.warning("No weather data returned, defaulting to safe")
        return {"drivabilityRating": "safe"}

    logger.info(f"Returning drivability rating: {weather_data['drivability_rating']}")
    return {"drivabilityRating": weather_data["drivability_rating"]}


get_model()

# Route and point caches
route_safety_cache = {}
point_prediction_cache = {}
ROUTE_CACHE_MAX_SIZE = 100
POINT_CACHE_MAX_SIZE = 5000


def get_grid_key(lat, lng, precision=3):
    return f"{round(lat, precision)}:{round(lng, precision)}"


def manage_cache_size(cache_dict, max_size):
    if len(cache_dict) >= max_size:
        oldest_key = next(iter(cache_dict))
        cache_dict.pop(oldest_key)


def sample_route_points(coordinates, max_points=100, tolerance=0.00015):
    if len(coordinates) <= max_points:
        return coordinates

    coords_array = [[p.lat, p.lng] for p in coordinates]
    simplified = simplify_coords(coords_array, tolerance)

    # Adjust tolerance if we need fewer points
    while len(simplified) > max_points and tolerance < 0.01:
        tolerance *= 1.5
        simplified = simplify_coords(coords_array, tolerance)

    return [Coordinate(lat=point[0], lng=point[1]) for point in simplified]


async def process_route_safety(
    route_name: str,
    coordinates: List[Coordinate],
    model: MichiganSafetyPredictor,
    request_id: str,
) -> Tuple[str, dict]:

    start_point = coordinates[0]
    end_point = coordinates[-1]

    start_key = get_grid_key(start_point.lat, start_point.lng)
    end_key = get_grid_key(end_point.lat, end_point.lng)
    route_cache_key = f"{route_name}_{start_key}_{end_key}"

    if route_cache_key in route_safety_cache:
        return route_name, route_safety_cache[route_cache_key]

    sampled_points = sample_route_points(coordinates, max_points=100)
    logger.info(
        f"[{request_id}] {route_name}: Sampled {len(sampled_points)}/{len(coordinates)} points"
    )

    safety_predictions = []
    for point in sampled_points:
        point_cache_key = get_grid_key(point.lat, point.lng, precision=4)

        prediction = None
        if point_cache_key in point_prediction_cache:
            prediction = point_prediction_cache[point_cache_key]

        else:
            prediction = model.predict(point.lat, point.lng)
            # Space limit for chache since my pc is not that good
            # WITHOUT THIS THE SERVER WILLL EVENTUALLY CRASH DUE TO MEMORY USAGE !!!!!!!
            manage_cache_size(point_prediction_cache, POINT_CACHE_MAX_SIZE)
            point_prediction_cache[point_cache_key] = prediction

        safety_predictions.append(prediction)

    safety_scores = [pred["predicted_safety_score"] for pred in safety_predictions]
    destination_score = safety_scores[-1]
    destination_safety_tier = safety_predictions[-1].get("safety_tier")

    weighted_score, safety_tier = calculate_route_safety_simple(
        model,
        safety_scores,
        safety_predictions,
        destination_score,
        destination_safety_tier,
    )

    result = {
        "safetyScore": weighted_score,
        "safetyRating": safety_tier,
    }

    # Update route cache again to ensure memory usage is low
    # WITHOUT THIS THE SERVER WILLL EVENTUALLY CRASH DUE TO MEMORY USAGE !!!!!!!
    manage_cache_size(route_safety_cache, ROUTE_CACHE_MAX_SIZE)
    route_safety_cache[route_cache_key] = result

    return route_name, result


@router.post("/route-safety-score")
async def get_route_safety_score(data: RouteCoordinates):
    # Some data to track the request
    request_id = f"req-{int(time.time() * 100000)}"
    start_time = time.time()
    logger.info(f"[{request_id}] Safety score calculation started")

    try:
        model = get_model()
        if model is None:
            raise HTTPException(status_code=500, detail="Safety model is down")

        severity_results = {}
        tasks = []

        for route_name, coords in data.routeCoordinates.items():
            tasks.append(process_route_safety(route_name, coords, model, request_id))

        results = await asyncio.gather(*tasks)

        # Organize results
        for route_name, result in results:
            severity_results[route_name] = result

        elapsed = time.time() - start_time
        logger.info(f"[{request_id}] Completed in {elapsed:.2f}s")

        return {"routeSeverities": severity_results}

    except Exception as e:
        logger.error(f"[{request_id}] Error: {str(e)}")
        raise HTTPException(
            status_code=500, detail=f"Error calculating route safety: {str(e)}"
        )


def calculate_route_safety_simple(
    model, safety_scores, safety_predictions, destination_score, destination_safety_tier
):
    avg_score = sum(safety_scores) / len(safety_scores)
    min_score = min(safety_scores)

    # Check for high risk areas in route
    has_high_risk = False
    for pred in safety_predictions:
        if pred.get("safety_tier") in ["Unsafe", "Very Unsafe"]:
            has_high_risk = True
            break

    unsafe_destination = destination_safety_tier in ["Unsafe", "Very Unsafe"]

    # Weighting tthe score diff based on the routes and where you are going
    weighted_score = 0
    if unsafe_destination:
        weighted_score = 0.4 * avg_score + 0.2 * min_score + 0.4 * destination_score

    elif has_high_risk:
        weighted_score = 0.5 * avg_score + 0.3 * min_score + 0.2 * destination_score
    else:
        weighted_score = 0.6 * avg_score + 0.1 * min_score + 0.3 * destination_score

    # Adjust for significantly unsafe destinations
    # this is to prevent long routes from washing out bad areas could be improved
    if destination_score < 50 and weighted_score > destination_score + 5:
        weighted_score = destination_score + 5

    safety_tier = model.get_safety_tier(weighted_score)
    return weighted_score, safety_tier
