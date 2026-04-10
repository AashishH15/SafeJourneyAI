import os
import time
from dotenv import load_dotenv
import requests
import google.generativeai as genai
import json
import urllib.parse
import re
import random

load_dotenv()

MAPBOX_API_KEY = os.getenv('MAPBOX_API_KEY')
GEMINI_API_KEY = os.getenv('GEMINI_API_KEY')


def reverse_geocode_with_mapbox(latitude, longitude, mapbox_access_token):
    url = f"https://api.mapbox.com/geocoding/v5/mapbox.places/{longitude},{latitude}.json"
    params = {
        'access_token': mapbox_access_token,
        'types': 'place,locality',
        'limit': 1
    }
    response = requests.get(url, params=params)
    response.raise_for_status()

    if response.status_code == 200:
        data = response.json()
        features = data.get('features', [])
        if features:
            return features[0].get('place_name')

    return

def extract_location_from_text(text, gemini_api_key):
    genai.configure(api_key=gemini_api_key)
    model = genai.GenerativeModel('gemini-2.0-flash-thinking-exp-01-21')

    prompt = """
    You are a highly skilled geolocation analyst expert in Michigan locations. Your task is to analyze text and extract the most precise geographical coordinates (latitude and longitude) within Michigan.

    Instructions:
    1. Focus ONLY on identifying locations within the state of Michigan.
    2. Prioritize accuracy and specificity. If the text mentions a road, place the coordinates ON that road. For intersections, pinpoint the exact intersection.
    3. When multiple locations are mentioned, select the MOST SPECIFIC and RELEVANT one for a driver encountering an incident.
    4. Consider these location indicators in order of priority:
       - Specific street addresses, including house numbers if available.
       - Intersections of named streets (e.g., "Main St and Oak Ave").
       - Mile markers or highway exit numbers (e.g., "I-94 mile marker 170", "US-131 Exit 49").
       - Names of businesses or well-known landmarks with clear locations.
       - City or town names combined with directional cues or specific areas (e.g., "Downtown Ann Arbor", "North side of Kalamazoo").
       - General city or town names if no other specific location is identifiable.

    Input Text: "{text}"

    Response Format:
    Return a JSON object strictly adhering to the following format. Ensure the JSON is parsable and contains these exact keys:
    {{
        "latitude": <decimal latitude to 6 decimal places OR null if not found>,
        "longitude": <decimal longitude to 6 decimal places OR null if not found>,
        "confidence": "high" OR "medium" OR "low" OR "none",
        "location_text": "<the EXACT snippet from the input text that indicates location>",
        "parsed_location": "<a structured, human-readable description of the identified location>",
        "analysis": "<briefly explain how the coordinates and confidence level were determined>"
    }}

    Confidence Levels Definition:
    - "high": Exact address or precise intersection identified. Coordinates are highly accurate.
    - "medium": Approximate area or clear location reference found, but not a precise address. Coordinates are reasonably accurate within a defined area.
    - "low": General area or city identified, but location is broadly approximate. Coordinates are only roughly indicative of the location.
    - "none": No identifiable location information within Michigan could be extracted from the text. Coordinates are null.

    If a precise location within Michigan CANNOT be determined, return "latitude": null, "longitude": null, and set confidence to "none". Ensure coordinates are always within Michigan.
    """

    generation_config = {
        "temperature": 0.1,
        "top_p": 1,
        "top_k": 1
    }

    response = model.generate_content(prompt.format(text=text), generation_config=generation_config)
    result_text = response.text.strip()
    print(f"Gemini API Response: {result_text}")
    result = result_text.replace("```json", "").replace("```", "").strip()
    location_data = json.loads(result)
    return location_data


def summarize_with_gemini(text, gemini_api_key):
    genai.configure(api_key=gemini_api_key)
    model = genai.GenerativeModel('gemini-2.0-flash')

    prompt = """You are an expert incident report analyzer, tasked with evaluating incident severity FOR DRIVERS.
    Analyze the text to extract key details about incidents, and determine their severity level SPECIFICALLY from a DRIVER'S PERSPECTIVE.
    Focus ENTIRELY on details relevant to DRIVERS, such as road blockage, traffic delays, and potential driving hazards.

    Rate the SEVERITY of the incident for a DRIVER approaching or passing the location using these levels:

    - SEVERE:  MAJOR ROAD BLOCKAGE or SIGNIFICANT DANGER to drivers.  Route is likely IMPASSABLE or EXTREMELY HAZARDOUS.
      DRIVERS should expect: Major detours, long delays, dangerous driving conditions, road closures, multi-lane blockages.
      Examples: Multi-lane blockage from major collision, active road closure, vehicle fire ON THE ROADWAY, downed power lines BLOCKING road, jackknifed semi blocking multiple lanes.

    - MODERATE: MODERATE DELAYS & CAUTION REQUIRED for drivers.  Considerable delays are EXPECTED, and drivers need to exercise caution.
      DRIVERS should expect: Moderate delays, lane closures, significant traffic slowdowns, possible detours, need for increased caution.
      Examples: Lane-blocking collision causing major slowdowns, police investigation REDUCING LANES, stalled truck BLOCKING A LANE, road debris CAUSING LANE RESTRICTIONS.

    - SLIGHT: MINOR DELAYS or DRIVER AWARENESS.  Delays are UNLIKELY to be major, but drivers should be aware.
      DRIVERS should expect: Minimal traffic impact, slight delays POSSIBLE, general awareness advisory, incident is PARTIALLY affecting traffic.
      Examples: Vehicle on SHOULDER, minor fender-bender OFF-ROAD but near roadway, advisory about UPCOMING traffic incident.

    - NONE: NO DRIVER IMPACT or VERY MINIMAL.  Incident has NO DIRECT road or traffic impact for drivers.  Primarily informational or community-focused.
      DRIVERS will experience: NO road/traffic impact. Incident is informational, community notice, or OFF major roads and not impacting traffic, general public service announcements, fire at a residence (not near road).

    Input Text: "{text}"

    Return ONLY a JSON response in the following format, using null for any unknown values:
    {{
        "incident_type": "accident/collision/crash/police/fire/traffic/hazard/crime/other",
        "summary": "A concise 2-3 sentence summary of the incident, focusing ONLY on driver-relevant details",
        "severity": "SEVERE/MODERATE/SLIGHT/NONE",
        "details": {{
            "time_occurred": "Time of incident if mentioned in the text",
            "victims": "Number or description of victims if mentioned",
            "suspects": "Description of suspects if mentioned",
            "vehicles": "Types or descriptions of vehicles involved if mentioned",
            "location_details": "Specific location details relevant to drivers, such as lane closures or road blockage, if mentioned",
            "incident_description": "Further descriptive details about the incident FROM A DRIVER'S PERSPECTIVE"
        }}
    }}

    IMPORTANT: Ensure you accurately assess severity based on the impact to drivers. ANY collision on a highway should be at least LOW severity, and if it involves injuries or potential lane blockage, it should be MEDIUM or HIGH.
    """

    generation_config = {
        "temperature": 0,
        "top_p": 1,
        "top_k": 1,
        "max_output_tokens": 1024
    }

    try:
        response = model.generate_content(prompt.format(text=text), generation_config=generation_config)
        
        raw_response = response.text.strip()
        print(f"Incident Summary Response: {raw_response}")
        
        json_text = raw_response
        if "```json" in json_text:
            json_text = re.search(r'```json\s*(.*?)\s*```', json_text, re.DOTALL).group(1)
        elif "```" in json_text:
            json_text = re.search(r'```\s*(.*?)\s*```', json_text, re.DOTALL).group(1)
            
        json_text = re.sub(r',\s*}', '}', json_text)
        
        try:
            incident_data = json.loads(json_text)
            return incident_data
            
        except json.JSONDecodeError as e:
            print(f"JSON parsing error: {e}")
            return {
                "incident_type": "other",
                "summary": text[:150] + "..." if len(text) > 150 else text,
                "severity": "NONE",
                "details": {
                    "incident_description": "Could not parse full details from incident report."
                }
            }
    except Exception as e:
        print(f"Error in summarize_with_gemini: {e}")
        return {
            "incident_type": "other",
            "summary": text[:150] + "..." if len(text) > 150 else text,
            "severity": "NONE",
            "details": {}
        }

def summarize_incident(message):
    return message[:100]

def process_group(post, mapbox_access_token, gemini_api_key):
    print(f"\nProcessing simulated crime event:")
    print("=" * 50)
    print("json data:", post)

    if post.get('message'):
        location_data = extract_location_from_text(post['message'], gemini_api_key)
        incident_data = summarize_with_gemini(post['message'], gemini_api_key)

        if location_data['latitude'] and location_data['longitude']:
            location_name = reverse_geocode_with_mapbox(
                location_data['latitude'],
                location_data['longitude'],
                mapbox_access_token
            )

            print(f"Time Posted: {post.get('timestamp')}, {post.get('date')}")
            print(f"Poster: {post.get('poster')}")
            print(f"Location: {location_name}")

            map_file = get_mapbox_image_url(
                location_data['latitude'],
                location_data['longitude'],
                mapbox_access_token
            )
            if map_file:
                print(f"Map saved as: {map_file}")

            print(f"Original Location Text: {location_data['location_text']}")
            print(f"Location Confidence: {location_data['confidence']}")
            print(f"Incident Type: {incident_data['incident_type']}")
            print(f"Summary: {incident_data['summary']}")
            print(f"Severity: {incident_data['severity']}")
            if incident_data['details']:
                print("Details:")
                for key, value in incident_data['details'].items():
                    if value:
                        print(f"  - {key}: {value}")
            print("-" * 50)
            
            # Crime data to send it to the backend
            crime_data = {
                "type": incident_data['incident_type'],
                "latitude": location_data['latitude'],
                "longitude": location_data['longitude'],
                "severity": incident_data['severity'],
            }
            send_crime_event(crime_data)

def send_crime_event(crime_data):
    url = "http://localhost:8000/api/v1/save/crime-event"
    timestamp = int(time.time())
    offset = 1000
    crime_data['timestamp'] = timestamp + offset
    
    try:
        response = requests.post(url, json=crime_data)
        response.raise_for_status()
        print("Crime event sent successfully!")
    except requests.exceptions.RequestException as e:
        print(f"Error sending crime event: {e}")

def get_mapbox_image_url(latitude, longitude, mapbox_access_token, radius_miles=5):
    base_url = "https://api.mapbox.com/styles/v1/mapbox/streets-v11/static"
    marker = f"pin-s+ff0000({longitude},{latitude})"

    zoom = 10
    width = 600
    height = 400

    url = f"{base_url}/{marker}/{longitude},{latitude},{zoom}/{width}x{height}@2x"
    url += f"?access_token={mapbox_access_token}"

    response = requests.get(url)
    response.raise_for_status()

    os.makedirs("maps", exist_ok=True)

    filename = f"maps/map_{latitude:.4f}_{longitude:.4f}_{int(time.time())}.png"

    with open(filename, 'wb') as f:
        f.write(response.content)

    return filename

def main():
    print("\n=== Simulated Crime Location Parser ===\n")
    print("Parsing data from generated_data.json...\n")

    mapbox_access_token = MAPBOX_API_KEY
    gemini_api_key = os.getenv('GEMINI_API_KEY')

    with open('generated_data.json', 'r') as f:
        simulated_data = json.load(f)

    random_post = random.choice(simulated_data)
    process_group(random_post, mapbox_access_token, gemini_api_key)


if __name__ == "__main__":
    main()
