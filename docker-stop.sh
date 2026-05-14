#!/bin/bash
set -e

echo "========================================="
echo "  DDD Event-Driven CDC Demo - Stopping"
echo "========================================="

echo "Stopping all services..."
docker compose down

echo ""
echo "All services stopped."
echo "To remove volumes: docker compose down -v"
