# RankSystem Plugin

Modern rütbe sistemi Minecraft 1.18.2 sunucuları için geliştirilmiştir.

## Özellikler

### Rütbeler
- **Savaşçı**: 1,000 öldürme, 3,000 para, 10 saat oyun süresi
- **Şövalye**: 3,000 öldürme, 6,000 para, 20 saat oyun süresi  
- **Terminatör**: 5,000 öldürme, 10,000 para, 30 saat oyun süresi
- **Soul**: 100,000 öldürme, 50,000 para, 100 saat oyun süresi

### Modern GUI Menü
- Güzel ve modern tasarım
- Gerçek zamanlı ilerleme göstergesi
- Ses efektleri ve animasyonlar
- Türkçe dil desteği

### Komutlar
- `/rütbe` - Rütbe menüsünü açar
- `/rütbe info [oyuncu]` - Oyuncu bilgilerini gösterir

### Admin Komutları
- `/rütbe setkills <oyuncu> <miktar>` - Öldürme sayısını ayarlar
- `/rütbe addkills <oyuncu> <miktar>` - Öldürme sayısını ekler  
- `/rütbe setplaytime <oyuncu> <saat>` - Oyun süresini ayarlar

## Kurulum

1. **Gereksinimler:**
   - Minecraft 1.18.2 Spigot/Paper sunucu
   - Java 17
   - Vault plugin (ekonomi için)

2. **Kurulum Adımları:**
   ```bash
   # Plugin'i derle
   mvn clean package
   
   # JAR dosyasını plugins klasörüne kopyala
   cp target/RankSystem-1.0.0.jar /path/to/server/plugins/
   
   # Sunucuyu yeniden başlat
   ```

3. **Konfigürasyon:**
   - Plugin ilk çalıştırıldığında `config.yml` dosyası otomatik oluşturulur
   - Ayarları ihtiyacınıza göre düzenleyebilirsiniz

## Permissions

- `ranksystem.use` - Rütbe sistemini kullanma (varsayılan: true)
- `ranksystem.admin` - Admin komutlarını kullanma (varsayılan: op)

## Veri Saklama

- Oyuncu verileri `plugins/RankSystem/playerdata.yml` dosyasında saklanır
- Otomatik kaydetme ve yedekleme sistemi
- Sunucu kapatıldığında tüm veriler güvenli şekilde kaydedilir

## Destek

Plugin ile ilgili sorunlar için:
- GitHub Issues kullanın
- Detaylı hata raporları paylaşın
- Sunucu versiyonu ve plugin versiyonunu belirtin

## Lisans

Bu plugin açık kaynak kodludur ve MIT lisansı altında dağıtılmaktadır.