-- Lima akun latihan tambahan untuk peserta & mentor (password sama untuk semuanya,
-- lihat README). Yang tersimpan hanya hash PBKDF2-HMAC-SHA256, bukan password-nya.
INSERT INTO pengguna (id, nama, email, password_hash) VALUES
(2, 'Kenny', 'kenny@yopmail.com', 'pbkdf2_sha256$210000$HTi2fsRr+Qvf37yvjfdwBw==$QXSy4m4BlOOnJLQkpo/CieH91xmdGhXn9anH14I06+8='),
(3, 'Mawan', 'mawan@yopmail.com', 'pbkdf2_sha256$210000$9lyA43hBbFct3tHf/aGLNw==$/3QA5jqCQ3Ase8KICBYUaylxRTb43k2g1U/3Egeqk4U='),
(4, 'Arafit', 'arafit@yopmail.com', 'pbkdf2_sha256$210000$Pf1x2T1ZJDOY1Oqp/taMpA==$BwCky2rQcGxg8yMEWGpzYYzAxFht0tEKvkThjTUwldQ='),
(5, 'Agil', 'agil@yopmail.com', 'pbkdf2_sha256$210000$6C4ifbqxFPjPyWAPOcmm5Q==$v/ksRO83iSFrN1gYupIDYy86guekmjVpWFsXNjSQzCo='),
(6, 'Hendi', 'hendi@yopmail.com', 'pbkdf2_sha256$210000$QcrVt60ILKlZ3t5deodq9g==$bbdTQSU1PCnntRcW1U/CkAlEgHEYjxLu8FClP5+DvMA=');
