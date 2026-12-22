#!/usr/bin/env bash
# Deploy Katalog Kursus API + MySQL di server dev (Docker).
#
# Dipanggil job Deploy di workflow CI/CD:
#   ssh deployer@server "bash -s -- hendisantika/android-kotlin-training-api:<run_number>" < deploy/deploy.sh
#
# Yang dilakukan (aman dijalankan berulang kali):
#   1. Membuat ~/katalog-kursus-api/mysql.env & .env berisi password/secret acak bila belum ada.
#   2. Docker network "katalog" + container "katalog-mysql" (mysql:26.10, volume katalog-mysql-data,
#      TANPA port yang dibuka ke luar; hanya bisa dijangkau container lain di network "katalog").
#   3. Mengganti container "katalog-kursus-api" dengan image baru (127.0.0.1:8082, dilayani nginx),
#      lalu menunggu /health melaporkan database UP.
set -euo pipefail

IMAGE_TAG="${1:?pakai: deploy.sh <image:tag>}"
DIR="$HOME/katalog-kursus-api"
NET=katalog
MYSQL_IMAGE=mysql:26.10

mkdir -p "$DIR"
umask 077
acak() { openssl rand -hex 24; }

if [ ! -f "$DIR/mysql.env" ]; then
  printf 'MYSQL_DATABASE=katalog_kursus\nMYSQL_USER=katalog\nMYSQL_PASSWORD=%s\nMYSQL_ROOT_PASSWORD=%s\nTZ=UTC\n' \
    "$(acak)" "$(acak)" > "$DIR/mysql.env"
  echo "mysql.env dibuat"
fi
DB_PASSWORD="$(grep '^MYSQL_PASSWORD=' "$DIR/mysql.env" | cut -d= -f2-)"

[ -f "$DIR/.env" ] || printf 'JWT_SECRET=%s\n' "$(openssl rand -hex 32)" > "$DIR/.env"
if ! grep -q '^DB_URL=' "$DIR/.env"; then
  printf 'DB_URL=jdbc:mysql://katalog-mysql:3306/katalog_kursus\nDB_USER=katalog\nDB_PASSWORD=%s\n' "$DB_PASSWORD" >> "$DIR/.env"
  echo "DB_* ditambahkan ke .env"
fi

docker network inspect "$NET" >/dev/null 2>&1 || docker network create "$NET" >/dev/null

if ! docker container inspect katalog-mysql >/dev/null 2>&1; then
  echo "Membuat container katalog-mysql ($MYSQL_IMAGE)"
  docker run -d --name katalog-mysql --restart unless-stopped --network "$NET" --memory 1g \
    --env-file "$DIR/mysql.env" -v katalog-mysql-data:/var/lib/mysql \
    --health-cmd 'mysqladmin ping -h 127.0.0.1 --silent' --health-interval 5s --health-retries 30 \
    "$MYSQL_IMAGE" >/dev/null
fi
docker start katalog-mysql >/dev/null
for _ in $(seq 1 60); do
  [ "$(docker inspect -f '{{.State.Health.Status}}' katalog-mysql)" = healthy ] && break
  sleep 2
done
echo "katalog-mysql: $(docker inspect -f '{{.State.Health.Status}}' katalog-mysql)"

docker pull -q "$IMAGE_TAG"
docker rm -f katalog-kursus-api >/dev/null 2>&1 || true
docker run -d --name katalog-kursus-api --restart unless-stopped --network "$NET" \
  -p 127.0.0.1:8082:8080 --memory 512m --env-file "$DIR/.env" "$IMAGE_TAG" >/dev/null

for _ in $(seq 1 45); do
  if curl -fs localhost:8082/health; then
    echo
    docker image prune -f >/dev/null || true
    exit 0
  fi
  sleep 2
done
docker logs --tail 80 katalog-kursus-api
exit 1
