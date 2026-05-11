import React, { useState, useEffect } from "react";
import { backendAPI } from "../api/backend";
import MachineCard from "../components/MachineCard";
import SensorInput from "../components/SensorInput";
import Charts from "../components/Charts";
import AlertsPanel from "../components/AlertsPanel";
import { RefreshCw, Download, AlertCircle } from "lucide-react";

const Dashboard = ({ machineId }) => {
    const [prediction, setPrediction] = useState(null);
    const [history, setHistory] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);

    // --- FIX: Store only the sensorData part for refresh ---
    const [lastSentSensorData, setLastSentSensorData] = useState(null);

    useEffect(() => {
        if (machineId) {
            fetchHistory();
            // Clear prediction when machine changes
            setPrediction(null);
            setError(null);
            setLastSentSensorData(null);
        }
    }, [machineId]);

    // Fetch prediction history
    const fetchHistory = async () => {
        try {
            const data = await backendAPI.getMachineHistory(machineId);
            setHistory(data);
        } catch (error) {
            console.error("Failed to fetch history:", error);
        }
    };

    // Handle prediction request
    // 'payloadFromInput' is the { machineId: "...", sensorData: { ... } } object
    // sent by SensorInput.jsx
    const handlePredict = async (payloadFromInput) => {
        setLoading(true);
        setError(null);

        // --- FIX: Store only the sensorData part ---
        setLastSentSensorData(payloadFromInput.sensorData);

        try {
            // --- FIX: Pass the full payload object directly ---
            // This uses Case 1 of backendAPI.getPrediction
            const result = await backendAPI.getPrediction(payloadFromInput);
            setPrediction(result);

            // Refresh history after prediction
            await fetchHistory();
        } catch (error) {
            console.error("Prediction failed:", error);

            const errMsg =
                error.response?.data?.message ||
                error.response?.data?.error ||
                "Failed to get prediction. Please check if backend services are running.";

            setError(errMsg);
        } finally {
            setLoading(false);
        }
    };

    // Refresh button handler
    const handleRefresh = () => {
        // --- FIX: Use the stored sensorData ---
        if (lastSentSensorData) {
            // Rebuild the full payload structure for the API call
            const payload = {
                machineId: machineId || "MACHINE-001",
                sensorData: {
                    ...lastSentSensorData, // Use the last sent sensor values
                    date: new Date().toISOString().split('T')[0], // Update the date
                }
            };
            handlePredict(payload); // Call handlePredict with the new payload
        }
    };

    // Export prediction result as JSON
    const handleExport = () => {
        if (!prediction) return;
        // ... (this function is correct) ...
        const dataStr = JSON.stringify(prediction, null, 2);
        const blob = new Blob([dataStr], { type: "application/json" });
        const url = URL.createObjectURL(blob);
        const link = document.createElement("a");
        link.href = url;
        link.download = `prediction-${machineId}-${Date.now()}.json`;
        link.click();
        URL.revokeObjectURL(url); // Clean up the object URL
    };

    return (
        <div className="space-y-6">
            {/* Header Actions */}
            <div className="flex items-center justify-between">
                <div>
                    <h2 className="text-2xl font-bold text-gray-800">
                        Machine Health Dashboard
                    </h2>
                    <p className="text-gray-600 mt-1">
                        Real-time predictive maintenance monitoring for {machineId}
                    </p>
                </div>

                <div className="flex space-x-2">
                    <button
                        onClick={handleRefresh}
                        // --- FIX: Disable based on lastSentSensorData ---
                        disabled={loading || !lastSentSensorData}
                        className="btn btn-secondary flex items-center space-x-2"
                    >
                        <RefreshCw size={18} className={loading ? "animate-spin" : ""} />
                        <span>Refresh</span>
                    </button>

                    <button
                        onClick={handleExport}
                        disabled={!prediction}
                        className="btn btn-primary flex items-center space-x-2"
                    >
                        <Download size={18} />
                        <span>Export</span>
                    </button>
                </div>
            </div>

            {/* Error Message */}
            {error && (
                <div className="bg-red-50 border border-red-200 rounded-lg p-4 flex items-start space-x-3">
                    <AlertCircle className="text-red-600 mt-0.5" size={20} />
                    <div className="flex-1">
                        <h4 className="font-semibold text-red-800">Error</h4>
                        <p className="text-sm text-red-700">{error}</p>
                    </div>
                </div>
            )}

            {/* Main Layout */}
            <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
                {/* Left Column - Sensor Input */}
                <div className="lg:col-span-1">
                    <SensorInput
                        machineId={machineId}
                        onPredict={handlePredict} // Passes the full payload to handlePredict
                        loading={loading}
                    />
                </div>

                {/* Right Column - Results */}
                <div className="lg:col-span-2 space-y-6">
                    <MachineCard
                        machineId={machineId}
                        prediction={prediction}
                        loading={loading}
                    />
                    <AlertsPanel prediction={prediction} history={history} />
                </div>
            </div>

            {/* Charts Section */}
            {/* --- FIX: Pass only the sensorData part --- */}
            {lastSentSensorData && (
                <Charts sensorData={lastSentSensorData} history={history} />
            )}

            {/* Instructions for First-Time Users */}
            {!prediction && !loading && (
                <div className="card bg-blue-50 border-blue-200">
                    <div className="flex items-start space-x-3">
                        <AlertCircle className="text-blue-600 mt-1" size={24} />
                        <div>
                            <h3 className="font-semibold text-blue-800 mb-2">
                                Welcome to IntelliPredict! 👋
                            </h3>
                            <p className="text-blue-700 mb-3">
                                Get started by entering sensor readings or selecting a preset,
                                then click <strong>"Run Prediction"</strong> to analyze machine
                                health.
                            </p>
                            <ul className="text-sm text-blue-600 space-y-1 list-disc list-inside">
                                <li>Adjust sensor values using sliders or input fields</li>
                                <li>Use quick presets to test different scenarios</li>
                                <li>
                                    View comprehensive AI-powered predictions and recommendations
                                </li>
                                <li>Monitor trends and historical data</li>
                            </ul>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
};

export default Dashboard;


