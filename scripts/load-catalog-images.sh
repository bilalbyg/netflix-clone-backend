#!/usr/bin/env bash
# Downloads the catalog pictures listed in catalog-images/manifest.json, resizes them and uploads them
# to the MinIO bucket catalog-images. The preview videos in previews.json go to catalog-previews unchanged. Needs Node 22 or newer and a running MinIO: `docker compose up -d --wait`.
# The files are NOT committed. Sources and licenses are in the manifests. Running it again is safe.
set -euo pipefail

cd "$(dirname "$0")/catalog-images"
npm ci --silent --no-audit --no-fund
npm start --silent
