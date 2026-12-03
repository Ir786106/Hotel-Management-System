#!/usr/bin/env bash
set -euo pipefail

container="hms-test-${RANDOM}-$$"
MYSQL_ROOT_PASSWORD="$(openssl rand -hex 24)"
export MYSQL_ROOT_PASSWORD
trap 'docker rm -f "$container" >/dev/null 2>&1 || true' EXIT

docker run -d --name "$container" --publish 127.0.0.1::3306 \
  --env MYSQL_ROOT_PASSWORD --env MYSQL_ROOT_HOST=% mysql:8.4 >/dev/null
for attempt in $(seq 1 45); do
  if docker exec -e MYSQL_PWD="$MYSQL_ROOT_PASSWORD" "$container" \
      mysql -h127.0.0.1 -uroot -e 'SELECT 1' >/dev/null 2>&1; then
    break
  fi
  if [[ "$attempt" == 45 ]]; then
    echo "Disposable MySQL did not become ready." >&2
    exit 1
  fi
  sleep 2
done

sed 's/hotelMS/hms_test/g' 'My SQL.sql' | docker exec -i \
  -e MYSQL_PWD="$MYSQL_ROOT_PASSWORD" "$container" mysql -h127.0.0.1 -uroot
docker exec -i -e MYSQL_PWD="$MYSQL_ROOT_PASSWORD" "$container" \
  mysql -h127.0.0.1 -uroot hms_test < database/migrations/V001__account_hashes.sql
docker exec -i -e MYSQL_PWD="$MYSQL_ROOT_PASSWORD" "$container" \
  mysql -h127.0.0.1 -uroot hms_test < database/migrations/V002__dated_reservations.sql

docker exec -i -e MYSQL_PWD="$MYSQL_ROOT_PASSWORD" "$container" \
  mysql -h127.0.0.1 -uroot hms_test < database/migrations/V003__stay_folios.sql
docker exec -i -e MYSQL_PWD="$MYSQL_ROOT_PASSWORD" "$container" \
  mysql -h127.0.0.1 -uroot hms_test < database/migrations/V004__guest_identities.sql
docker exec -i -e MYSQL_PWD="$MYSQL_ROOT_PASSWORD" "$container" \
  mysql -h127.0.0.1 -uroot hms_test < database/migrations/V005__folio_credit_refunds.sql

port="$(docker port "$container" 3306/tcp | awk -F: 'NR == 1 {print $NF}')"
export HMS_DB_URL="jdbc:mysql://127.0.0.1:${port}/hms_test"
export HMS_DB_USER=root
export HMS_DB_PASSWORD="$MYSQL_ROOT_PASSWORD"
mvn --batch-mode --no-transfer-progress verify
java -cp 'target/test-classes:target/classes:target/lib/*' Hotel.Management.System.StayIntegration
