#!/bin/bash/

URL="http://localhost:3000"


if ! docker info >/dev/null 2>&1; then
  echo "ERROR: Docker engine is not running."
  echo "Please start Docker Desktop / the Docker engine and run this script again."
  exit 1
fi

docker compose up --build
