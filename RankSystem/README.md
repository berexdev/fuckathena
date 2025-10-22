# RankSystem - Minecraft 1.18.2 Rütbe Sistemi

Modern ve güzel tasarımlı Minecraft rütbe sistemi plugini.

## Özellikler

- 🎨 **Modern GUI Menü**: Güzel ve kullanıcı dostu arayüz
- 🏆 **4 Farklı Rütbe**: Savaşçı, Şövalye, Terminatör ve Soul
- 📊 **İstatistik Takibi**: Öldürme sayısı, para ve oyun süresi
- 💾 **Veritabanı Desteği**: SQLite ve MySQL desteği
- 🔧 **Admin Komutları**: Oyuncu verilerini yönetme
- 💰 **Ekonomi Entegrasyonu**: Vault desteği (opsiyonel)

## Rütbeler ve Gereksinimleri

| Rütbe | Öldürme | Para | Oyun Süresi |
|-------|---------|------|-------------|
| Savaşçı | 1,000 | 3,000 | 10 saat |
| Şövalye | 3,000 | 6,000 | 20 saat |
| Terminatör | 5,000 | 10,000 | 30 saat |
| Soul | 100,000 | 50,000 | 100 saat |

## Komutlar

### Oyuncu Komutları
- `/rutbe` - Rütbe menüsünü açar
- `/rank` - Rütbe menüsünü açar (alternatif)

### Admin Komutları
- `/rutbeadmin set <oyuncu> <rütbe>` - Oyuncunun rütbesini ayarlar
- `/rutbeadmin addkills <oyuncu> <miktar>` - Oyuncuya öldürme ekler
- `/rutbeadmin setmoney <oyuncu> <miktar>` - Oyuncunun parasını ayarlar
- `/rutbeadmin setplaytime <oyuncu> <saat>` - Oyuncunun oyun süresini ayarlar
- `/rutbeadmin info <oyuncu>` - Oyuncu bilgilerini gösterir
- `/rutbeadmin reload` - Konfigurasyonu yeniler

## Kurulum

1. Plugin JAR dosyasını sunucunuzun `plugins` klasörüne koyun
2. Sunucuyu başlatın
3. `plugins/RankSystem/config.yml` dosyasını ihtiyaçlarınıza göre düzenleyin
4. `/rutbeadmin reload` komutu ile değişiklikleri uygulayın

## Gereksinimler

- Minecraft 1.18.2 (Paper/Spigot)
- Java 17+
- Vault (Ekonomi özellikleri için - opsiyonel)

## Derleme

```bash
cd /workspace/RankSystem
mvn clean package
```

Derlenmiş JAR dosyası `target/RankSystem-1.0.0.jar` konumunda oluşacaktır.

## Lisans

Bu proje özel kullanım içindir.