#!/usr/bin/env bash
# =========================================================
# Development Launch Script: Cloud Video Review Portal
# =========================================================

set -e

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

echo "================================================="
echo "  🚀 Starting Video Asset & Review Portal"
echo "================================================="

# Check FFmpeg installation
if ! command -v ffmpeg &> /dev/null; then
    echo "⚠️  Warning: FFmpeg is not detected in PATH."
    echo "   Install it via Homebrew: brew install ffmpeg"
fi

# Function to kill background jobs on script exit
cleanup() {
    echo ""
    echo "🛑 Shutting down development servers..."
    kill $(jobs -p) 2>/dev/null || true
}
trap cleanup EXIT INT TERM

# Start Spring Boot Backend
echo "📦 Starting Spring Boot Application (Port 8080)..."
cd "$PROJECT_ROOT"
mvn spring-boot:run -Dnet.bytebuddy.experimental=true &

# Start Vite Frontend (Hot Module Replacement)
echo "🎨 Starting Vite React Dev Server (Port 5173)..."
cd "$PROJECT_ROOT/src/main/frontend"
npm run dev &

echo ""
echo "✅ Application running:"
echo "   - Unified App (API + Static UI): http://localhost:8080"
echo "   - Vite React HMR Dev Server:    http://localhost:5173"
echo "   - H2 In-Memory Database:        http://localhost:8080/h2-console"
echo ""
echo "Press Ctrl+C to stop services."
wait
