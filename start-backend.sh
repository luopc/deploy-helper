#!/bin/bash

# Deploy Helper Backend Startup Script

echo "Starting Deploy Helper Backend Service..."

# Set JAVA_HOME if not set
if [ -z "$JAVA_HOME" ]; then
    echo "JAVA_HOME not set, using default Java"
    JAVA_CMD=java
else
    JAVA_CMD="$JAVA_HOME/bin/java"
fi

# Change to service directory
cd "$(dirname "$0")/deploy-service"

# Build the project
echo "Building the project..."
./mvnw clean package -DskipTests

if [ $? -ne 0 ]; then
    echo "Build failed!"
    exit 1
fi

# Find the JAR file
JAR_FILE=$(find target -name "*.jar" | grep -v sources | head -1)

if [ -z "$JAR_FILE" ]; then
    echo "No JAR file found in target directory!"
    exit 1
fi

echo "Starting service with JAR: $JAR_FILE"

# Start the service
$JAVA_CMD -jar "$JAR_FILE" --spring.profiles.active=prod

echo "Deploy Helper Backend Service stopped."