# Android Kotlin Training — Katalog Kursus API

[![CI/CD](https://github.com/KotlinID/android-kotlin-training-api/actions/workflows/ci.yml/badge.svg)](https://github.com/KotlinID/android-kotlin-training-api/actions/workflows/ci.yml)
[![Docker Hub](https://img.shields.io/docker/v/hendisantika/android-kotlin-training-api?sort=semver&label=docker%20hub)](https://hub.docker.com/r/hendisantika/android-kotlin-training-api)

Backend REST API latihan untuk **Sesi 3 — Networking & REST API** pada
[Android with Kotlin Training](https://github.com/KotlinID/android-kotlin-training) (KotlinID).
Dibuat dengan **Ktor**, kontraknya sama persis dengan server tiruan di dalam aplikasi Katalog Kursus,
sehingga peserta bisa merasakan API sungguhan: request lewat jaringan ke laptop, JWT asli,
refresh token, dan log di sisi server.

| | |
|---|---|
| Stack | Kotlin 2.5, Ktor 3.6 (Netty), kotlinx.serialization, JWT HS256 (`ktor-server-auth-jwt`), Logback |
| Database | **MySQL 26.10** lewat Exposed 1.6 (DSL SQL), HikariCP, migrasi Flyway; test memakai Testcontainers |
| JDK | 25 |
| Penyimpanan | Pengguna, artikel, kursus, pendaftaran, refresh token & token yang dicabut — tetap ada setelah restart/deploy |
| Akun latihan | `peserta@contoh.id` / `rahasia123` — plus `kenny`, `mawan`, `arafit`, `agil`, `hendi` `@yopmail.com` / `0nePiece2026!` |

## Menjalankan

Butuh JDK 25 dan Docker (untuk MySQL & test).

```bash
git clone https://github.com/KotlinID/android-kotlin-training-api.git
cd android-kotlin-training-api
docker compose up -d mysql   # MySQL 26.10 di localhost:3306 (user/password: katalog/katalog)
./gradlew run                # http://localhost:8080 — Flyway membuat tabel & data awal saat start
./gradlew test               # 28 test, MySQL di container sementara (Testcontainers)
```

Port 3306 sudah dipakai MySQL lain di laptop? `MYSQL_PORT=3307 docker compose up -d mysql` lalu
`DB_URL=jdbc:mysql://localhost:3307/katalog_kursus ./gradlew run`. Semuanya sekaligus dalam Docker:
`docker compose up -d --build` (API di `http://localhost:8080`).

Isi database bisa dilihat langsung, mis. pendaftaran yang baru dikirim dari aplikasi (lewat API: `GET /kursus/{id}/pendaftaran` dengan Bearer token):

```bash
docker compose exec mysql mysql -ukatalog -pkatalog katalog_kursus -e "SELECT * FROM pendaftaran"
```

Skema & data awal ada di [`src/main/resources/db/migration`](src/main/resources/db/migration)
(`V1_23122026_0509__buat_tabel.sql`, `V2_23122026_0510__isi_data_awal.sql`,
`V3_23122026_0620__tambah_akun_latihan.sql`). Format nama:
**`V<urutan>_<DDMMYYYY>_<HHMM>__<deskripsi>.sql`** — Flyway membaca `<urutan>_<DDMMYYYY>_<HHMM>` sebagai versi
(mis. `3.05012027.0930`), jadi urutan menentukan, tanggal & jam mencatat kapan migrasi dibuat. Untuk mengubah
skema, tambahkan file baru, mis. `V3_05012027_0930__tambah_kolom_foto.sql` — jangan ubah file yang sudah pernah
dijalankan. `docker compose down -v` menghapus data; saat server
start lagi, Flyway mengisi ulang data awal.

Cek dari browser atau terminal: `curl http://localhost:8080/` menampilkan info API dan daftar endpoint.

### Swagger UI

Coba semua endpoint dari browser: **http://localhost:8080/swagger** (server dev:
**https://training.jvm.my.id/swagger**). Ini padanan *springdoc-openapi* di Spring Boot: plugin
`ktor-server-swagger` melayani Swagger UI dari spesifikasi OpenAPI
[`src/main/resources/openapi/documentation.yaml`](src/main/resources/openapi/documentation.yaml).

1. **POST /auth/login** → *Try it out* → *Execute* (akun latihan sudah terisi sebagai contoh).
2. Salin `access_token` dari respons, klik **Authorize**, tempel (tanpa kata `Bearer`).
3. Endpoint bergembok (`/profil`, `/artikel`, `/auth/logout`) kini bisa dicoba. Setelah 2 menit token
   kedaluwarsa → 401; tukar `refresh_token` di **POST /auth/refresh** lalu Authorize ulang.

Menambah endpoint baru? Dokumentasikan juga di `documentation.yaml` — `SwaggerTest` gagal bila ada
endpoint di daftar `GET /` yang belum tercantum.
Setiap request tercatat di terminal, mis. `200 OK: GET /artikel?page=1&size=10 (605 ms)`
(header `Authorization` dan body tidak dicatat).

### Server dev (sudah jalan)

Tanpa menjalankan apa pun di laptop, peserta bisa memakai server dev **https://training.jvm.my.id/**
(mis. `curl https://training.jvm.my.id/health`). Server ini di-deploy otomatis oleh workflow CI/CD setiap ada
push ke `main`.

```
Android / browser --HTTPS--> Cloudflare (proxied, zona jvm.my.id) --> nginx --> container katalog-kursus-api 127.0.0.1:8082
```

- DNS: A record `training.jvm.my.id` → server dev, Proxied (awan oranye).
- nginx: [`nginx/training.jvm.my.id.conf`](nginx/training.jvm.my.id.conf) — listen :80 & :443 (Cloudflare Origin
  Certificate `*.jvm.my.id`), hanya menerima request yang datang lewat Cloudflare, IP asli dari
  `CF-Connecting-IP`, rate limit 20 request/detik per IP. Pasang (butuh sudo):

  ```bash
  sudo cp nginx/training.jvm.my.id.conf /etc/nginx/sites-available/
  sudo ln -s /etc/nginx/sites-available/training.jvm.my.id.conf /etc/nginx/sites-enabled/
  sudo nginx -t && sudo systemctl reload nginx
  ```

Karena lewat HTTPS, aplikasi tidak butuh izin cleartext:
`./gradlew installDevDebug -Pkatalog.mockApi=false -Pkatalog.baseUrl=https://training.jvm.my.id/`.

Image siap pakai ada di Docker Hub `hendisantika/android-kotlin-training-api` (butuh MySQL, lihat
`compose.yaml` atau `deploy/deploy.sh`).

### Konfigurasi (environment variable)

| Variabel | Bawaan | Keterangan |
|---|---|---|
| `PORT` | `8080` | Port HTTP |
| `JWT_SECRET` | rahasia latihan | Kunci HMAC penanda tangan JWT — **wajib diganti** bila server dibuka ke publik |
| `ACCESS_TTL_DETIK` | `120` | Masa berlaku access token; sengaja pendek agar refresh token otomatis terlihat |
| `LATENSI_MS` | `600` | Jeda buatan per request agar skeleton/loading di aplikasi terlihat; `0` = tanpa jeda |
| `TIMEOUT_DETIK` | `25` | Lama respons simulasi `q=timeout` (lebih lama dari `readTimeout` OkHttp 20 detik) |
| `DB_URL` | `jdbc:mysql://localhost:3306/katalog_kursus` | JDBC URL MySQL |
| `DB_USER` / `DB_PASSWORD` | `katalog` / `katalog` | Akun MySQL (sama dengan `compose.yaml`) |

Contoh: `ACCESS_TTL_DETIK=30 LATENSI_MS=0 ./gradlew run`.

## Menghubungkan aplikasi Android

Di repo [android-kotlin-training](https://github.com/KotlinID/android-kotlin-training) branch `sesi-3`:

```bash
# Emulator: localhost laptop dilihat sebagai 10.0.2.2
./gradlew installDevDebug -Pkatalog.mockApi=false

# HP fisik via USB: teruskan port lalu pakai localhost
adb reverse tcp:8080 tcp:8080
./gradlew installDevDebug -Pkatalog.mockApi=false -Pkatalog.baseUrl=http://localhost:8080/
```

Cleartext (HTTP) ke `10.0.2.2`/`localhost` sudah diizinkan khusus flavor `dev` lewat
`network_security_config.xml`. Setelah 2 menit, log server memperlihatkan alur refresh token dari
`TokenAuthenticator` aplikasi:

```
401 Unauthorized: GET /artikel?page=1&size=10 (605 ms)
200 OK: POST /auth/refresh (605 ms)
200 OK: GET /artikel?page=1&size=10 (603 ms)
```

## Endpoint

| Method | Path | Auth | Respons |
|---|---|---|---|
| GET | `/` | – | Info API & daftar endpoint |
| GET | `/swagger` | – | Swagger UI (OpenAPI di `/swagger/documentation.yaml`) |
| GET | `/health` | – | `{"status":"UP","database":"UP"}`; 503 `DOWN` bila MySQL tidak terjangkau |
| POST | `/auth/login` | – | `{access_token, refresh_token, token_type, expires_in}`; 401 `KREDENSIAL_SALAH`; 422 per field |
| POST | `/auth/refresh` | – | Token baru; refresh token sekali pakai (rotasi); 401 `REFRESH_TIDAK_VALID` |
| POST | `/auth/logout` | Bearer | 204; access token & refresh token sesi dicabut |
| GET | `/profil` | Bearer | `{id, nama, email, avatar_url}`; `avatar_url` null bila belum ada foto |
| POST | `/profil/foto` | Bearer | multipart part `foto` (JPEG/PNG/WebP, maks 2 MB) → profil dengan `avatar_url` baru; 413 `FOTO_TERLALU_BESAR`; 415 `TIPE_TIDAK_DIDUKUNG`; 422 |
| GET | `/profil/foto` | Bearer | isi gambar (`image/*`); 404 bila belum ada |
| POST | `/perangkat` | Bearer | body `{token, platform, model}` → 204; upsert token FCM; 422 |
| DELETE | `/perangkat` | Bearer | body `{token}` → 204 (idempoten, hanya token milik sendiri) |
| GET | `/artikel?page=&size=&q=` | Bearer | `{success, data, meta: {page, total_pages, total}}`; 48 artikel, `size` 1–50 |
| GET | `/artikel/{id}` | Bearer | `{success, data}`; 404 |
| GET | `/kursus` | – | `{success, data}`; 10 kursus |
| POST | `/kursus/{id}/pendaftaran` | – | 201; 404 kursus tidak ada; 409 `SUDAH_TERDAFTAR`; 422 per field |
| GET | `/kursus/{id}/pendaftaran?page=&size=` | Bearer | `{success, data: [{id, nama, email, level, terdaftar_pada}], meta}`; terbaru lebih dulu, `size` 1–50; 404 |

Semua error memakai format yang sama, dibaca aplikasi sebagai `ErrorDto`:

```json
{"code": "VALIDASI", "message": "Validasi gagal", "fields": {"email": "Email belum terdaftar"}}
```

Token tidak ada, rusak, kedaluwarsa, atau sudah logout → `401 {"code":"TOKEN_TIDAK_VALID", ...}`.

### Skenario latihan

| Skenario | Cara |
|---|---|
| 401 password salah | login dengan password lain |
| 422 error per field | login dengan email lain, mis. `baru@contoh.id`, atau field kosong |
| Refresh token otomatis | tunggu `ACCESS_TTL_DETIK` (2 menit) lalu buka Artikel/Profil |
| 500 server error | cari artikel `error500` |
| Timeout | cari artikel `timeout` |
| 409 sudah terdaftar | daftar kursus yang sama dua kali dengan email yang sama |
| Offline / server mati | hentikan `./gradlew run` → aplikasi menampilkan error jaringan |

Contoh request siap pakai ada di [`requests.http`](requests.http) (HTTP Client IntelliJ IDEA / Android
Studio): token dari login otomatis dipakai request berikutnya.

## Struktur

```
src/main/kotlin/id/my/jvm/katalogkursus/api/
├── Application.kt        // main() & Application.module()
├── AppConfig.kt          // konfigurasi dari environment variable
├── auth/                 // TokenService (JWT, refresh token berotasi, pencabutan), Password (PBKDF2)
├── data/                 // Db (Hikari + Flyway + Exposed), Tabel, *Repository
├── model/                // DTO request/response, ErrorDto, ApiException
├── plugins/              // Serialization, Monitoring (log), StatusPages, Security (JWT), Latensi
└── routes/               // InfoRoutes, AuthRoutes, ArtikelRoutes, KursusRoutes
src/main/resources/openapi/documentation.yaml   // spesifikasi OpenAPI untuk Swagger UI
src/main/resources/db/migration/   // V1_23122026_0509__buat_tabel.sql, V2_…__isi_data_awal.sql, V3_…__tambah_akun_latihan.sql (Flyway)
src/test/kotlin/...       // AuthTest, ArtikelTest, KursusTest, PersistensiTest, SwaggerTest (testApplication + MySQL Testcontainers)
compose.yaml              // MySQL (+ API) untuk laptop
deploy/deploy.sh          // deploy MySQL + API di server dev (dipanggil job Deploy)
```

## Docker & CI/CD

Satu workflow **CI/CD** (`.github/workflows/ci.yml`) dengan tiga job:

| Job | Kapan | Isi |
|---|---|---|
| Build & Test | setiap push & pull request ke `main` | `./gradlew build` (kompilasi + unit test) |
| Docker | setelah Build & Test lolos, hanya push ke `main` atau dijalankan manual | image multi-arsitektur (`linux/amd64`, `linux/arm64`) ke Docker Hub [`hendisantika/android-kotlin-training-api`](https://hub.docker.com/r/hendisantika/android-kotlin-training-api) dengan tag **nomor run GitHub Actions** (mis. `:12`) dan `:latest` |
| Deploy | setelah Docker | SSH ke server dev, jalankan [`deploy/deploy.sh`](deploy/deploy.sh): pastikan container `katalog-mysql` (MySQL 26.10, volume `katalog-mysql-data`, tanpa port publik) jalan, lalu ganti container `katalog-kursus-api` (hanya `127.0.0.1:8082`, publik lewat https://training.jvm.my.id/) dan tunggu `/health` |

- Job Docker butuh secret repository `DOCKERHUB_TOKEN` (personal access token Docker Hub milik
  `hendisantika`, akses Read & Write). Pull request (termasuk dari fork & Dependabot) tidak pernah push image.
- Job Deploy butuh secret `SSH_DEV` (host), `SSH_DEV_USERNAME`, `PORT` (SSH, `22`), dan `SSH_DEV_KEY`
  (private key yang public key-nya ada di `~/.ssh/authorized_keys` user deploy). Bila salah satunya kosong,
  deploy dilewati dengan peringatan. `JWT_SECRET` dan password MySQL dibuat acak sekali di server
  (`~/katalog-kursus-api/.env` & `mysql.env`, mode 600) dan tidak pernah lewat GitHub.
- Stage Gradle di `Dockerfile` jalan native di platform runner (`--platform=$BUILDPLATFORM`); hanya stage
  runtime yang dibuat per arsitektur, jadi build multi-arch tidak mengompilasi Kotlin lewat emulasi QEMU.
- **Dependabot** (`.github/dependabot.yml`): cek pembaruan Gradle, GitHub Actions, dan base image Docker
  setiap hari pukul **05.00 WIB** (Asia/Jakarta).


> Server ini untuk latihan: satu akun bersama, tanpa pendaftaran pengguna, dan semua data artikel/kursus fiktif.
> Jangan dipakai untuk data sungguhan.

## Lisensi

[MIT](LICENSE)
