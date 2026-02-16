#!/bin/bash

# Insurance Platform Backend - Quick Start Script

echo "============================================"
echo "Insurance Sales Platform - Backend Setup"
echo "============================================"
echo ""

# Check Java version
echo "Checking Java version..."
if command -v java &> /dev/null; then
    JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
    echo "✓ Java version: $JAVA_VERSION"
    if [ "$JAVA_VERSION" -lt 17 ]; then
        echo "❌ Java 17 or higher is required. Current version: $JAVA_VERSION"
        exit 1
    fi
else
    echo "❌ Java is not installed. Please install Java 17 or higher."
    exit 1
fi

# Check Maven
echo "Checking Maven..."
if command -v mvn &> /dev/null; then
    echo "✓ Maven is installed"
else
    echo "❌ Maven is not installed. Please install Maven 3.6 or higher."
    exit 1
fi

# Check PostgreSQL
echo "Checking PostgreSQL..."
if command -v psql &> /dev/null; then
    echo "✓ PostgreSQL client is installed"
else
    echo "⚠ PostgreSQL client not found. Make sure PostgreSQL is running."
fi

echo ""
echo "Building the project..."
cd backend
mvn clean install -DskipTests

if [ $? -eq 0 ]; then
    echo ""
    echo "✓ Build successful!"
    echo ""
    echo "To run the application:"
    echo "  mvn spring-boot:run -pl backend-api"
    echo ""
    echo "Or with specific profile:"
    echo "  mvn spring-boot:run -pl backend-api -Dspring-boot.run.profiles=dev"
    echo ""
    echo "API will be available at:"
    echo "  http://localhost:8080"
    echo "  Swagger UI: http://localhost:8080/swagger-ui.html"
    echo ""
else
    echo ""
    echo "❌ Build failed. Please check the error messages above."
    exit 1
fi
