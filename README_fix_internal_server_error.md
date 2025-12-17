# Internal Server Error Çözümü

Uygulamadaki internal server error sorunu, veritabanı şemasıyla kod arasındaki uyumsuzluktan kaynaklanıyor. Aşağıdaki adımları izleyerek sorunu çözebilirsiniz:

## 1. Uygulamayı durdur

İlk olarak çalışan uygulamayı durdurun (CTRL+C veya terminalde çalışan uygulamayı kapatın).

## 2. Veritabanını güncelle

Veritabanınıza bağlanın ve `fix_database.sql` dosyasındaki SQL komutlarını çalıştırın:

```bash
# PostgreSQL için
psql -U <kullanıcı_adı> -d <veritabanı_adı> -f fix_database.sql

# MySQL için
mysql -u <kullanıcı_adı> -p <veritabanı_adı> < fix_database.sql

# veya veritabanı yönetim aracı kullanarak dosyayı çalıştırın
# (pgAdmin, MySQL Workbench, vb.)
```

## 3. Uygulamayı temiz bir şekilde başlat

```bash
./mvnw clean package -DskipTests
./mvnw
```

## 4. Sonraki adımlar

Uygulama başarıyla başladıktan sonra:

1. Admin panelinde bölgeleri görüntüleyebilmeniz gerekiyor
2. Kullanıcı şikayet oluşturduğunda:
   - Leaflet haritasında konum seçildiğinde konum bilgisi kaydedilecek
   - En yakın bölge otomatik atanacak
   - Kategoriye göre çalışan otomatik atanacak

## Sorun devam ederse

Eğer hata devam ederse, aşağıdaki bilgileri kontrol edin:

1. Uygulama loglarında hata mesajlarına bakın
2. Veritabanı tablolarının doğru şekilde güncellendiğinden emin olun
3. Entity sınıflarının (Region.java) ve DTO sınıflarının (RegionDTO.java) doğru şekilde güncellendiğinden emin olun
4. RegionMapper'ın doğru çalıştığından emin olun
