import React, { useState } from 'react';
import Dashboard from './pages/Dashboard';
import Header from './components/Header';

// Error Boundary Component
class ErrorBoundary extends React.Component {
    state = { hasError: false };

    static getDerivedStateFromError(error) {
        return { hasError: true };
    }

    componentDidCatch(error, info) {
        console.error("Error occurred:", error, info);
    }

    render() {
        if (this.state.hasError) {
            return <h1>Something went wrong. Please try again later.</h1>;
        }

        return this.props.children;
    }
}

function App() {
    const [selectedMachine, setSelectedMachine] = useState('MACHINE-001');

    return (
        <div className="min-h-screen bg-gradient-to-br from-gray-50 to-gray-100">
            <Header
                selectedMachine={selectedMachine}
                onMachineChange={setSelectedMachine}
            />
            <main className="container mx-auto px-4 py-6">
                <ErrorBoundary>
                    <Dashboard machineId={selectedMachine} />
                </ErrorBoundary>
            </main>
        </div>
    );
}

export default App;
