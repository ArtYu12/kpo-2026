#!/usr/bin/env bash
set -euo pipefail

base_url=${BASE_URL:-http://127.0.0.1:8080}
user_id="smoke-$(date +%s)-$$"

api() {
    curl -fsS --max-time 10 -H "user_id: $user_id" \
        -H "Content-Type: application/json" "$@"
}

wait_for_order() {
    local id=$1 expected=$2 status
    for _ in {1..30}; do
        status=$(api "$base_url/orders/$id" | jq -r '.status')
        if [[ "$status" == "$expected" ]]; then
            return
        fi
        if [[ "$status" != "NEW" ]]; then
            break
        fi
        sleep 1
    done
    echo "Expected $id to be $expected, got $status" >&2
    return 1
}

check_balance() {
    api "$base_url/accounts/balance" | jq -e --argjson expected "$1" \
        '.balance == $expected' >/dev/null
}

queue_size() {
    docker compose exec -T payments-db psql -U market -d payments -At \
        -c "SELECT count(*) FROM payment_inbox WHERE order_id = '$1'"
}

api -X POST "$base_url/accounts" | jq -e '.balance == 0' >/dev/null
api -d '{"amount":100}' "$base_url/accounts/deposit" >/dev/null

order=$(api -d '{"amount":30,"description":"Book"}' "$base_url/orders")
id=$(jq -er '.id' <<< "$order")
jq -e '.status == "NEW"' <<< "$order" >/dev/null
wait_for_order "$id" FINISHED
check_balance 70

# Send the same logical payment again through the real outbox and broker
docker compose exec -T orders-db psql -U market -d orders -v ON_ERROR_STOP=1 \
    -c "INSERT INTO outbox (id, routing_key, body)
        SELECT gen_random_uuid(), 'payment.requests',
            json_build_object('orderId', id, 'userId', user_id, 'amount', amount)
        FROM orders WHERE id = '$id'" >/dev/null

# A later request acts as a barrier in the same RabbitMQ queue
id=$(api -d '{"amount":1000,"description":"Too expensive"}' "$base_url/orders" \
    | jq -er '.id')
wait_for_order "$id" CANCELLED
check_balance 70
[[ $(queue_size "$id") == 1 ]]

# Concurrent deposits must all apply, then only one of two debits can succeed
pids=()
for _ in {1..10}; do
    api -d '{"amount":1}' "$base_url/accounts/deposit" >/dev/null &
    pids+=("$!")
done
for pid in "${pids[@]}"; do
    wait "$pid"
done
check_balance 80

first=$(api -d '{"amount":60,"description":"First"}' "$base_url/orders" \
    | jq -er '.id')
second=$(api -d '{"amount":60,"description":"Second"}' "$base_url/orders" \
    | jq -er '.id')
for _ in {1..30}; do
    statuses=$(api "$base_url/orders" | jq -c --arg first "$first" \
        --arg second "$second" \
        '[.[] | select(.id == $first or .id == $second) | .status] | sort')
    if [[ "$statuses" == '["CANCELLED","FINISHED"]' ]]; then
        check_balance 20
        echo "Smoke test passed"
        exit 0
    fi
    sleep 1
done

echo "Expected only one of two orders to be paid, got $statuses" >&2
exit 1
