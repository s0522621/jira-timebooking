#!/bin/bash
echo "🚀 Starte Jira Time Tracker..."
echo "   → http://localhost:8080"
echo ""

# Browser nach 3s öffnen (gibt Spring Boot Zeit zu starten)
(sleep 3 && open "http://localhost:8080" 2>/dev/null || xdg-open "http://localhost:8080" 2>/dev/null) &

mvn spring-boot:run
