import React from 'react';
import {
    AlertTriangle,
    AlertCircle,
    CheckCircle,
    Bell,
    Info,
} from 'lucide-react';

const AlertsPanel = ({ prediction, history }) => {
    const generateAlerts = () => {
        if (!prediction) return [];

        const alerts = [];

        // Extract top-level fields safely (avoids null errors)
        const vertex = prediction.vertexPrediction || {};
        const rul = prediction.rulPrediction || {};
        const anomaly = prediction.anomalyDetection || {};
        const timestamp = prediction.timestamp
            ? new Date(prediction.timestamp)
            : new Date();

        // 🟥 Critical failure alert (AI prediction)
        if (vertex.willFailIn7Days) {
            alerts.push({
                type: 'critical',
                title: 'Critical Failure Risk',
                message: `Machine has ${(vertex.failureProbability * 100).toFixed(
                    1
                )}% probability of failure within 7 days.`,
                icon: AlertCircle,
                timestamp,
            });
        }

        // 🟧 Low RUL warning
        if (rul.remainingUsefulLifeDays !== undefined && rul.remainingUsefulLifeDays < 3) {
            alerts.push({
                type: 'warning',
                title: 'Low Remaining Useful Life',
                message: `Only ${rul.remainingUsefulLifeDays.toFixed(
                    1
                )} days of life remaining.`,
                icon: AlertTriangle,
                timestamp,
            });
        }

        // 🟨 Anomaly detection alerts
        if (anomaly.isAnomaly) {
            alerts.push({
                type: anomaly.severity === 'Critical' ? 'critical' : 'warning',
                title: `${anomaly.severity || 'Anomaly'} Detected`,
                message: 'Unusual sensor readings detected. Inspection recommended.',
                icon: AlertTriangle,
                timestamp,
            });
        }

        // ✅ Default healthy state
        if (alerts.length === 0) {
            alerts.push({
                type: 'success',
                title: 'Normal Operation',
                message: 'All systems are functioning within normal parameters.',
                icon: CheckCircle,
                timestamp,
            });
        }

        return alerts;
    };

    const alerts = generateAlerts();

    const getAlertStyles = (type) => {
        switch (type) {
            case 'critical':
                return {
                    bg: 'bg-red-50',
                    border: 'border-red-200',
                    icon: 'text-red-600',
                    title: 'text-red-800',
                    text: 'text-red-700',
                };
            case 'warning':
                return {
                    bg: 'bg-yellow-50',
                    border: 'border-yellow-200',
                    icon: 'text-yellow-600',
                    title: 'text-yellow-800',
                    text: 'text-yellow-700',
                };
            case 'info':
                return {
                    bg: 'bg-blue-50',
                    border: 'border-blue-200',
                    icon: 'text-blue-600',
                    title: 'text-blue-800',
                    text: 'text-blue-700',
                };
            case 'success':
                return {
                    bg: 'bg-green-50',
                    border: 'border-green-200',
                    icon: 'text-green-600',
                    title: 'text-green-800',
                    text: 'text-green-700',
                };
            default:
                return {
                    bg: 'bg-gray-50',
                    border: 'border-gray-200',
                    icon: 'text-gray-600',
                    title: 'text-gray-800',
                    text: 'text-gray-700',
                };
        }
    };

    return (
        <div className="card">
            {/* Header */}
            <div className="card-header flex items-center space-x-2">
                <Bell className="text-primary-600" size={20} />
                <span>Alerts & Notifications</span>
                <span className="ml-auto badge badge-info">{alerts.length}</span>
            </div>

            {/* Alert Items */}
            <div className="space-y-3">
                {alerts.map((alert, index) => {
                    const styles = getAlertStyles(alert.type);
                    const Icon = alert.icon;
                    return (
                        <div
                            key={index}
                            className={`p-4 rounded-lg border ${styles.bg} ${styles.border}`}
                        >
                            <div className="flex items-start space-x-3">
                                <Icon className={`${styles.icon} mt-0.5`} size={20} />
                                <div className="flex-1">
                                    <h4 className={`font-semibold ${styles.title} mb-1`}>
                                        {alert.title}
                                    </h4>
                                    <p className={`text-sm ${styles.text}`}>{alert.message}</p>
                                    <p className="text-xs text-gray-500 mt-2">
                                        {alert.timestamp.toLocaleString()}
                                    </p>
                                </div>
                            </div>
                        </div>
                    );
                })}
            </div>

            {/* History Summary */}
            {history && history.length > 0 && (
                <div className="mt-6 pt-6 border-t border-gray-200">
                    <h4 className="text-sm font-semibold text-gray-700 mb-3">
                        Recent History Summary
                    </h4>
                    <div className="grid grid-cols-3 gap-4">
                        <div className="text-center p-3 bg-gray-50 rounded-lg">
                            <p className="text-xs text-gray-500 mb-1">Total Predictions</p>
                            <p className="text-2xl font-bold text-gray-800">{history.length}</p>
                        </div>
                        <div className="text-center p-3 bg-yellow-50 rounded-lg">
                            <p className="text-xs text-gray-500 mb-1">Anomalies</p>
                            <p className="text-2xl font-bold text-yellow-600">
                                {history.filter((h) => h.isAnomaly).length}
                            </p>
                        </div>
                        <div className="text-center p-3 bg-red-50 rounded-lg">
                            <p className="text-xs text-gray-500 mb-1">Failure Risks</p>
                            <p className="text-2xl font-bold text-red-600">
                                {history.filter((h) => h.willFailIn7Days).length}
                            </p>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
};

export default AlertsPanel;
