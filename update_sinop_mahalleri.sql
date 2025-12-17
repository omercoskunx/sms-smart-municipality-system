-- Sinop mahalleleri için koordinat ve isim güncellemeleri
-- (sinop-neighborhoods.ts dosyasındaki değerlerle aynı)

-- Önce mevcut durumu kontrol edelim
SELECT id, name, city, district, latitude, longitude
FROM region
WHERE city = 'Sinop' AND district = 'Merkez'
ORDER BY id;

-- Eksik mahalleler için INSERT işlemleri
-- Not: Eğer zaten varsa hata vermemesi için ON CONFLICT kullanılmıştır

-- 1. Camikebir Mahallesi
INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Camikebir Mahallesi', 'Sinop', 'Merkez', 42.028233, 35.149792, 0)
ON CONFLICT (name) DO UPDATE SET latitude = 42.028233, longitude = 35.149792;

-- 2. Gelincik Mahallesi
INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Gelincik Mahallesi', 'Sinop', 'Merkez', 42.025798, 35.142883, 0)
ON CONFLICT (name) DO UPDATE SET latitude = 42.025798, longitude = 35.142883;

-- 3. Ada Mahallesi
INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Ada Mahallesi', 'Sinop', 'Merkez', 42.029260, 35.161343, 0)
ON CONFLICT (name) DO UPDATE SET latitude = 42.029260, longitude = 35.161343;

-- 4. Meydankapı Mahallesi
INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Meydankapı Mahallesi', 'Sinop', 'Merkez', 42.033577, 35.145973, 0)
ON CONFLICT (name) DO UPDATE SET latitude = 42.033577, longitude = 35.145973;

-- 5. Kaleyazısı Mahallesi
INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Kaleyazısı Mahallesi', 'Sinop', 'Merkez', 42.022676, 35.142540, 0)
ON CONFLICT (name) DO UPDATE SET latitude = 42.022676, longitude = 35.142540;

-- 6. Yeni Mahallesi (not: frontend'de "Yeni Mahalle" olarak geçiyor, isim standartlaştırması olabilir)
INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Yeni Mahallesi', 'Sinop', 'Merkez', 42.027866, 35.145931, 0)
ON CONFLICT (name) DO UPDATE SET latitude = 42.027866, longitude = 35.145931;

-- Eğer "Yeni Mahalle" ismiyle varsa, güncelle
UPDATE region SET latitude = 42.027866, longitude = 35.145931
WHERE name = 'Yeni Mahalle' AND city = 'Sinop' AND district = 'Merkez';

-- 7. Kefevi Mahallesi
INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Kefevi Mahallesi', 'Sinop', 'Merkez', 42.016193, 35.137733, 0)
ON CONFLICT (name) DO UPDATE SET latitude = 42.016193, longitude = 35.137733;

-- 8. İncedayı Mahallesi
INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('İncedayı Mahallesi', 'Sinop', 'Merkez', 42.028653, 35.155841, 0)
ON CONFLICT (name) DO UPDATE SET latitude = 42.028653, longitude = 35.155841;

-- 9. Bostancılı Mahallesi
INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Bostancılı Mahallesi', 'Sinop', 'Merkez', 42.019905, 35.150093, 0)
ON CONFLICT (name) DO UPDATE SET latitude = 42.019905, longitude = 35.150093;

-- 10. Tersane Mahallesi
INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Tersane Mahallesi', 'Sinop', 'Merkez', 42.032257, 35.155144, 0)
ON CONFLICT (name) DO UPDATE SET latitude = 42.032257, longitude = 35.155144;

-- 11. Zeytinlik Mahallesi
INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Zeytinlik Mahallesi', 'Sinop', 'Merkez', 42.036254, 35.158735, 0)
ON CONFLICT (name) DO UPDATE SET latitude = 42.036254, longitude = 35.158735;

-- 12. Osmaniye Mahallesi
INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Osmaniye Mahallesi', 'Sinop', 'Merkez', 42.040125, 35.163452, 0)
ON CONFLICT (name) DO UPDATE SET latitude = 42.040125, longitude = 35.163452;

-- 13. Korucuk Mahallesi
INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Korucuk Mahallesi', 'Sinop', 'Merkez', 42.042658, 35.151327, 0)
ON CONFLICT (name) DO UPDATE SET latitude = 42.042658, longitude = 35.151327;

-- 14. Ordu Mahallesi
INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Ordu Mahallesi', 'Sinop', 'Merkez', 42.019672, 35.146251, 0)
ON CONFLICT (name) DO UPDATE SET latitude = 42.019672, longitude = 35.146251;

-- Son durumu kontrol et
SELECT id, name, city, district, latitude, longitude
FROM region
WHERE city = 'Sinop' AND district = 'Merkez'
ORDER BY id; 