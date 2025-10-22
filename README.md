# RankSystem - Modern Rütbe Sistemi

Minecraft 1.18.2 Java 17 sunucuları için geliştirilmiş modern rütbe sistemi plugin'i.

## Özellikler

- 🎯 **4 Farklı Rütbe Seviyesi**: Varsayılan, Savaşçı, Şövalye, Terminatör, Soul
- 🎨 **Modern GUI Menü**: Kullanıcı dostu arayüz tasarımı
- 📊 **Detaylı İstatistikler**: Öldürme, para ve oyun süresi takibi
- 💾 **SQLite Veritabanı**: Güvenli veri saklama
- ⚡ **Asenkron İşlemler**: Sunucu performansını etkilemeyen veritabanı işlemleri
- 🔄 **Otomatik Rütbe Yükseltme**: Gereksinimler karşılandığında otomatik yükseltme

## Rütbe Gereksinimleri

| Rütbe | Öldürme | Para | Oyun Süresi |
|-------|---------|------|-------------|
| **Savaşçı** | 1,000 | 3,000 | 10 saat |
| **Şövalye** | 3,000 | 6,000 | 20 saat |
| **Terminatör** | 5,000 | 10,000 | 30 saat |
| **Soul** | 100,000 | 50,000 | 100 saat |

## Kurulum

1. `RankSystem-1.0.0.jar` dosyasını sunucunuzun `plugins` klasörüne kopyalayın
2. Sunucuyu yeniden başlatın
3. Plugin otomatik olarak `plugins/RankSystem/` klasöründe config dosyalarını oluşturacak

## Kullanım

### Komutlar
- `/rutbe` - Rütbe menüsünü açar
- `/rutbe yardım` - Yardım menüsünü gösterir

### Menü Özellikleri
- **Mevcut Rütbe**: Oyuncunun şu anki rütbesi ve istatistikleri
- **Rütbe Listesi**: Tüm rütbeler ve gereksinimleri
- **İlerleme Takibi**: Eksik gereksinimlerin gösterilmesi
- **Otomatik Güncelleme**: Gerçek zamanlı istatistik güncellemeleri

## Teknik Detaylar

### Gereksinimler
- Minecraft 1.18.2
- Java 17
- Spigot/Paper sunucu

### Bağımlılıklar
- Spigot API 1.18.2
- SQLite JDBC Driver

### Veritabanı
Plugin SQLite veritabanı kullanır ve `plugins/RankSystem/ranksystem.db` dosyasında verileri saklar.

## Geliştirici Notları

### Proje Yapısı
```
src/main/java/com/ranksystem/
├── RankSystem.java          # Ana plugin sınıfı
├── Rank.java               # Rütbe enum'u
├── PlayerData.java         # Oyuncu veri modeli
├── commands/
│   └── RankCommand.java    # Rütbe komutu
├── database/
│   └── DatabaseManager.java # Veritabanı yönetimi
├── gui/
│   └── RankMenu.java       # GUI menü sistemi
├── listeners/
│   └── PlayerListener.java # Event listener'lar
└── managers/
    └── PlayerDataManager.java # Oyuncu veri yöneticisi
```

### Özelleştirme
- Rütbe gereksinimleri `Rank.java` dosyasından değiştirilebilir
- Menü tasarımı `RankMenu.java` dosyasından özelleştirilebilir
- Mesajlar `config.yml` dosyasından düzenlenebilir

## Lisans

Bu proje MIT lisansı altında lisanslanmıştır.

## Destek

Herhangi bir sorun veya öneri için GitHub Issues kullanabilirsiniz.