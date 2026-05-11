import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api/v1';

const api = axios.create({
    baseURL: API_BASE_URL,
    headers: { 'Content-Type': 'application/json' },
    timeout: 30000,
});

// ======================================================
// 🔹 Request + Response Logging
// ======================================================
api.interceptors.request.use(
    (config) => {
        console.log(`API Request: ${config.method?.toUpperCase()} ${config.url}`, config.data ?? '');
        return config;
    },
    (error) => Promise.reject(error)
);

api.interceptors.response.use(
    (response) => {
        console.log(`API Response: ${response.status} ${response.config.url}`);
        return response;
    },
    (error) => {
        console.error('API Error:', error.response?.data || error.message);
        return Promise.reject(error);
    }
);

// ======================================================
// ✅ Unified API Service Layer
// ======================================================
export const backendAPI = {
    // ------------------------------------------------------
    // 🔹 Prediction endpoint
    // ------------------------------------------------------
    /**
     * Handles both:
     *   backendAPI.getPrediction(payload)
     *   backendAPI.getPrediction(machineId, sensorData)
     */
    getPrediction: async (arg1, arg2) => {
        let payload = {};

        // Case 1: Full payload object directly passed
        if (typeof arg1 === 'object' && arg2 === undefined) {
            payload = arg1;
        }
        // Case 2: machineId + sensorData passed separately
        else {
            const machineId = arg1;
            const sensorData = arg2 || {};

            payload = {
                machineId,
                sensorData: {
                    date: sensorData.date || new Date().toISOString().split('T')[0],
                    sensorTemp: parseFloat(sensorData.sensorTemp ?? 0),
                    sensorVibration: parseFloat(sensorData.sensorVibration ?? 0),
                    sensorPressure: parseFloat(sensorData.sensorPressure ?? 0),
                    sensorHumidity: parseFloat(sensorData.sensorHumidity ?? 0),
                    sensorCurrent: parseFloat(sensorData.sensorCurrent ?? 0),
                    sensorRotationalSpeed: parseFloat(sensorData.sensorRotationalSpeed ?? 0),
                    sensorTorque: parseFloat(sensorData.sensorTorque ?? 0),
                    sensorWearLevel: parseFloat(sensorData.sensorWearLevel ?? 0),
                },
            };
        }

        console.log('📤 Final Payload Sent to Backend:', payload);
        const response = await api.post('/predictions', payload);
        return response.data;
    },

    // ------------------------------------------------------
    // 🔹 Machine endpoints
    // ------------------------------------------------------
    getAllMachines: async () => (await api.get('/machines')).data,
    getMachine: async (machineId) => (await api.get(`/machines/${machineId}`)).data,
    createMachine: async (machineData) => (await api.post('/machines', machineData)).data,
    updateMachine: async (machineId, machineData) => (await api.put(`/machines/${machineId}`, machineData)).data,
    deleteMachine: async (machineId) => (await api.delete(`/machines/${machineId}`)).data,

    // ------------------------------------------------------
    // 🔹 History endpoints
    // ------------------------------------------------------
    getMachineHistory: async (machineId) => (await api.get(`/history/${machineId}`)).data,
    getAnomalyCount: async (machineId) => (await api.get(`/history/${machineId}/anomalies/count`)).data,

    // ------------------------------------------------------
    // 🔹 Health endpoint
    // ------------------------------------------------------
    getSystemHealth: async () => (await api.get('/health')).data,
};

export default api;
