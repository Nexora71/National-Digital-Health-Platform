#!/bin/sh
set -eu

PORT="${PORT:-80}"
BACKEND_URL="${BACKEND_URL:-http://backend:8081}"
BACKEND_URL="${BACKEND_URL%/}"

RESOLVERS=$(awk '/^nameserver[[:space:]]+/ {
  ip = $2
  if (ip ~ /:/) ip = "[" ip "]"
  print ip
}' /etc/resolv.conf | tr '\n' ' ')
if [ -z "$RESOLVERS" ]; then
  RESOLVERS="1.1.1.1 8.8.8.8"
fi

export PORT BACKEND_URL RESOLVERS

envsubst '${PORT} ${BACKEND_URL} ${RESOLVERS}' \
  < /etc/nginx/templates/default.conf.template \
  > /etc/nginx/conf.d/default.conf

exec "$@"
