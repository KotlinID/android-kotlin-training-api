-- Token FCM per instalasi aplikasi (praktik Sesi 5). Satu pengguna bisa punya beberapa perangkat;
-- satu token hanya milik satu pengguna (login akun lain di HP yang sama memindahkan token).
CREATE TABLE perangkat (
    token           VARCHAR(255) NOT NULL,
    pengguna_id     INT          NOT NULL,
    -- "android"; disiapkan bila nanti ada klien lain
    platform        VARCHAR(20)  NOT NULL,
    model           VARCHAR(100) NOT NULL,
    diperbarui_pada DATETIME(6)  NOT NULL,
    PRIMARY KEY (token),
    KEY idx_perangkat_pengguna (pengguna_id),
    CONSTRAINT fk_perangkat_pengguna FOREIGN KEY (pengguna_id) REFERENCES pengguna (id) ON DELETE CASCADE
);
