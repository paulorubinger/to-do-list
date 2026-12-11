#!/bin/sh

set -e
cd "$(dirname "$0")"

ROOT_DIR="$(cd ../.. && pwd)"
LOCAL_ENV_FILE="$ROOT_DIR/.env.local"
if [ ! -f "$LOCAL_ENV_FILE" ]; then
    printf '%s\n' "Create $LOCAL_ENV_FILE from .env.local.example and configure local PostgreSQL." >&2
    exit 1
fi

unset DATABASE_URL
set -a
. "$LOCAL_ENV_FILE"
set +a

: "${DATABASE_URL:?Set DATABASE_URL in .env.local}"

./mvnw spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=local"
