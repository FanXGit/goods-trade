#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

echo "Starting infrastructure..."
docker compose up -d mysql redis

echo "Waiting for MySQL..."
for i in {1..30}; do
  if docker compose exec -T mysql mysqladmin ping -h localhost -proot --silent 2>/dev/null; then
    break
  fi
  sleep 2
done

echo "Running mvn verify..."
mvn -B verify "$@"

echo "Verification completed successfully."
