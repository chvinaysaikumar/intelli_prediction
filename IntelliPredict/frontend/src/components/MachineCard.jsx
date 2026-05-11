import React from 'react';
import { Activity, Cpu, AlertTriangle, CheckCircle, XCircle } from 'lucide-react';

const MachineCard = ({ machineId, prediction, loading }) => {
    if (loading) {
        return (
            <div className="card animate-pulse">
                <div className="h-6 bg-gray-200 rounded w-1/3 mb-4"></div>
                <div className="space-y-3">
                    <div className="h-4 bg-gray-200 rounded"></div>
                    <div className="h-4 bg-gray-200 rounded w-5/6"></div>
                    <div className="h-4 bg-gray-200 rounded w-4/6"></div>
                </div>
            </div>
        );
    }

    if (!prediction) {
        return (
            <div className="card">
                <p className="text-gray-500">No prediction data available</p>
            </div>
        );
    }

    const getStatusIcon = () => {
        switch (prediction.overallStatus) {
            case 'CRITICAL':
                return <XCircle className="text-red-600" size={24} />;
            case 'WARNING':
            case 'ATTENTION':
                return <AlertTriangle className="text-yellow-600" size={24} />;
            case 'OPERATIONAL':
                return <CheckCircle className="text-green-600" size={24} />;
            default:
                return <Activity className="text-gray-600" size={24} />;
        }
    };

    const getStatusColor = () => {
        switch (prediction.overallStatus) {
            case 'CRITICAL':
                return 'text-red-600 bg-red-50';
            case 'WARNING':
            case 'ATTENTION':
                return 'text-yellow-600 bg-yellow-50';
            case 'OPERATIONAL':
                return 'text-green-600 bg-green-50';
            default:
                return 'text-gray-600 bg-gray-50';
        }
    };

    return (
        <div className="card">
            <div className="flex items-center justify-between mb-6">
                <div className="flex items-center space-x-3">
                    <div className="p-2 bg-primary-100 rounded-lg">
                        <Cpu className="text-primary-600" size={24} />
                    </div>
                    <div>
                        <h3 className="text-lg font-semibold text-gray-800">{machineId}</h3>
                        <p className="text-sm text-gray-500">Overall Machine Status</p>
                    </div>
                </div>
                {getStatusIcon()}
            </div>

            {/* Overall Status */}
            <div className={`p-4 rounded-lg ${getStatusColor()} mb-4`}>
                <div className="flex items-center justify-between">
                    <span className="font-semibold">Status:</span>
                    <span className="font-bold text-lg">{prediction.overallStatus}</span>
                </div>
            </div>

            {/* Key Metrics Grid */}
            <div className="grid grid-cols-3 gap-4 mb-4">
                {/* Failure Prediction */}
                <div className="text-center p-3 bg-gray-50 rounded-lg">
                    <p className="text-xs text-gray-500 mb-1">7-Day Failure</p>
                    <p className={`text-lg font-bold ${
                        prediction.vertexPrediction.willFailIn7Days ? 'text-red-600' : 'text-green-600'
                    }`}>
                        {prediction.vertexPrediction.willFailIn7Days ? 'YES' : 'NO'}
                    </p>
                    <p className="text-xs text-gray-600 mt-1">
                        {(prediction.vertexPrediction.failureProbability * 100).toFixed(1)}% risk
                    </p>
                </div>

                {/* RUL */}
                <div className="text-center p-3 bg-gray-50 rounded-lg">
                    <p className="text-xs text-gray-500 mb-1">Remaining Life</p>
                    <p className="text-lg font-bold text-blue-600">
                        {prediction.rulPrediction.remainingUsefulLifeDays.toFixed(1)}
                    </p>
                    <p className="text-xs text-gray-600 mt-1">days</p>
                </div>

                {/* Anomaly */}
                <div className="text-center p-3 bg-gray-50 rounded-lg">
                    <p className="text-xs text-gray-500 mb-1">Anomaly</p>
                    <p className={`text-lg font-bold ${
                        prediction.anomalyDetection.isAnomaly ? 'text-yellow-600' : 'text-green-600'
                    }`}>
                        {prediction.anomalyDetection.severity}
                    </p>
                    <p className="text-xs text-gray-600 mt-1">
                        {prediction.anomalyDetection.isAnomaly ? 'Detected' : 'Normal'}
                    </p>
                </div>
            </div>

            {/* Recommendation */}
            <div className="mt-4 p-4 bg-blue-50 border border-blue-200 rounded-lg">
                <p className="text-sm font-medium text-blue-800 mb-1">Recommendation:</p>
                <p className="text-sm text-blue-700">{prediction.recommendation}</p>
            </div>

            {/* Timestamp */}
            <div className="mt-4 text-xs text-gray-500 text-right">
                Last updated: {new Date(prediction.timestamp).toLocaleString()}
            </div>
        </div>
    );
};

export default MachineCard;
