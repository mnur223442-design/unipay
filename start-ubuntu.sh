#!/bin/bash
# UniPay System - Ubuntu Start Script

echo "================================"
echo "  UniPay System - Ubuntu Setup"
echo "================================"
echo ""

# Check if XAMPP MySQL is running on port 3307
echo "1️⃣  Verifying XAMPP MySQL (port 3307)..."
if nc -z localhost 3307 2>/dev/null; then
    echo "   ✅ MySQL is running on port 3307"
else
    echo "   ❌ MySQL is NOT running on port 3307"
    echo "   Please start XAMPP and ensure MySQL is on port 3307"
    exit 1
fi
echo ""

# Start Backend
echo "2️⃣  Starting Backend Server..."
echo "   Command: cd /home/assaduzzaman/Desktop/Junel/Unipay && gradle run"
echo ""
cd /home/assaduzzaman/Desktop/Junel/Unipay
gradle run &
BACKEND_PID=$!
echo "   Backend PID: $BACKEND_PID"
sleep 5

# Check if backend is running
echo "3️⃣  Verifying Backend..."
if curl -s http://localhost:8080/api/health | grep -q "success"; then
    echo "   ✅ Backend is running on http://localhost:8080"
else
    echo "   ❌ Backend failed to start"
    kill $BACKEND_PID
    exit 1
fi
echo ""

# Start Frontend
echo "4️⃣  Starting Frontend Server..."
echo "   Command: cd frontend && npm run dev"
echo ""
cd /home/assaduzzaman/Desktop/Junel/Unipay/frontend
npm run dev &
FRONTEND_PID=$!
echo "   Frontend PID: $FRONTEND_PID"
sleep 3

echo ""
echo "================================"
echo "  ✅ UniPay System Ready"
echo "================================"
echo ""
echo "📍 Access the application at:"
echo "   Frontend: http://localhost:5173"
echo "   Backend:  http://localhost:8080"
echo ""
echo "🛑 To stop servers:"
echo "   kill $BACKEND_PID   # Stop backend"
echo "   kill $FRONTEND_PID  # Stop frontend"
echo ""
