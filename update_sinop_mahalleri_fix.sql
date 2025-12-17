-- Sinop mahalleleri için düzeltme ve eksik mahalleleri ekleme
-- (sinop-neighborhoods.ts dosyasındaki değerlerle uyumlu olması için)

-- 1. Mahalle isimlerini düzeltme (Mahallesi eki olmayanlara ekleme)

-- Tersane -> Tersane Mahallesi
UPDATE region 
SET name = 'Tersane Mahallesi' 
WHERE name = 'Tersane' AND city = 'Sinop' AND district = 'Merkez';

-- Zeytinlik -> Zeytinlik Mahallesi
UPDATE region 
SET name = 'Zeytinlik Mahallesi' 
WHERE name = 'Zeytinlik' AND city = 'Sinop' AND district = 'Merkez';

-- Osmaniye -> Osmaniye Mahallesi
UPDATE region 
SET name = 'Osmaniye Mahallesi' 
WHERE name = 'Osmaniye' AND city = 'Sinop' AND district = 'Merkez';

-- 2. Eksik mahalleleri ekleme

-- Korucuk Mahallesi (Eksikse ekle)
INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Korucuk Mahallesi', 'Sinop', 'Merkez', 42.042658, 35.151327, 0)
ON CONFLICT (name) DO UPDATE SET latitude = 42.042658, longitude = 35.151327;

-- Ordu Mahallesi (Eksikse ekle)
INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Ordu Mahallesi', 'Sinop', 'Merkez', 42.019672, 35.146251, 0)
ON CONFLICT (name) DO UPDATE SET latitude = 42.019672, longitude = 35.146251;

-- 3. Son durumu kontrol et
SELECT id, name, city, district, latitude, longitude
FROM region
WHERE city = 'Sinop' AND district = 'Merkez'
ORDER BY name; 