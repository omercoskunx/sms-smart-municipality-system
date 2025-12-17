-- Sinop için eksik mahalleleri ekle
-- Bu komutları veritabanı yönetim aracınızda (pgAdmin, DBeaver vb.) çalıştırın

-- Veritabanındaki mevcut mahalleri kontrol et
SELECT id, name, city, district, latitude, longitude, complaint_count 
FROM region 
WHERE city = 'Sinop' 
ORDER BY name;

-- Eksik mahalleleri ekle
INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Bostancılı Mahallesi', 'Sinop', 'Merkez', 42.019905, 35.150093, 0);

INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Tersane Mahallesi', 'Sinop', 'Merkez', 42.032257, 35.155144, 0);

INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Zeytinlik Mahallesi', 'Sinop', 'Merkez', 42.036254, 35.158735, 0);

INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Osmaniye Mahallesi', 'Sinop', 'Merkez', 42.040125, 35.163452, 0);

INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Korucuk Mahallesi', 'Sinop', 'Merkez', 42.042658, 35.151327, 0);

INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Ordu Mahallesi', 'Sinop', 'Merkez', 42.019672, 35.146251, 0);

-- Yeni Mahalle'nin adını düzelt (opsiyonel)
UPDATE region SET name = 'Yeni Mahallesi' WHERE name = 'Yeni Mahalle' AND city = 'Sinop';

-- Ekleme sonrası kontrol
SELECT id, name, city, district, latitude, longitude, complaint_count 
FROM region 
WHERE city = 'Sinop' 
ORDER BY name; 