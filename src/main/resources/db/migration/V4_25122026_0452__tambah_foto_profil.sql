-- Foto profil pengguna (praktik Sesi 5: upload foto dari Android).
-- Disimpan di database agar container API tetap stateless (tidak perlu volume untuk file).
-- Ukuran dibatasi 2 MB di route POST /profil/foto; MEDIUMBLOB menampung hingga 16 MB.
CREATE TABLE foto_profil (
    pengguna_id     INT          NOT NULL,
    konten          MEDIUMBLOB   NOT NULL,
    -- image/jpeg, image/png, atau image/webp
    tipe            VARCHAR(50)  NOT NULL,
    diperbarui_pada DATETIME(6)  NOT NULL,
    PRIMARY KEY (pengguna_id),
    CONSTRAINT fk_foto_profil_pengguna FOREIGN KEY (pengguna_id) REFERENCES pengguna (id) ON DELETE CASCADE
);
