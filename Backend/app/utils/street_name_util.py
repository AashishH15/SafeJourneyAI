import re
import logging

logger = logging.getLogger(__name__)

# This all is from last semester just added logging this can be adjusted as needed

# TODO: This is worthless it can prob go


# Extract street names from a list of routes
def extract_street_names(routes):
    logger.info(f"Trying to extract steet names for these routes: {routes}")
    # Regex pattern to match street names ending with common street suffixes (e.g., Ave, Rd, St)
    pattern = r"\b(?:\w+\s)?\w+\s(?:Ave|Rd|St|Ln|Dr|Blvd|Pl|Ct)\b"
    streets = {}
    for route_no, all_routes in routes.items():
        streets[route_no] = []
        all_matches = []
        for route in all_routes:
            match = re.findall(
                pattern, route
            )  # Find all street name matches in the route
            if match:
                match = match[0]  # Take the first match

                # Handle potential prefixes in the street names (e.g., 'on', 'onto', or extra words)
                if match.split()[0] == "on":
                    match = match[3:]
                if match.split()[0] == "onto":
                    match = match[5:]
                if len(match.split()[0]) == 1:
                    match = match[1:]
                all_matches.append(match)
        streets[route_no] = all_matches
    logger.info(f"The street names after extraction: {streets}")
    return streets
