#!/bin/bash/

if ! docker info >/dev/null 2>&1; then
  echo "ERROR: Docker engine is not running."
  echo "Please start Docker Desktop / the Docker engine and run this script again."
  exit 1
fi


if ! docker compose version >/dev/null 2>&1; then
  echo "ERROR: 'docker compose' (v2) is not available. Please update Docker."
  exit 1
fi

echo "Downloading images and building the project."
echo "This can take a long time on the first run - Docker logs are shown below."
echo

docker compose pull --ignore-buildable || true
docker compose build --progress=plain

echo
echo "=============================================="
echo " Installation finished successfully!"
echo " Start the project with:  ./run.sh"
echo "=============================================="