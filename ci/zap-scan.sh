#!/usr/bin/env bash
set -euo pipefail
mkdir -p reports/zap
set +e
docker run --rm --network host \
  -v "$PWD/reports/zap:/zap/wrk/:rw" \
  ghcr.io/zaproxy/zaproxy:stable \
  zap-baseline.py \
  -t http://127.0.0.1:8041/courses \
  -r zap-report.html \
  -J zap-report.json \
  -I
status=$?
set -e
echo "$status" > reports/zap/exit-code.txt
# Baseline findings are reported and archived; they do not block CI by default.
exit 0
