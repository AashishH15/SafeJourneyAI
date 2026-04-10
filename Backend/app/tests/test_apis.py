import pytest
import random
from fastapi.testclient import TestClient
from app.main import create_app
from google.cloud.firestore import SERVER_TIMESTAMP


@pytest.fixture
def client():
    app = create_app()
    return TestClient(app)


# Kinda worthless now but can be used later when the model works for everywhere in michigan
def generate_random_routes() -> dict[str, list[dict[str, int]]]:
    """This is just making test data for all of michigan and random"""
    routes = {}

    for i in range(random.randint(1, 3)):
        points = []

        for x in range(random.randint(1, 15)):
            lat = random.uniform(41.6961, 48.3064)
            lng = random.uniform(-90.4180, -83.6754)
            points.append({"lat": lat, "lng": lng})

        routes[f"route{len(routes) + 1}"] = points

    return routes


# These are all the unit tests below


def test_create_event(client):
    test_data = {
        "type": "pothole",
        "latitude": 42.2808,
        "longitude": -83.7430,
        "timestamp": 1739998105,
    }

    headers = {"Testing": "true"}  # This header now enables testing

    response = client.post("/api/v1/save/event", json=test_data, headers=headers)
    assert response.status_code == 201

    data = response.json()
    assert "id" in data


def test_create_crime_event(client):
    test_data = {
        "type": "shooting",
        "latitude": 42.666533,
        "longitude": -84.245762,
        "timestamp": 1740602905,
        "severity": "severe",
    }

    headers = {"Testing": "true"}

    response = client.post("/api/v1/save/crime-event", json=test_data, headers=headers)
    assert response.status_code == 201

    data = response.json()
    assert "id" in data


def test_calculate_severity_by_coordinates(client):
    # Check if one of the two route severtiy apis are working
    # TODO: Make this work with generate_random_routes()

    test_routes = {"route1": [{"lat": 42.2808, "lng": -83.7430}]}
    test_data = {"routeCoordinates": test_routes}

    response = client.post("/api/v1/coordinates", json=test_data)
    assert response.status_code == 200

    data = response.json()
    assert "routeSeverities" in data
