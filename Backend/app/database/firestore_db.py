import logging
import firebase_admin
import os
from firebase_admin import firestore, credentials
from pydantic import BaseModel
from typing import Literal

logger = logging.getLogger(__name__)

# add or remove any of the types for a event here
EventType = Literal["pothole", "accident", "stopped car", "police", "other"]

EventSeverity = Literal["slight", "moderate", "severe"]


class EventCreate(BaseModel):
    type: EventType
    latitude: float
    longitude: float
    timestamp: int


class CrimeDataCreate(BaseModel):
    type: str
    latitude: float
    longitude: float
    timestamp: int
    severity: EventSeverity


def initialize_firestore():
    try:
        if not firebase_admin._apps:
            logger.info("Trying to init the firebase admin and get the creds")

            cred_file_path = os.path.join(
                os.path.dirname(__file__), "firebase-service-account.json"
            )

            logging.info("Firestore credentials were found")

            creds = credentials.Certificate(cred_file_path)
            firebase_admin.initialize_app(credential=creds)

    except Exception as ex:
        logger.error(
            f"Failed to initialize Firebase NOTHING CAN BE STORED THIS IS AN ISSUE DAWG LOOK INTO THIS: {str(ex)}"
        )
        raise


initialize_firestore()
db = firestore.client()


async def save_event(event: EventCreate, testing_api: bool = False) -> str:
    try:
        logger.info(f"Saving event to Firestore: {event.model_dump()}")

        # We dont wanna clutter main db with test data
        collection_name = "events-testing" if testing_api else "events"

        document_ref = db.collection(collection_name).document()
        document_ref.set(event.model_dump())

        logger.debug(f"Event saved with ID: {document_ref.id} to {collection_name}")
        return document_ref.id

    except Exception as ex:
        logger.error(
            f"Failed while trying to save an event {event.model_dump()} The error that occured was: {str(ex)}"
        )
        raise


async def save_crime_event(event: CrimeDataCreate, testing_api: bool = False) -> str:
    try:
        logger.info(f"Saving real time event to Firestore: {event.model_dump()}")

        # We dont wanna clutter main db with test data
        collection_name = "crime-event-testing" if testing_api else "crime-event"

        document_ref = db.collection(collection_name).document()
        document_ref.set(event.model_dump())

        logger.debug(
            f"Real time crime event saved with ID: {document_ref.id} to {collection_name}"
        )
        return document_ref.id

    except Exception as ex:
        logger.error(
            f"Failed while trying to save a real time crime event {event.model_dump()} The error that occured while saving was: {str(ex)}"
        )
        raise
