#!/usr/bin/env bash
set -euo pipefail
url="${1:?URL required}"
name="${2:-service}"
retries="${3:-60}"
for ((i=1; i<=retries; i++)); do
  if curl -fsS "$url" >/dev/null; then
    echo "$name is ready: $url"
    exit 0
  fi
  echo "Waiting for $name ($i/$retries)..."
  sleep 2
done
echo "$name did not become ready: $url" >&2
exit 1
