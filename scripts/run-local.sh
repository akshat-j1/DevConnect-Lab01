#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
if [[ ! -f .env.local ]]; then
  echo 'Create .env.local with DB_USERNAME and DB_PASSWORD before starting.' >&2
  exit 1
fi
set -a
source .env.local
set +a
exec bash ./mvnw spring-boot:run
