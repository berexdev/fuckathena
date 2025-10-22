# RankSystem Plugin

Modern ve güzel tasarımlı rütbe sistemi plugin'i Minecraft 1.18.2 Java 17 sunucuları için.

## Özellikler

### 🏆 Rütbe Sistemi
- **Savaşçı**: 1000 öldürme, 3000 para, 10 saat oyun süresi
- **Şövalye**: 3000 öldürme, 6000 para, 20 saat oyun süresi  
- **Terminatör**: 5000 öldürme, 10000 para, 30 saat oyun süresi
- **Soul**: 100000 öldürme, 50000 para, 100 saat oyun süresi

### 🎨 Modern GUI
- Güzel ve modern menü tasarımı
- Renkli ve detaylı bilgi panelleri
- İnteraktif rütbe kartları
- Gerçek zamanlı ilerleme takibi

### 📊 Takip Sistemi
- Oyuncu öldürme sayısı
- Para miktarı (Vault entegrasyonu)
- Oyun süresi takibi
- Otomatik veri kaydetme

## Kurulum

### Gereksinimler
- Minecraft 1.18.2 Spigot/Paper sunucusu
- Java 17
- Vault plugin'i
- Bir ekonomi plugin'i (EssentialsX, CMI, vb.)

### Adımlar
1. `RankSystem.jar` dosyasını sunucunuzun `plugins` klasörüne koyun
2. Sunucuyu başlatın
3. `plugins/RankSystem/config.yml` dosyasını isteğinize göre düzenleyin
4. `/rütbe reload` komutu ile konfigürasyonu yeniden yükleyin

## Komutlar

### Oyuncu Komutları
- `/rütbe` - Rütbe menüsünü açar
- `/rank` - Alternatif komut
- `/rutbe` - Türkçe karakter olmayan alternatif

### Admin Komutları
- `/rütbe reload` - Konfigürasyonu yeniden yükler
- `/rütbe reset <oyuncu>` - Oyuncunun verilerini sıfırlar
- `/rütbe addkill <oyuncu> <miktar>` - Oyuncuya öldürme ekler

## İzinler

```yaml
ranksystem.use: true          # Temel rütbe komutunu kullanma
ranksystem.admin: op          # Admin komutları
```

## Konfigürasyon

### Mesajları Özelleştirme
```yaml
messages:
  prefix: "&8[&6RankSystem&8] &r"
  rank-upgraded: "&a&lTebrikler! &f{rank} &arütbesine yükseldiniz!"
  requirements-not-met: "&cGereksinimleriniz karşılanmıyor!"
```

### Rütbe Gereksinimlerini Değiştirme
```yaml
ranks:
  YeniRütbe:
    kills: 2000
    money: 5000
    playtime: 54000  # 15 saat (saniye)
    display-name: "&d&lYeni Rütbe"
    material: "DIAMOND_AXE"
```

### GUI Ayarları
```yaml
gui:
  title: "&8» &6&lRÜTBE SİSTEMİ &8«"
  size: 54
```

## Derleme

### Maven ile derleme:
```bash
mvn clean package
```

Derlenmiş `.jar` dosyası `target/` klasöründe oluşacaktır.

## Özellikler Detayı

### 🎯 Otomatik Rütbe Yükseltme
- Oyuncu gereksinimleri karşıladığında otomatik yükseltme
- Öldürme yaptığında anlık kontrol
- Menü açıldığında kontrol

### 💾 Veri Yönetimi
- YAML tabanlı veri saklama
- Otomatik kaydetme sistemi
- Sunucu kapanışında güvenli kaydetme

### 🎨 Modern Tasarım
- Sınırları cam panellerle çerçeveleme
- Renkli ve anlamlı ikonlar
- Detaylı bilgi tooltipleri
- İnteraktif butonlar

### 🔧 Admin Araçları
- Oyuncu verilerini sıfırlama
- Manuel öldürme ekleme
- Konfigürasyon yenileme
- Detaylı log sistemi

## Sorun Giderme

### Plugin yüklenmiyor
- Java 17 kullandığınızdan emin olun
- Vault plugin'inin yüklü olduğunu kontrol edin
- Console loglarını kontrol edin

### Ekonomi çalışmıyor
- Vault ve ekonomi plugin'inin doğru yüklendiğini kontrol edin
- `/plugins` komutu ile plugin durumunu kontrol edin

### Veriler kayboldu
- `plugins/RankSystem/playerdata.yml` dosyasını kontrol edin
- Yedek dosyalarınızı kontrol edin

## Destek

Herhangi bir sorun yaşarsanız:
1. Console loglarını kontrol edin
2. Konfigürasyon dosyasını kontrol edin
3. Plugin versiyonunu kontrol edin

## Lisans

Bu plugin açık kaynak kodludur ve özelleştirilebilir.