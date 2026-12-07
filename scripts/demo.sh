#!/usr/bin/env bash
# Demo script: full Order API flow in 1 minute. Requires the API running on localhost:8080.
# Usage: ./scripts/demo.sh
set -e
BASE="${BASE_URL:-http://localhost:8080}"

echo "== Login as admin =="
TOKEN=$(curl -s -X POST "$BASE/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email": "admin@orderapi.com", "password": "admin123"}' | sed -n 's/.*"token"[[:space:]]*:[[:space:]]*"\([^"]*\)".*/\1/p')
echo "Token: ${TOKEN:0:20}..."

echo
echo "== Seeded products =="
curl -s "$BASE/api/products" -H "Authorization: Bearer $TOKEN" | head -c 600
echo

echo
echo "== Create order: customer 1, 2 keyboards (R$ 500 -> 10% off -> R$ 450) =="
curl -s -X POST "$BASE/api/orders" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"customerId": 1, "items": [{"productId": 1, "quantity": 2}]}'
echo

echo
echo "== Pay order 1 =="
curl -s -X PATCH "$BASE/api/orders/1/status" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"status": "PAID"}'
echo
