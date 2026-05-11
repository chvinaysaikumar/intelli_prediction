#!/bin/bash
# ===========================================================
# IntelliPredict Local Startup Script
# Author: Vinay Sai Kumar Chirumamilla
# Description:
#   Runs ML Service (FastAPI), Backend (Spring Boot),
#   and Frontend (React + Vite) locally — no Docker required.
# ===========================================================

echo "🚀 Starting IntelliPredict locally..."

# --- Step 1: Start ML Service --------------------------------------------
echo "🧠 Starting FastAPI ML Service..."
cd ml-service || exit
source venv/bin/activate 2>/dev/null || echo "⚠️ No venv found — skipping activate."
gnome-terminal -- bash -c "uvicorn app.main:app --reload; exec bash"

# --- Step 2: Start Spring Boot Backend -----------------------------------
echo "⚙️ Starting Spring Boot Backend..."
cd ../backend || exit
gnome-terminal -- bash -c "mvn spring-boot:run; exec bash"

# --- Step 3: Start Frontend Dashboard ------------------------------------
echo "💻 Starting Frontend Dashboard..."
cd ../frontend || exit
gnome-terminal -- bash -c "npm run dev; exec bash"

echo "✅ All services launched successfully!"
echo "------------------------------------------------------------"
echo "🌐 ML Service:   http://localhost:8000"
echo "⚙️  Backend:      http://localhost:8080"
echo "💻 Frontend:     http://localhost:3001"
echo "------------------------------------------------------------"
echo "To stop all services, close the opened terminals or use Ctrl+C."
