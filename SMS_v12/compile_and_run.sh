#!/bin/bash
echo "======================================================"
echo " Student Management System v3.1 — EST Sidi Bennour"
echo "======================================================"
if ! command -v javac &>/dev/null; then
    echo "[ERROR] javac not found. Install JDK 11+"
    exit 1
fi
echo "Java: $(javac -version 2>&1)"
mkdir -p out
echo "Compiling 24 source files..."
javac -encoding UTF-8 -d out src/*.java || { echo "[FAILED]"; exit 1; }
echo "[OK] Default login: admin / admin123"
echo "Data: ~/.sms_data/  (students.json + users_data.csv)"
java -cp out Main
