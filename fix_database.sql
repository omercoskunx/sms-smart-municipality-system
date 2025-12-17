-- ADIM 1: Veritabanı şemasını kontrol et
SELECT column_name, data_type 
FROM information_schema.columns 
WHERE table_name = 'region';

-- ADIM 2: Eğer latitude ve longitude sütunları yoksa ekle
ALTER TABLE region ADD COLUMN IF NOT EXISTS latitude decimal(21,6);
ALTER TABLE region ADD COLUMN IF NOT EXISTS longitude decimal(21,6);

-- ADIM 3: Bölgelerdeki mevcut değerleri kontrol et
SELECT id, name, city, district, latitude, longitude FROM region;

-- ADIM 4: Koordinat değerlerini ekle (update_region_coordinates.sql dosyasındaki değerlerle aynı)
-- Sinop merkez mahalleleri için koordinat güncellemeleri
UPDATE region SET latitude = 42.027233, longitude = 35.151165 WHERE name = 'Sinop Merkez';
UPDATE region SET latitude = 42.029260, longitude = 35.161343 WHERE name = 'Ada Mahallesi';
UPDATE region SET latitude = 42.025798, longitude = 35.142883 WHERE name = 'Gelincik Mahallesi';
UPDATE region SET latitude = 42.022676, longitude = 35.142540 WHERE name = 'Kaleyazısı Mahallesi';
UPDATE region SET latitude = 42.033577, longitude = 35.145973 WHERE name = 'Meydankapı Mahallesi';
UPDATE region SET latitude = 42.027866, longitude = 35.145931 WHERE name = 'Yeni Mahalle';
UPDATE region SET latitude = 42.028233, longitude = 35.149792 WHERE name = 'Camikebir Mahallesi';
UPDATE region SET latitude = 42.019905, longitude = 35.150093 WHERE name = 'Bostancılı Mahallesi';
UPDATE region SET latitude = 42.016193, longitude = 35.137733 WHERE name = 'Kefevi Mahallesi';
UPDATE region SET latitude = 42.032257, longitude = 35.155144 WHERE name = 'Tersane Mahallesi';

-- ADIM 5: Son durumu kontrol et
SELECT id, name, city, district, latitude, longitude FROM region; 