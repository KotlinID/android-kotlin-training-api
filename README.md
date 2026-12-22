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
| JDK | 25 |
| Penyimpanan | Di memori — semua sesi & pendaftaran hilang saat server dimatikan |
| Akun latihan | `peserta@contoh.id` / `rahasia123` |

## Menjalankan

```bash
git clone https://github.com/KotlinID/android-kotlin-training-api.git
cd android-kotlin-training-api
./gradlew run            # http://localhost:8080
./gradlew test           # unit test (testApplication)
```

Cek dari browser atau terminal: `curl http://localhost:8080/` menampilkan info API dan daftar endpoint.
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

Atau dengan Docker:

```bash
docker run --rm -p 8080:8080 hendisantika/android-kotlin-training-api:latest
```

### Konfigurasi (environment variable)

| Variabel | Bawaan | Keterangan |
|---|---|---|
| `PORT` | `8080` | Port HTTP |
| `JWT_SECRET` | rahasia latihan | Kunci HMAC penanda tangan JWT — **wajib diganti** bila server dibuka ke publik |
| `ACCESS_TTL_DETIK` | `120` | Masa berlaku access token; sengaja pendek agar refresh token otomatis terlihat |
| `LATENSI_MS` | `600` | Jeda buatan per request agar skeleton/loading di aplikasi terlihat; `0` = tanpa jeda |
| `TIMEOUT_DETIK` | `25` | Lama respons simulasi `q=timeout` (lebih lama dari `readTimeout` OkHttp 20 detik) |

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
| GET | `/health` | – | `{"status":"UP"}` |
| POST | `/auth/login` | – | `{access_token, refresh_token, token_type, expires_in}`; 401 `KREDENSIAL_SALAH`; 422 per field |
| POST | `/auth/refresh` | – | Token baru; refresh token sekali pakai (rotasi); 401 `REFRESH_TIDAK_VALID` |
| POST | `/auth/logout` | Bearer | 204; access token & refresh token sesi dicabut |
| GET | `/profil` | Bearer | `{id, nama, email}` |
| GET | `/artikel?page=&size=&q=` | Bearer | `{success, data, meta: {page, total_pages, total}}`; 48 artikel, `size` 1–50 |
| GET | `/artikel/{id}` | Bearer | `{success, data}`; 404 |
| GET | `/kursus` | – | `{success, data}`; 10 kursus |
| POST | `/kursus/{id}/pendaftaran` | – | 201; 404 kursus tidak ada; 409 `SUDAH_TERDAFTAR`; 422 per field |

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
├── auth/TokenService.kt  // JWT, refresh token (rotasi), pencabutan saat logout
├── data/                 // DataPengguna, DataArtikel, DataKursus (di memori)
├── model/                // DTO request/response, ErrorDto, ApiException
├── plugins/              // Serialization, Monitoring (log), StatusPages, Security (JWT), Latensi
└── routes/               // InfoRoutes, AuthRoutes, ArtikelRoutes, KursusRoutes
src/test/kotlin/...       // AuthTest, ArtikelTest, KursusTest (testApplication + jam yang bisa dimajukan)
```

## Docker & CI/CD

Satu workflow **CI/CD** (`.github/workflows/ci.yml`) dengan dua job:

| Job | Kapan | Isi |
|---|---|---|
| Build & Test | setiap push & pull request ke `main` | `./gradlew build` (kompilasi + unit test) |
| Docker | setelah Build & Test lolos, hanya push ke `main` atau dijalankan manual | image multi-arsitektur (`linux/amd64`, `linux/arm64`) ke Docker Hub [`hendisantika/android-kotlin-training-api`](https://hub.docker.com/r/hendisantika/android-kotlin-training-api) dengan tag **nomor run GitHub Actions** (mis. `:12`) dan `:latest` |
| Deploy | setelah Docker | SSH ke server dev, `docker pull` image dengan tag run tersebut, ganti container `katalog-kursus-api` (hanya `127.0.0.1:8082`, publik lewat https://training.jvm.my.id/), lalu cek `/health` |

- Job Docker butuh secret repository `DOCKERHUB_TOKEN` (personal access token Docker Hub milik
  `hendisantika`, akses Read & Write). Pull request (termasuk dari fork & Dependabot) tidak pernah push image.
- Job Deploy butuh secret `SSH_DEV` (host), `SSH_DEV_USERNAME`, `PORT` (SSH, `22`), dan `SSH_DEV_KEY`
  (private key yang public key-nya ada di `~/.ssh/authorized_keys` user deploy). Bila salah satunya kosong,
  deploy dilewati dengan peringatan. `JWT_SECRET` dibuat acak sekali di server (`~/katalog-kursus-api/.env`)
  dan tidak pernah lewat GitHub.
- Stage Gradle di `Dockerfile` jalan native di platform runner (`--platform=$BUILDPLATFORM`); hanya stage
  runtime yang dibuat per arsitektur, jadi build multi-arch tidak mengompilasi Kotlin lewat emulasi QEMU.
- **Dependabot** (`.github/dependabot.yml`): cek pembaruan Gradle, GitHub Actions, dan base image Docker
  setiap hari pukul **05.00 WIB** (Asia/Jakarta).

```bash
docker build -t katalog-kursus-api .
docker run --rm -p 8080:8080 -e JWT_SECRET=ganti-dengan-rahasia-panjang katalog-kursus-api
```

> Server ini untuk latihan: password disimpan polos, data di memori, dan tanpa rate limiting.
> Jangan dipakai untuk data sungguhan.

## Lisensi

[MIT](LICENSE)
