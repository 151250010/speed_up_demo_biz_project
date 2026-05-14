#!/bin/bash
set -e

echo "========================================="
echo "  DDD Event-Driven CDC Demo - Starting"
echo "========================================="

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "ERROR: Docker is not running. Please start Docker first."
    exit 1
fi

# Build the application
echo ""
echo "[1/3] Building application with Maven..."
mvn clean package -DskipTests

if [ $? -ne 0 ]; then
    echo "ERROR: Maven build failed!"
    exit 1
fi
echo "Build successful!"

# Start all services
echo ""
echo "[2/3] Starting infrastructure services..."
docker compose up -d mysql redis rocketmq-namesrv rocketmq-broker nacos doris

echo "Waiting for infrastructure to be ready..."
sleep 15

# Start Canal
echo "[3/3] Starting Canal server..."
docker compose up -d canal-server

echo "Waiting for Canal to be ready..."
sleep 10

# Start application
echo "Starting application container..."
docker compose up -d app

echo ""
echo "========================================="
echo "  All services started!"
echo "========================================="
echo ""
echo "Service Ports:"
echo "  Application:      http://localhost:8080"
echo "  MySQL:            localhost:3306"
echo "  Redis:            localhost:6379"
echo "  RocketMQ Console: http://localhost:8081"
echo "  Nacos:            http://localhost:8848/nacos"
echo "  Doris FE (HTTP):  http://localhost:8030"
echo "  Doris BE (JDBC):  localhost:9030"
echo "  Canal:            localhost:11111"
echo ""
echo "To view logs: docker compose logs -f app"
echo "To stop:      ./docker-stop.sh"
echo ""
