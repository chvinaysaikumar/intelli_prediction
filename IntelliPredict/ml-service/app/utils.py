import numpy as np
import pandas as pd
from typing import Dict, Any
from datetime import datetime

def calculate_confidence(rul_days: float) -> str:
    """
    Calculate confidence level based on RUL value
    (This function is correct)
    """
    if rul_days < 2:
        return "High"
    elif rul_days < 5:
        return "Medium"
    else:
        return "Low"

def calculate_severity(anomaly_score: float, is_anomaly: bool) -> str:
    """
    Calculate severity level for anomaly detection
    (This function is correct)
    """
    if not is_anomaly:
        return "Normal"
    # More negative scores = more anomalous
    if anomaly_score < -0.5:
        return "Critical"
    elif anomaly_score < 0:
        return "Warning"
    else:
        return "Normal"

def preprocess_input(sensor_data: Dict[str, Any]) -> np.ndarray:
    """
    Converts the 9-feature input dict into a NumPy array
    for the scikit-learn models (.pkl files).
    """

    # --- 1. REMOVED 'date' parsing logic ---
    # Your .pkl models only expect 9 features.

    # 2. Create a feature vector (a 1D array)
    #
    # !!! IMPORTANT !!!
    # The order of features here MUST EXACTLY MATCH the order
    # your .pkl models were trained on. I am guessing this is the order.
    # You MUST check your training notebook and fix this order if it's wrong.

    feature_vector = [
        sensor_data['machine_id'],
        sensor_data['sensor_temp'],
        sensor_data['sensor_vibration'],
        sensor_data['sensor_pressure'],
        sensor_data['sensor_humidity'],
        sensor_data['sensor_current'],
        sensor_data['sensor_rotational_speed'],
        sensor_data['sensor_torque'],
        sensor_data['sensor_wear_level']
    ]

    # 3. Convert to NumPy array and reshape for scikit-learn
    # The model expects a 2D array: (1 sample, 9 features)
    return np.array(feature_vector).reshape(1, -1)


def validate_sensor_ranges(sensor_data: Dict[str, Any]) -> Dict[str, Any]:
    """
    Validate sensor readings are within reasonable ranges
    """
    warnings = []

    # 1. Check that all 9 required keys are present
    required_keys = [
        'machine_id', # 'date' is removed
        'sensor_temp', 'sensor_vibration',
        'sensor_pressure', 'sensor_humidity', 'sensor_current',
        'sensor_rotational_speed', 'sensor_torque', 'sensor_wear_level'
    ]
    for key in required_keys:
        if key not in sensor_data:
            warnings.append(f"Missing required feature: {key}")

    if warnings:
        return {"valid": False, "warnings": warnings}

    # 2. Define reasonable ranges (this part is correct)
    ranges = {
        'sensor_temp': (0, 300),
        'sensor_vibration': (0, 50),
        'sensor_pressure': (0, 20),
        'sensor_humidity': (0, 100),
        'sensor_current': (0, 50),
        'sensor_rotational_speed': (0, 5000),
        'sensor_torque': (0, 300),
        'sensor_wear_level': (0, 10)
    }

    # 3. Check the ranges for the 8 sensor values (this part is correct)
    for key, (min_val, max_val) in ranges.items():
        if key in sensor_data:
            value = sensor_data[key]
            if not isinstance(value, (int, float)):
                warnings.append(f"{key} must be a number, not '{value}'")
                continue
            if value < min_val or value > max_val:
                warnings.append(f"{key} value {value} outside normal range [{min_val}, {max_val}]")

    return {
        "valid": len(warnings) == 0,
        "warnings": warnings
    }