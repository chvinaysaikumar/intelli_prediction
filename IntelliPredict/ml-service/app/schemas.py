from typing import Optional
from pydantic import BaseModel, Field

# --- UPDATED THIS CLASS ---
# It now correctly expects 9 features.
# The 'date' field has been removed.
class SensorData(BaseModel):
    # Feature 1
    machine_id: float = Field(..., description="Machine ID as a numeric value", example=101.0)

    # --- 'date' field removed ---

    # Features 2-9 (The 8 sensor fields)
    sensor_temp: float = Field(..., description="Sensor temperature", ge=0)
    sensor_vibration: float = Field(..., description="Sensor vibration level", ge=0)
    sensor_pressure: float = Field(..., description="Sensor pressure", ge=0)
    sensor_humidity: float = Field(..., description="Sensor humidity percentage", ge=0, le=100)
    sensor_current: float = Field(..., description="Sensor current", ge=0)
    sensor_rotational_speed: float = Field(..., description="Rotational speed in RPM", ge=0)
    sensor_torque: float = Field(..., description="Torque value", ge=0)
    sensor_wear_level: float = Field(..., description="Wear level", ge=0)

    class Config:
        json_schema_extra = {
            "example": {
                "machine_id": 101.0,
                # 'date' removed from example
                "sensor_temp": 148.97,
                "sensor_vibration": 12.68,
                "sensor_pressure": 7.36,
                "sensor_humidity": 55.28,
                "sensor_current": 17.43,
                "sensor_rotational_speed": 1977.80,
                "sensor_torque": 118.88,
                "sensor_wear_level": 1.007
            }
        }

# --- THIS CLASS IS CORRECT, NO CHANGE ---
class RULResponse(BaseModel):
    """Response for Remaining Useful Life prediction"""
    remaining_useful_life_days: float = Field(..., description="Predicted days until failure")
    confidence: str = Field(..., description="Confidence level: High/Medium/Low")
    status: str = Field(default="success")
    message: Optional[str] = None

# --- THIS CLASS IS CORRECT, NO CHANGE ---
class AnomalyResponse(BaseModel):
    """Response for Anomaly Detection"""
    is_anomaly: bool = Field(..., description="True if an anomaly is detected")
    anomaly_score: float = Field(..., description="Anomaly score (-1 for anomaly, 1 for normal)")
    severity: str = Field(..., description="Severity: Normal/Warning/Critical")
    status: str = Field(default="success")
    message: Optional[str] = None

# --- THIS CLASS IS CORRECT, NO CHANGE ---
class HealthResponse(BaseModel):
    """Health check response"""
    status: str
    models_loaded: dict
    version: str