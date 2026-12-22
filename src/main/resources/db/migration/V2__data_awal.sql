-- Data awal: sama persis dengan server tiruan di aplikasi Android (MockApiDispatcher) agar
-- skenario latihan Sesi 3 (pagination 48 artikel, pencarian, 10 kursus) identik.

-- Akun latihan: peserta@contoh.id / rahasia123 (password disimpan sebagai hash PBKDF2, bukan teks polos).
INSERT INTO pengguna (id, nama, email, password_hash) VALUES
(1, 'Peserta Training', 'peserta@contoh.id', 'pbkdf2_sha256$210000$VLPOhSq/SULbUc9pyWLOgw==$cmVyNkGmXXLu//x9OnRKRKRapibYP+yv4MXz4pcpkN4=');

-- 48 artikel (12 topik x 4 format judul), id 1 = terbaru, selang 19 jam (UTC).
INSERT INTO artikel (id, judul, ringkasan, isi, kategori, penulis, tags, cover_url, published_at) VALUES
(1, 'Mengenal Kotlin Coroutines dari Nol', 'Ringkasan artikel tentang kotlin coroutines untuk developer Android.', 'Kotlin Coroutines adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Kotlin', 'Ani Rahmawati', 'kotlin,android', NULL, '2026-12-20 02:00:00'),
(2, 'Mengenal Kotlin Flow dari Nol', 'Ringkasan artikel tentang kotlin flow untuk developer Android.', 'Kotlin Flow adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Kotlin', 'Budi Santoso', 'kotlin,android', NULL, '2026-12-19 07:00:00'),
(3, 'Mengenal Null Safety Kotlin dari Nol', 'Ringkasan artikel tentang null safety kotlin untuk developer Android.', 'Null Safety Kotlin adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Kotlin', 'Citra Lestari', 'kotlin,android', NULL, '2026-12-18 12:00:00'),
(4, 'Mengenal Jetpack Compose dari Nol', 'Ringkasan artikel tentang jetpack compose untuk developer Android.', 'Jetpack Compose adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Android', 'Dimas Pratama', 'android', NULL, '2026-12-17 17:00:00'),
(5, 'Mengenal Navigation Compose dari Nol', 'Ringkasan artikel tentang navigation compose untuk developer Android.', 'Navigation Compose adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Android', 'Ani Rahmawati', 'android', NULL, '2026-12-16 22:00:00'),
(6, 'Mengenal Hilt dari Nol', 'Ringkasan artikel tentang hilt untuk developer Android.', 'Hilt adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Android', 'Budi Santoso', 'android', NULL, '2026-12-16 03:00:00'),
(7, 'Mengenal Retrofit dari Nol', 'Ringkasan artikel tentang retrofit untuk developer Android.', 'Retrofit adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Networking', 'Citra Lestari', 'networking,android', NULL, '2026-12-15 08:00:00'),
(8, 'Mengenal OkHttp Interceptor dari Nol', 'Ringkasan artikel tentang okhttp interceptor untuk developer Android.', 'OkHttp Interceptor adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Networking', 'Dimas Pratama', 'networking,android', NULL, '2026-12-14 13:00:00'),
(9, 'Mengenal Paging 3 dari Nol', 'Ringkasan artikel tentang paging 3 untuk developer Android.', 'Paging 3 adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Android', 'Ani Rahmawati', 'android', NULL, '2026-12-13 18:00:00'),
(10, 'Mengenal Material 3 dari Nol', 'Ringkasan artikel tentang material 3 untuk developer Android.', 'Material 3 adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'UI/UX', 'Budi Santoso', 'ui/ux,android', NULL, '2026-12-12 23:00:00'),
(11, 'Mengenal REST API dari Nol', 'Ringkasan artikel tentang rest api untuk developer Android.', 'REST API adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Networking', 'Citra Lestari', 'networking,android', NULL, '2026-12-12 04:00:00'),
(12, 'Mengenal JWT dari Nol', 'Ringkasan artikel tentang jwt untuk developer Android.', 'JWT adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Keamanan', 'Dimas Pratama', 'keamanan,android', NULL, '2026-12-11 09:00:00'),
(13, 'Tips Kotlin Coroutines untuk Proyek Nyata', 'Ringkasan artikel tentang kotlin coroutines untuk developer Android.', 'Kotlin Coroutines adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Kotlin', 'Budi Santoso', 'kotlin,android', NULL, '2026-12-10 14:00:00'),
(14, 'Tips Kotlin Flow untuk Proyek Nyata', 'Ringkasan artikel tentang kotlin flow untuk developer Android.', 'Kotlin Flow adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Kotlin', 'Citra Lestari', 'kotlin,android', NULL, '2026-12-09 19:00:00'),
(15, 'Tips Null Safety Kotlin untuk Proyek Nyata', 'Ringkasan artikel tentang null safety kotlin untuk developer Android.', 'Null Safety Kotlin adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Kotlin', 'Dimas Pratama', 'kotlin,android', NULL, '2026-12-09 00:00:00'),
(16, 'Tips Jetpack Compose untuk Proyek Nyata', 'Ringkasan artikel tentang jetpack compose untuk developer Android.', 'Jetpack Compose adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Android', 'Ani Rahmawati', 'android', NULL, '2026-12-08 05:00:00'),
(17, 'Tips Navigation Compose untuk Proyek Nyata', 'Ringkasan artikel tentang navigation compose untuk developer Android.', 'Navigation Compose adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Android', 'Budi Santoso', 'android', NULL, '2026-12-07 10:00:00'),
(18, 'Tips Hilt untuk Proyek Nyata', 'Ringkasan artikel tentang hilt untuk developer Android.', 'Hilt adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Android', 'Citra Lestari', 'android', NULL, '2026-12-06 15:00:00'),
(19, 'Tips Retrofit untuk Proyek Nyata', 'Ringkasan artikel tentang retrofit untuk developer Android.', 'Retrofit adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Networking', 'Dimas Pratama', 'networking,android', NULL, '2026-12-05 20:00:00'),
(20, 'Tips OkHttp Interceptor untuk Proyek Nyata', 'Ringkasan artikel tentang okhttp interceptor untuk developer Android.', 'OkHttp Interceptor adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Networking', 'Ani Rahmawati', 'networking,android', NULL, '2026-12-05 01:00:00'),
(21, 'Tips Paging 3 untuk Proyek Nyata', 'Ringkasan artikel tentang paging 3 untuk developer Android.', 'Paging 3 adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Android', 'Budi Santoso', 'android', NULL, '2026-12-04 06:00:00'),
(22, 'Tips Material 3 untuk Proyek Nyata', 'Ringkasan artikel tentang material 3 untuk developer Android.', 'Material 3 adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'UI/UX', 'Citra Lestari', 'ui/ux,android', NULL, '2026-12-03 11:00:00'),
(23, 'Tips REST API untuk Proyek Nyata', 'Ringkasan artikel tentang rest api untuk developer Android.', 'REST API adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Networking', 'Dimas Pratama', 'networking,android', NULL, '2026-12-02 16:00:00'),
(24, 'Tips JWT untuk Proyek Nyata', 'Ringkasan artikel tentang jwt untuk developer Android.', 'JWT adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Keamanan', 'Ani Rahmawati', 'keamanan,android', NULL, '2026-12-01 21:00:00'),
(25, 'Kesalahan Umum saat Memakai Kotlin Coroutines', 'Ringkasan artikel tentang kotlin coroutines untuk developer Android.', 'Kotlin Coroutines adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Kotlin', 'Citra Lestari', 'kotlin,android', NULL, '2026-12-01 02:00:00'),
(26, 'Kesalahan Umum saat Memakai Kotlin Flow', 'Ringkasan artikel tentang kotlin flow untuk developer Android.', 'Kotlin Flow adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Kotlin', 'Dimas Pratama', 'kotlin,android', NULL, '2026-11-30 07:00:00'),
(27, 'Kesalahan Umum saat Memakai Null Safety Kotlin', 'Ringkasan artikel tentang null safety kotlin untuk developer Android.', 'Null Safety Kotlin adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Kotlin', 'Ani Rahmawati', 'kotlin,android', NULL, '2026-11-29 12:00:00'),
(28, 'Kesalahan Umum saat Memakai Jetpack Compose', 'Ringkasan artikel tentang jetpack compose untuk developer Android.', 'Jetpack Compose adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Android', 'Budi Santoso', 'android', NULL, '2026-11-28 17:00:00'),
(29, 'Kesalahan Umum saat Memakai Navigation Compose', 'Ringkasan artikel tentang navigation compose untuk developer Android.', 'Navigation Compose adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Android', 'Citra Lestari', 'android', NULL, '2026-11-27 22:00:00'),
(30, 'Kesalahan Umum saat Memakai Hilt', 'Ringkasan artikel tentang hilt untuk developer Android.', 'Hilt adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Android', 'Dimas Pratama', 'android', NULL, '2026-11-27 03:00:00'),
(31, 'Kesalahan Umum saat Memakai Retrofit', 'Ringkasan artikel tentang retrofit untuk developer Android.', 'Retrofit adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Networking', 'Ani Rahmawati', 'networking,android', NULL, '2026-11-26 08:00:00'),
(32, 'Kesalahan Umum saat Memakai OkHttp Interceptor', 'Ringkasan artikel tentang okhttp interceptor untuk developer Android.', 'OkHttp Interceptor adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Networking', 'Budi Santoso', 'networking,android', NULL, '2026-11-25 13:00:00'),
(33, 'Kesalahan Umum saat Memakai Paging 3', 'Ringkasan artikel tentang paging 3 untuk developer Android.', 'Paging 3 adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Android', 'Citra Lestari', 'android', NULL, '2026-11-24 18:00:00'),
(34, 'Kesalahan Umum saat Memakai Material 3', 'Ringkasan artikel tentang material 3 untuk developer Android.', 'Material 3 adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'UI/UX', 'Dimas Pratama', 'ui/ux,android', NULL, '2026-11-23 23:00:00'),
(35, 'Kesalahan Umum saat Memakai REST API', 'Ringkasan artikel tentang rest api untuk developer Android.', 'REST API adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Networking', 'Ani Rahmawati', 'networking,android', NULL, '2026-11-23 04:00:00'),
(36, 'Kesalahan Umum saat Memakai JWT', 'Ringkasan artikel tentang jwt untuk developer Android.', 'JWT adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Keamanan', 'Budi Santoso', 'keamanan,android', NULL, '2026-11-22 09:00:00'),
(37, 'Kotlin Coroutines: Studi Kasus Aplikasi Katalog Kursus', 'Ringkasan artikel tentang kotlin coroutines untuk developer Android.', 'Kotlin Coroutines adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Kotlin', 'Dimas Pratama', 'kotlin,android', NULL, '2026-11-21 14:00:00'),
(38, 'Kotlin Flow: Studi Kasus Aplikasi Katalog Kursus', 'Ringkasan artikel tentang kotlin flow untuk developer Android.', 'Kotlin Flow adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Kotlin', 'Ani Rahmawati', 'kotlin,android', NULL, '2026-11-20 19:00:00'),
(39, 'Null Safety Kotlin: Studi Kasus Aplikasi Katalog Kursus', 'Ringkasan artikel tentang null safety kotlin untuk developer Android.', 'Null Safety Kotlin adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Kotlin', 'Budi Santoso', 'kotlin,android', NULL, '2026-11-20 00:00:00'),
(40, 'Jetpack Compose: Studi Kasus Aplikasi Katalog Kursus', 'Ringkasan artikel tentang jetpack compose untuk developer Android.', 'Jetpack Compose adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Android', 'Citra Lestari', 'android', NULL, '2026-11-19 05:00:00'),
(41, 'Navigation Compose: Studi Kasus Aplikasi Katalog Kursus', 'Ringkasan artikel tentang navigation compose untuk developer Android.', 'Navigation Compose adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Android', 'Dimas Pratama', 'android', NULL, '2026-11-18 10:00:00'),
(42, 'Hilt: Studi Kasus Aplikasi Katalog Kursus', 'Ringkasan artikel tentang hilt untuk developer Android.', 'Hilt adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Android', 'Ani Rahmawati', 'android', NULL, '2026-11-17 15:00:00'),
(43, 'Retrofit: Studi Kasus Aplikasi Katalog Kursus', 'Ringkasan artikel tentang retrofit untuk developer Android.', 'Retrofit adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Networking', 'Budi Santoso', 'networking,android', NULL, '2026-11-16 20:00:00'),
(44, 'OkHttp Interceptor: Studi Kasus Aplikasi Katalog Kursus', 'Ringkasan artikel tentang okhttp interceptor untuk developer Android.', 'OkHttp Interceptor adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Networking', 'Citra Lestari', 'networking,android', NULL, '2026-11-16 01:00:00'),
(45, 'Paging 3: Studi Kasus Aplikasi Katalog Kursus', 'Ringkasan artikel tentang paging 3 untuk developer Android.', 'Paging 3 adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Android', 'Dimas Pratama', 'android', NULL, '2026-11-15 06:00:00'),
(46, 'Material 3: Studi Kasus Aplikasi Katalog Kursus', 'Ringkasan artikel tentang material 3 untuk developer Android.', 'Material 3 adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'UI/UX', 'Ani Rahmawati', 'ui/ux,android', NULL, '2026-11-14 11:00:00'),
(47, 'REST API: Studi Kasus Aplikasi Katalog Kursus', 'Ringkasan artikel tentang rest api untuk developer Android.', 'REST API adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Networking', 'Budi Santoso', 'networking,android', NULL, '2026-11-13 16:00:00'),
(48, 'JWT: Studi Kasus Aplikasi Katalog Kursus', 'Ringkasan artikel tentang jwt untuk developer Android.', 'JWT adalah salah satu materi penting dalam pengembangan aplikasi Android modern dengan Kotlin.

Pada artikel ini kita membahas konsep dasar, contoh kode yang bisa langsung dicoba, serta kesalahan yang sering terjadi saat menerapkannya di proyek nyata.

Mulailah dari contoh kecil, pahami alurnya, lalu terapkan secara bertahap. Jangan lupa menulis unit test agar perubahan berikutnya tetap aman.', 'Keamanan', 'Citra Lestari', 'keamanan,android', NULL, '2026-11-12 21:00:00');

-- Katalog kursus yang sama dengan data dummy Sesi 2 (FakeKursusRepository).
INSERT INTO kursus (id, judul, kategori, jumlah_materi, level, harga, harga_normal, peserta, deskripsi) VALUES
(1, 'Dasar Pemrograman Kotlin', 'Kotlin', 24, 'Pemula', 0, 0, 1250, 'Mulai dari variabel, fungsi, null safety, hingga collection. Cocok untuk developer Java yang ingin beralih ke Kotlin dengan cepat dan idiomatis.'),
(2, 'Kotlin Coroutines & Flow', 'Kotlin', 18, 'Menengah', 249000, 399000, 640, 'Pelajari suspend function, structured concurrency, Flow, StateFlow, dan penanganan error pada kode asinkron modern.'),
(3, 'Jetpack Compose untuk Pemula', 'Android', 30, 'Pemula', 199000, 299000, 980, 'Bangun UI deklaratif dengan composable, modifier, layout, state, dan Material 3 langkah demi langkah.'),
(4, 'Arsitektur Aplikasi Android', 'Android', 22, 'Menengah', 349000, 349000, 410, 'MVVM, Clean Architecture, Repository, Use Case, dan Dependency Injection dengan Hilt untuk aplikasi yang mudah dirawat.'),
(5, 'Room & DataStore', 'Android', 14, 'Menengah', 179000, 249000, 305, 'Simpan data lokal dengan Room, migrasi skema, relasi tabel, serta preferensi dengan DataStore.'),
(6, 'Testing Aplikasi Android', 'Android', 16, 'Mahir', 299000, 449000, 190, 'Unit test ViewModel, fake repository, UI test Compose, dan integrasi CI untuk menjaga kualitas aplikasi.'),
(7, 'Prinsip Desain UI Mobile', 'UI/UX', 12, 'Pemula', 0, 0, 870, 'Hierarki visual, tipografi, warna, spacing, dan aksesibilitas untuk antarmuka mobile yang nyaman dipakai.'),
(8, 'Figma untuk Developer', 'UI/UX', 10, 'Pemula', 99000, 149000, 520, 'Membaca desain, inspect ukuran & warna, serta menerjemahkan komponen Figma ke Compose.'),
(9, 'REST API dengan Ktor', 'Backend', 20, 'Menengah', 279000, 279000, 260, 'Membuat REST API dengan Ktor: routing, serialization, autentikasi JWT, dan koneksi database.'),
(10, 'Spring Boot dengan Kotlin', 'Backend', 26, 'Mahir', 399000, 599000, 345, 'Bangun backend production-ready dengan Spring Boot, Spring Data JPA, validasi, dan testing memakai Kotlin.');
