import React, { useState, useEffect } from 'react';
import { Activity, Settings, Bell, RefreshCw } from 'lucide-react';
import { backendAPI } from '../api/backend';

const Header = ({ selectedMachine, onMachineChange }) => {
    const [machines, setMachines] = useState([]);
    const [systemHealth, setSystemHealth] = useState(null);
    const [loading, setLoading] = useState(false);

    useEffect(() => {
        fetchMachines();
        fetchSystemHealth();

        // Refresh health every 30 seconds
        const interval = setInterval(fetchSystemHealth, 30000);
        return () => clearInterval(interval);
    }, []);

    const fetchMachines = async () => {
        try {
            const data = await backendAPI.getAllMachines();
            setMachines(data);
        } catch (error) {
            console.error('Failed to fetch machines:', error);
        }
    };

    const fetchSystemHealth = async () => {
        try {
            const health = await backendAPI.getSystemHealth();
            setSystemHealth(health);
        } catch (error) {
            console.error('Failed to fetch system health:', error);
        }
    };

    const getHealthStatusColor = () => {
        if (!systemHealth) return 'bg-gray-500';
        return systemHealth.status === 'HEALTHY' ? 'bg-green-500' : 'bg-yellow-500';
    };

    return (
        <header className="bg-white shadow-md border-b border-gray-200">
            <div className="container mx-auto px-4 py-4">
                <div className="flex items-center justify-between">
                    {/* Logo and Title */}
                    <div className="flex items-center space-x-3">
                        <div className="bg-primary-600 p-2 rounded-lg">
                            <Activity className="text-white" size={28} />
                        </div>
                        <div>
                            <h1 className="text-2xl font-bold text-gray-800">IntelliPredict</h1>
                            <p className="text-sm text-gray-500">AI-Powered Predictive Maintenance</p>
                        </div>
                    </div>

                    {/* Machine Selector */}
                    <div className="flex items-center space-x-4">
                        <div className="flex items-center space-x-2">
                            <label className="text-sm font-medium text-gray-700">Machine:</label>
                            <select
                                value={selectedMachine}
                                onChange={(e) => onMachineChange(e.target.value)}
                                className="px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
                            >
                                {machines.length > 0 ? (
                                    machines.map((machine) => (
                                        <option key={machine.id} value={machine.machineId}>
                                            {machine.machineName} ({machine.machineId})
                                        </option>
                                    ))
                                ) : (
                                    <option value="MACHINE-001">MACHINE-001</option>
                                )}
                            </select>
                        </div>

                        {/* System Health Indicator */}
                        <div className="flex items-center space-x-2 px-3 py-2 bg-gray-100 rounded-lg">
                            <div className={`w-2 h-2 rounded-full ${getHealthStatusColor()} animate-pulse`}></div>
                            <span className="text-sm text-gray-700">
                {systemHealth?.status || 'Checking...'}
              </span>
                        </div>

                        {/* Action Buttons */}
                        <button
                            onClick={fetchSystemHealth}
                            disabled={loading}
                            className="p-2 text-gray-600 hover:text-primary-600 hover:bg-gray-100 rounded-lg transition-colors"
                            title="Refresh"
                        >
                            <RefreshCw size={20} className={loading ? 'animate-spin' : ''} />
                        </button>

                        <button
                            className="p-2 text-gray-600 hover:text-primary-600 hover:bg-gray-100 rounded-lg transition-colors relative"
                            title="Notifications"
                        >
                            <Bell size={20} />
                            <span className="absolute top-1 right-1 w-2 h-2 bg-red-500 rounded-full"></span>
                        </button>

                        <button
                            className="p-2 text-gray-600 hover:text-primary-600 hover:bg-gray-100 rounded-lg transition-colors"
                            title="Settings"
                        >
                            <Settings size={20} />
                        </button>
                    </div>
                </div>
            </div>
        </header>
    );
};

export default Header;
