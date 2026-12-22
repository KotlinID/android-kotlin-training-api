-- Skema Katalog Kursus API. Dijalankan otomatis oleh Flyway saat server start.
-- Format nama: V<urutan>_<DDMMYYYY>_<HHMM>__<deskripsi>.sql, mis. V3_05012027_0930__tambah_kolom_foto.sql.
-- Jangan mengubah file migrasi yang sudah dijalankan; perubahan selalu lewat file baru.

CREATE TABLE pengguna (
    id            INT          NOT NULL AUTO_INCREMENT,
    nama          VARCHAR(100) NOT NULL,
    email         VARCHAR(190) NOT NULL,
    -- PBKDF2-HMAC-SHA256: pbkdf2_sha256$<iterasi>$<salt base64>$<hash base64>
    password_hash VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_pengguna_email (email)
);

CREATE TABLE artikel (
    id           INT          NOT NULL AUTO_INCREMENT,
    judul        VARCHAR(200) NOT NULL,
    ringkasan    VARCHAR(500) NOT NULL,
    isi          TEXT         NOT NULL,
    kategori     VARCHAR(50)  NOT NULL,
    penulis      VARCHAR(100) NOT NULL,
    -- Dipisah koma, mis. "kotlin,android".
    tags         VARCHAR(200) NOT NULL,
    cover_url    VARCHAR(500) NULL,
    published_at DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    KEY idx_artikel_published_at (published_at)
);

CREATE TABLE kursus (
    id            INT          NOT NULL AUTO_INCREMENT,
    judul         VARCHAR(200) NOT NULL,
    kategori      VARCHAR(50)  NOT NULL,
    jumlah_materi INT          NOT NULL,
    level         VARCHAR(20)  NOT NULL,
    -- Rupiah tanpa desimal; 0 = gratis.
    harga         BIGINT       NOT NULL,
    harga_normal  BIGINT       NOT NULL,
    peserta       INT          NOT NULL,
    deskripsi     TEXT         NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE pendaftaran (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    kursus_id   INT          NOT NULL,
    nama        VARCHAR(100) NOT NULL,
    email       VARCHAR(190) NOT NULL,
    level       VARCHAR(20)  NOT NULL,
    dibuat_pada DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    -- Satu email hanya boleh mendaftar sekali per kursus -> 409 SUDAH_TERDAFTAR.
    UNIQUE KEY uk_pendaftaran_kursus_email (kursus_id, email),
    CONSTRAINT fk_pendaftaran_kursus FOREIGN KEY (kursus_id) REFERENCES kursus (id)
);

-- Refresh token sekali pakai. Yang disimpan hanya hash SHA-256-nya: bocornya tabel ini
-- tidak membuat token bisa dipakai.
CREATE TABLE refresh_token (
    token_hash  CHAR(64)    NOT NULL,
    pengguna_id INT         NOT NULL,
    sid         CHAR(36)    NOT NULL,
    kedaluwarsa DATETIME(6) NOT NULL,
    PRIMARY KEY (token_hash),
    KEY idx_refresh_token_sid (sid),
    KEY idx_refresh_token_kedaluwarsa (kedaluwarsa),
    CONSTRAINT fk_refresh_token_pengguna FOREIGN KEY (pengguna_id) REFERENCES pengguna (id) ON DELETE CASCADE
);

-- jti access token yang dicabut saat logout, disimpan sampai token itu kedaluwarsa.
CREATE TABLE token_dicabut (
    jti         CHAR(36)    NOT NULL,
    kedaluwarsa DATETIME(6) NOT NULL,
    PRIMARY KEY (jti),
    KEY idx_token_dicabut_kedaluwarsa (kedaluwarsa)
);
