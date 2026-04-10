import logging
import uvicorn
import os
import sys
from fastapi import FastAPI
from app.routes import router as api_router
from dotenv import load_dotenv


# Fix issue where logger was not logging to std out
logging.getLogger().handlers = []
logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s - %(levelname)s - %(message)s",
    datefmt="%Y-%m-%d %H:%M:%S",
    handlers=[logging.StreamHandler(sys.stdout)],
)

logger = logging.getLogger(__name__)

load_dotenv()


def create_app() -> FastAPI:
    logger.info("Starting to make the app and router")

    app = FastAPI()
    app.include_router(api_router)

    return app


if __name__ == "__main__":
    try:
        app = create_app()
        logger.info("The app was made")

        port = int(os.getenv("PORT", "8000"))
        logger.info(f"Starting server on port {port}")
        uvicorn.run(app, host="0.0.0.0", port=port, log_level="info", access_log=True)

    except Exception as ex:
        logger.error(f"for some reason the erver failed to start: {str(ex)}")
        raise
