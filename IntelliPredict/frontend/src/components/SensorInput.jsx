import React, { useState } from "react";
import {
    Thermometer,
    Activity,
    Wind,
    Droplets,
    Battery,
    Gauge,
    Zap,
    Wrench,
    Play,
    Loader,
} from "lucide-react";

const SensorInput = ({ machineId, onPredict, loading }) => {
    // --- THIS IS THE INITIAL SENSOR DATA (8 FIELDS) ---
    const defaultSensorData = {
        sensorTemp: 298.1,
        sensorVibration: 2.5,
        sensorPressure: 5.2,
        sensorHumidity: 45.0,
        sensorCurrent: 2.1,
        sensorRotationalSpeed: 1551,
        sensorTorque: 42.8,
        sensorWearLevel: 0,
    };

    // This state only holds the 8 sensor values
    const [sensorData, setSensorData] = useState(defaultSensorData);

    // Handle value change
    const handleChange = (field, value) => {
        setSensorData({
            ...sensorData,
            [field]: parseFloat(value) || 0,
        });
    };

    // Reset to defaults
    const handleReset = () => {
        setSensorData(defaultSensorData);
    };

    // Submit payload
    const handleSubmit = (e) => {
        e.preventDefault();

        // --- THIS IS THE FIX ---
        // This payload structure MUST match your 'PredictionRequest.java' DTO
        // { machineId: "...", sensorData: { ... } }

        const payload = {
            machineId: machineId || "MACHINE-001", // Top-level machineId

            sensorData: { // Top-level sensorData object
                // Add the 'date' field *at the time of submission*
                date: new Date().toISOString().split('T')[0], // e.g., "2025-10-30"

                // Spread the 8 sensor values from state
                ...sensorData,
            },
        };

        console.log("📤 Sending Payload:", payload);
        // This payload will now be correctly handled by
        // 'backendAPI.getPrediction(payload)' (Case 1)
        onPredict(payload);
    };

    // Input configuration
    const inputFields = [
        {
            name: "sensorTemp",
            label: "Temperature",
            icon: Thermometer,
            unit: "K",
            min: 250,
            max: 400,
            step: 0.1,
            color: "text-blue-600",
            bgColor: "bg-blue-50",
        },
        {
            name: "sensorVibration",
            label: "Vibration",
            icon: Activity,
            unit: "mm/s",
            min: 0,
            max: 10,
            step: 0.1,
            color: "text-pink-600",
            bgColor: "bg-pink-50",
        },
        {
            name: "sensorPressure",
            label: "Pressure",
            icon: Wind,
            unit: "bar",
            min: 0,
            max: 20,
            step: 0.1,
            color: "text-cyan-600",
            bgColor: "bg-cyan-50",
        },
        {
            name: "sensorHumidity",
            label: "Humidity",
            icon: Droplets,
            unit: "%",
            min: 0,
            max: 100,
            step: 0.1,
            color: "text-teal-600",
            bgColor: "bg-teal-50",
        },
        {
            name: "sensorCurrent",
            label: "Current",
            icon: Battery,
            unit: "A",
            min: 0,
            max: 10,
            step: 0.1,
            color: "text-amber-600",
            bgColor: "bg-amber-50",
        },
        {
            name: "sensorRotationalSpeed",
            label: "Rotational Speed",
            icon: Gauge,
            unit: "RPM",
            min: 0,
            max: 3000,
            step: 1,
            color: "text-purple-600",
            bgColor: "bg-purple-50",
        },
        {
            name: "sensorTorque",
            label: "Torque",
            icon: Zap,
            unit: "Nm",
            min: 0,
            max: 100,
            step: 0.1,
            color: "text-yellow-600",
            bgColor: "bg-yellow-50",
        },
        {
            name: "sensorWearLevel",
            label: "Wear Level",
            icon: Wrench,
            unit: "min",
            min: 0,
            max: 300,
            step: 1,
            color: "text-green-600",
            bgColor: "bg-green-50",
        },
    ];

    return (
        <div className="card">
            <div className="card-header flex items-center justify-between">
                <span className="font-semibold text-gray-800">Sensor Input</span>
                <button
                    type="button"
                    onClick={handleReset}
                    className="text-sm text-gray-600 hover:text-gray-800"
                    disabled={loading}
                >
                    Reset to Default
                </button>
            </div>

            <form onSubmit={handleSubmit} className="space-y-4">
                {inputFields.map((field) => {
                    const Icon = field.icon;
                    return (
                        <div key={field.name} className="space-y-2">
                            <label className="flex items-center justify-between text-sm font-medium text-gray-700">
                <span className="flex items-center space-x-2">
                  <Icon className={field.color} size={18} />
                  <span>{field.label}</span>
                </span>
                                <span className={`text-lg font-semibold ${field.color}`}>
                  {sensorData[field.name]} {field.unit}
                </span>
                            </label>

                            <div className="flex items-center space-x-3">
                                <input
                                    type="range"
                                    min={field.min}
                                    max={field.max}
                                    step={field.step}
                                    value={sensorData[field.name]}
                                    onChange={(e) => handleChange(field.name, e.target.value)}
                                    className="flex-1 h-2 bg-gray-200 rounded-lg appearance-none cursor-pointer"
                                    disabled={loading}
                                />
                                <input
                                    type="number"
                                    min={field.min}
                                    max={field.max}
                                    step={field.step}
                                    value={sensorData[field.name]}
                                    onChange={(e) => handleChange(field.name, e.target.value)}
                                    className="w-24 px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
                                    disabled={loading}
                                />
                            </div>

                            {/* Visual indicator bar */}
                            <div className={`h-1 rounded-full ${field.bgColor}`}>
                                <div
                                    className={`h-full rounded-full ${field.color.replace(
                                        "text",
                                        "bg"
                                    )} transition-all duration-300`}
                                    style={{
                                        width: `${
                                            ((sensorData[field.name] - field.min) /
                                                (field.max - field.min)) *
                                            100
                                        }%`,
                                    }}
                                ></div>
                            </div>
                        </div>
                    );
                })}

                <button
                    type="submit"
                    disabled={loading}
                    className={`w-full btn btn-primary flex items-center justify-center space-x-2 py-3 text-lg ${
                        loading ? "opacity-50 cursor-not-allowed" : ""
                    }`}
                >
                    {loading ? (
                        <>
                            <Loader className="animate-spin" size={20} />
                            <span>Analyzing...</span>
                        </>
                    ) : (
                        <>
                            <Play size={20} />
                            <span>Run Prediction</span>
                        </>
                    )}
                </button>
            </form>

            {/* Quick Presets */}
            <div className="mt-6 pt-6 border-t border-gray-200">
                <p className="text-sm font-medium text-gray-700 mb-3">Quick Presets:</p>
                <div className="grid grid-cols-3 gap-2">
                    <button
                        onClick={() => setSensorData(defaultSensorData)}
                        className="btn btn-secondary text-sm py-2"
                        disabled={loading}
                    >
                        Normal
                    </button>
                    <button
                        onClick={() =>
                            setSensorData({
                                ...sensorData,
                                sensorTemp: 310.0,
                                sensorVibration: 4.5,
                                sensorPressure: 8.5,
                                sensorHumidity: 65.0,
                                sensorCurrent: 4.0,
                                sensorRotationalSpeed: 2500,
                                sensorTorque: 65.0,
                                sensorWearLevel: 150,
                            })
                        }
                        className="btn btn-secondary text-sm py-2"
                        disabled={loading}
                    >
                        Warning
                    </button>
                    <button
                        onClick={() =>
                            setSensorData({
                                ...sensorData,
                                sensorTemp: 325.0,
                                sensorVibration: 8.0,
                                sensorPressure: 12.0,
                                sensorHumidity: 85.0,
                                sensorCurrent: 6.5,
                                sensorRotationalSpeed: 2800,
                                sensorTorque: 80.0,
                                sensorWearLevel: 250,
                            })
                        }
                        className="btn btn-secondary text-sm py-2"
                        disabled={loading}
                    >
                        Critical
                    </button>
                </div>
            </div>
        </div>
    );
};

export default SensorInput;
