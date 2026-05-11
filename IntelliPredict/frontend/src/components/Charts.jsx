import React from 'react';
import { LineChart, Line, BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer } from 'recharts';
import { TrendingUp, Activity } from 'lucide-react';

const Charts = ({ sensorData, history }) => {
    // Prepare current sensor data for bar chart
    const currentData = [
        { name: 'Air Temp', value: sensorData?.airTemperature || 0, unit: 'K', fill: '#3b82f6' },
        { name: 'Process Temp', value: sensorData?.processTemperature || 0, unit: 'K', fill: '#ef4444' },
        { name: 'RPM', value: (sensorData?.rotationalSpeed || 0) / 10, unit: 'x10 RPM', fill: '#8b5cf6' },
        { name: 'Torque', value: sensorData?.torque || 0, unit: 'Nm', fill: '#eab308' },
        { name: 'Tool Wear', value: sensorData?.toolWear || 0, unit: 'min', fill: '#22c55e' },
    ];

    // Prepare historical trend data
    const trendData = history?.slice(-10).map((record, index) => ({
        index: index + 1,
        airTemp: record.airTemperature,
        processTemp: record.processTemperature,
        rul: record.remainingUsefulLifeDays,
        anomalyScore: Math.abs(record.anomalyScore * 100),
    })) || [];

    const CustomTooltip = ({ active, payload, label }) => {
        if (active && payload && payload.length) {
            return (
                <div className="bg-white p-3 border border-gray-200 rounded-lg shadow-lg">
                    <p className="font-semibold text-gray-800">{label}</p>
                    {payload.map((entry, index) => (
                        <p key={index} style={{ color: entry.color }} className="text-sm">
                            {entry.name}: {entry.value.toFixed(2)} {entry.unit || ''}
                        </p>
                    ))}
                </div>
            );
        }
        return null;
    };

    return (
        <div className="space-y-6">
            {/* Current Sensor Readings */}
            <div className="card">
                <div className="card-header flex items-center space-x-2">
                    <Activity className="text-primary-600" size={20} />
                    <span>Current Sensor Readings</span>
                </div>

                <ResponsiveContainer width="100%" height={300}>
                    <BarChart data={currentData}>
                        <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />
                        <XAxis dataKey="name" tick={{ fill: '#6b7280', fontSize: 12 }} />
                        <YAxis tick={{ fill: '#6b7280', fontSize: 12 }} />
                        <Tooltip content={<CustomTooltip />} />
                        <Bar dataKey="value" radius={[8, 8, 0, 0]}>
                            {currentData.map((entry, index) => (
                                <Bar key={`bar-${index}`} dataKey="value" fill={entry.fill} />
                            ))}
                        </Bar>
                    </BarChart>
                </ResponsiveContainer>
            </div>

            {/* Historical Trends */}
            {trendData.length > 0 && (
                <div className="card">
                    <div className="card-header flex items-center space-x-2">
                        <TrendingUp className="text-primary-600" size={20} />
                        <span>Historical Trends (Last 10 Predictions)</span>
                    </div>

                    <div className="space-y-6">
                        {/* Temperature Trend */}
                        <div>
                            <p className="text-sm font-medium text-gray-700 mb-2">Temperature Trends</p>
                            <ResponsiveContainer width="100%" height={200}>
                                <LineChart data={trendData}>
                                    <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />
                                    <XAxis dataKey="index" tick={{ fill: '#6b7280', fontSize: 12 }} />
                                    <YAxis tick={{ fill: '#6b7280', fontSize: 12 }} />
                                    <Tooltip content={<CustomTooltip />} />
                                    <Legend />
                                    <Line
                                        type="monotone"
                                        dataKey="airTemp"
                                        stroke="#3b82f6"
                                        strokeWidth={2}
                                        dot={{ r: 4 }}
                                        name="Air Temp (K)"
                                    />
                                    <Line
                                        type="monotone"
                                        dataKey="processTemp"
                                        stroke="#ef4444"
                                        strokeWidth={2}
                                        dot={{ r: 4 }}
                                        name="Process Temp (K)"
                                    />
                                </LineChart>
                            </ResponsiveContainer>
                        </div>

                        {/* RUL and Anomaly Trend */}
                        <div>
                            <p className="text-sm font-medium text-gray-700 mb-2">RUL & Anomaly Score</p>
                            <ResponsiveContainer width="100%" height={200}>
                                <LineChart data={trendData}>
                                    <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />
                                    <XAxis dataKey="index" tick={{ fill: '#6b7280', fontSize: 12 }} />
                                    <YAxis tick={{ fill: '#6b7280', fontSize: 12 }} />
                                    <Tooltip content={<CustomTooltip />} />
                                    <Legend />
                                    <Line
                                        type="monotone"
                                        dataKey="rul"
                                        stroke="#22c55e"
                                        strokeWidth={2}
                                        dot={{ r: 4 }}
                                        name="RUL (days)"
                                    />
                                    <Line
                                        type="monotone"
                                        dataKey="anomalyScore"
                                        stroke="#f59e0b"
                                        strokeWidth={2}
                                        dot={{ r: 4 }}
                                        name="Anomaly Score (%)"
                                    />
                                </LineChart>
                            </ResponsiveContainer>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
};

export default Charts;
