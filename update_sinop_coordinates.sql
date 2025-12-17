-- Sinop mahallelerine koordinatları ekleme
UPDATE region SET latitude = 42.029260, longitude = 35.161343 WHERE name = 'Ada Mahallesi';
UPDATE region SET latitude = 42.025798, longitude = 35.142883 WHERE name = 'Gelincik Mahallesi';
UPDATE region SET latitude = 42.027866, longitude = 35.145931 WHERE name = 'Yeni Mahallesi';
UPDATE region SET latitude = 42.016193, longitude = 35.137733 WHERE name = 'Kefevi Mahallesi';
UPDATE region SET latitude = 42.033577, longitude = 35.145973 WHERE name = 'Meydankapı Mahallesi';
UPDATE region SET latitude = 42.028653, longitude = 35.155841 WHERE name = 'İncedayı Mahallesi';
UPDATE region SET latitude = 42.028233, longitude = 35.149792 WHERE name = 'Camikebir Mahallesi';
UPDATE region SET latitude = 42.022676, longitude = 35.142540 WHERE name = 'Kaleyazısı Mahallesi';

-- Güncellenen değerleri kontrol et
SELECT id, name, latitude, longitude FROM region; 