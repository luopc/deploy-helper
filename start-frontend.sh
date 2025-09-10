#!/bin/bash

# Deploy Helper Frontend Startup Script

echo "Starting Deploy Helper Frontend..."

# Change to UI directory
cd "$(dirname "$0")/deploy-ui"

# Check if node_modules exists
if [ ! -d "node_modules" ]; then
    echo "Installing dependencies..."
    npm install
fi

# Build the frontend for production
echo "Building frontend for production..."
npm run build

if [ $? -ne 0 ]; then
    echo "Frontend build failed!"
    exit 1
fi

echo "Frontend built successfully!"
echo "Build files are available in: $(pwd)/dist"
echo ""
echo "To serve the frontend, you can:"
echo "1. Use a web server to serve the 'dist' directory"
echo "2. Or run 'npm run preview' for a local preview server"
echo ""

# Optionally start preview server
read -p "Do you want to start the preview server? (y/n): " -n 1 -r
echo
if [[ $REPLY =~ ^[Yy]$ ]]; then
    echo "Starting preview server..."
    npm run preview
fi