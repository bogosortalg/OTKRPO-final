#!/usr/bin/env bash
set -euo pipefail

image=${1:?Pass the Docker image to test}
container=$(docker run --detach --publish 127.0.0.1::8080 "$image" --http)
cleanup() {
  status=$?
  if (( status != 0 )); then docker logs "$container" >&2 || true; fi
  docker rm --force "$container" >/dev/null || true
}
trap cleanup EXIT

address=$(docker port "$container" 8080/tcp)
url="http://$address/solve"
deadline=$((SECONDS + 15))
until curl --silent --max-time 1 --output /dev/null "$url"; do
  if (( SECONDS >= deadline )); then
    echo 'Solver did not respond over HTTP within 15 seconds' >&2
    exit 1
  fi
  sleep 1
done

printf 'POST /solve with coefficients: 1 3 2\n'
response=$(curl --fail-with-body --silent --show-error --max-time 3 \
  --header 'Content-Type: text/plain' --data '1 3 2' \
  --write-out '\n%{http_code}' "$url")
printf 'Response body and status:\n%s\n' "$response"
diff -u <(printf 'D = 1.0\nx1 = -1.0\nx2 = -2.0\n\n200\n') <(printf '%s\n' "$response")
