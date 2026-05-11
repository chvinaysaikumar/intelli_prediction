from fastapi import FastAPI, HTTPException, status
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse
import joblib
import numpy as np
from pathlib import Path
import logging

# --- FIX 1: Import the 9-feature 'SensorData' schema ---
from schemas import SensorData, RULResponse, AnomalyResponse, HealthResponse

# --- FIX 2: Import the 9-feature 'preprocess_input' function ---
from utils import (
    calculate_confidence,
    calculate_severity,
    preprocess_input, # This util must be updated to handle 9 features
    validate_sensor_ranges
)

# Configure logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

# Initialize FastAPI app
app = FastAPI(
    title="IntelliPredict ML Service",
    description="AI-powered machine health prediction microservice",
    version="1.0.0"
)

# CORS configuration
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Global variables for models
rul_model = None
anomaly_model = None
models_loaded = False

# Model paths
BASE_DIR = Path(__file__).resolve().parent.parent
MODELS_DIR = BASE_DIR / "models"

@app.on_event("startup")
async def load_models():
    """
    Load ML models on application startup
    """
    # ... (This function is correct, no change needed) ...
    global rul_model, anomaly_model, models_loaded
    try:
        rul_model_path = MODELS_DIR / "rul_model.pkl"
        if rul_model_path.exists():
            rul_model = joblib.load(rul_model_path)
            logger.info("✅ RUL model loaded successfully")
        else:
            logger.warning(f"⚠️ RUL model not found at {rul_model_path}")

        anomaly_model_path = MODELS_DIR / "anomaly_model.pkl"
        if anomaly_model_path.exists():
            anomaly_model = joblib.load(anomaly_model_path)
            logger.info("✅ Anomaly model loaded successfully")
        else:
            logger.warning(f"⚠️ Anomaly model not found at {anomaly_model_path}")

        models_loaded = True
    except Exception as e:
        logger.error(f"❌ Error loading models: {str(e)}")
        models_loaded = False


@app.get("/", response_model=HealthResponse)
async def root():
    """
    Root endpoint - Health check
    """
    # ... (This function is correct, no change needed) ...
    return HealthResponse(
        status="running",
        models_loaded={
            "rul_model": rul_model is not None,
            "anomaly_model": anomaly_model is not None
        },
        version="1.0.0"
    )

@app.get("/health", response_model=HealthResponse)
async def health_check():
    """
    Detailed health check endpoint
    """
    # ... (This function is correct, no change needed) ...
    return HealthResponse(
        status="healthy" if models_loaded else "degraded",
        models_loaded={
            "rul_model": rul_model is not None,
            "anomaly_model": anomaly_model is not None
        },
        version="1.0.0"
    )

@app.post("/predict/rul", response_model=RULResponse)
# --- FIX 3: Change function argument to use the 9-feature SensorData schema ---
def predict_rul(sensor_data: SensorData):
    """
    Predict Remaining Useful Life.
    """
    try:
        if rul_model is None:
            raise HTTPException(
                status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
                detail="RUL model not loaded"
            )

        # Convert Pydantic model to dict
        input_data = sensor_data.dict()

        # --- FIX 4: Call the 9-feature preprocess_input function ---
        # (This util must be updated to handle 9 features)
        features = preprocess_input(input_data)

        # Predict
        prediction = rul_model.predict(features)[0]

        # Use the util function for confidence
        confidence = calculate_confidence(float(prediction))

        return RULResponse(
            remaining_useful_life_days=float(prediction),
            confidence=confidence,
            status="success",
            message="Prediction successful"
        )

    except Exception as e:
        logger.error(f"Error in RUL prediction: {str(e)}")
        # Pass the specific error message from the model
        raise HTTPException(status_code=500, detail=f"Prediction failed: {e}")


@app.post("/predict/anomaly", response_model=AnomalyResponse)
# --- FIX 5: Change function argument to use the 9-feature SensorData schema ---
async def detect_anomaly(sensor_data: SensorData):
    """
    Detect anomalies in sensor readings
    """
    try:
        if anomaly_model is None:
            raise HTTPException(
                status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
                detail="Anomaly model not loaded"
            )

        input_data = sensor_data.dict()

        # Validate input ranges
        validation = validate_sensor_ranges(input_data)
        if not validation["valid"]:
            logger.warning(f"Sensor validation warnings: {validation['warnings']}")

        # --- FIX 6: Call the 9-feature preprocess_input function ---
        # (This util must be updated to handle 9 features)
        features = preprocess_input(input_data)

        # Make prediction
        anomaly_prediction = anomaly_model.predict(features)[0]
        is_anomaly = anomaly_prediction == -1

        anomaly_score = anomaly_model.score_samples(features)[0]
        severity = calculate_severity(float(anomaly_score), is_anomaly)

        logger.info(f"Anomaly Detection: {'ANOMALY' if is_anomaly else 'NORMAL'} (Score: {anomaly_score:.3f}, Severity: {severity})")

        return AnomalyResponse(
            is_anomaly=bool(is_anomaly),
            anomaly_score=float(anomaly_score),
            severity=severity,
            status="success",
            message=f"{'Anomaly detected' if is_anomaly else 'Normal operation'} - Severity: {severity}"
        )

    except Exception as e:
        logger.error(f"Error in anomaly detection: {str(e)}")
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"Detection failed: {str(e)}"
        )

@app.post("/predict/combined")
# --- FIX 7: Change function argument to use the 9-feature SensorData schema ---
async def combined_prediction(sensor_data: SensorData):
    """
    Combined endpoint for both RUL and Anomaly prediction
    """
    try:
        # --- FIX 8: Removed 'await' ---
        # predict_rul is not an async function
        rul_result = predict_rul(sensor_data)

        # detect_anomaly is async, so we await it
        anomaly_result = await detect_anomaly(sensor_data)

        return {
            "rul": rul_result.dict(),
            "anomaly": anomaly_result.dict(),
            "status": "success"
        }

    except Exception as e:
        logger.error(f"Error in combined prediction: {str(e)}")
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"Combined prediction failed: {str(e)}"
        )

# Exception handler
@app.exception_handler(Exception)
async def global_exception_handler(request, exc):
    # ... (This function is correct, no change) ...
    logger.error(f"Global exception: {str(exc)}")
    return JSONResponse(
        status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
        content={"detail": "Internal server error", "error": str(exc)}
    )

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)
