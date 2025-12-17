-- Sinop merkez mahallelerini region tablosuna ekleme
INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Ada Mahallesi', 'Sinop', 'Merkez', 42.029260, 35.161343, 0)
ON CONFLICT (name) DO NOTHING;

INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Gelincik Mahallesi', 'Sinop', 'Merkez', 42.025798, 35.142883, 0)
ON CONFLICT (name) DO NOTHING;

INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Kaleyazısı Mahallesi', 'Sinop', 'Merkez', 42.022676, 35.142540, 0)
ON CONFLICT (name) DO NOTHING;

INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Meydankapı Mahallesi', 'Sinop', 'Merkez', 42.033577, 35.145973, 0)
ON CONFLICT (name) DO NOTHING;

INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Yeni Mahalle', 'Sinop', 'Merkez', 42.027866, 35.145931, 0)
ON CONFLICT (name) DO NOTHING;

INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Camikebir Mahallesi', 'Sinop', 'Merkez', 42.028233, 35.149792, 0)
ON CONFLICT (name) DO NOTHING;

INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Bostancılı Mahallesi', 'Sinop', 'Merkez', 42.019905, 35.150093, 0)
ON CONFLICT (name) DO NOTHING;

INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Kefevi Mahallesi', 'Sinop', 'Merkez', 42.016193, 35.137733, 0)
ON CONFLICT (name) DO NOTHING;

INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Tersane Mahallesi', 'Sinop', 'Merkez', 42.032257, 35.155144, 0)
ON CONFLICT (name) DO NOTHING;

INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('İncedayı Mahallesi', 'Sinop', 'Merkez', 42.028653, 35.155841, 0)
ON CONFLICT (name) DO NOTHING;

INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Zeytinlik Mahallesi', 'Sinop', 'Merkez', 42.036254, 35.158735, 0)
ON CONFLICT (name) DO NOTHING;

INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Osmaniye Mahallesi', 'Sinop', 'Merkez', 42.040125, 35.163452, 0)
ON CONFLICT (name) DO NOTHING;

INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Korucuk Mahallesi', 'Sinop', 'Merkez', 42.042658, 35.151327, 0)
ON CONFLICT (name) DO NOTHING;

INSERT INTO region (name, city, district, latitude, longitude, complaint_count)
VALUES ('Ordu Mahallesi', 'Sinop', 'Merkez', 42.019672, 35.146251, 0)
ON CONFLICT (name) DO NOTHING; 