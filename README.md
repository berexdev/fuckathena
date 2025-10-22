# RankSystem - Minecraft 1.18.2 Rütbe Sistemi

Modern ve kullanıcı dostu bir Minecraft rütbe sistemi plugin'i.

## Özellikler

### 🎯 Rütbeler
- **Savaşçı**: 1000 öldürme, 3000 para, 10 saat oyun süresi
- **Şövalye**: 3000 öldürme, 6000 para, 20 saat oyun süresi  
- **Terminatör**: 5000 öldürme, 10000 para, 30 saat oyun süresi
- **Soul**: 100000 öldürme, 50000 para, 100 saat oyun süresi

### 🎨 Modern GUI
- 54 slot'luk modern menü tasarımı
- Renkli ve görsel rütbe gösterimi
- İlerleme durumu gösterimi
- Oyuncu istatistikleri

### ⚡ Otomatik Sistemler
- Otomatik rütbe yükseltme
- Oyuncu verilerini otomatik kaydetme
- Oyun süresi takibi
- Öldürme sayısı takibi

## Kurulum

1. `rank-system-1.0.0.jar` dosyasını sunucunuzun `plugins` klasörüne kopyalayın
2. Sunucuyu yeniden başlatın
3. Plugin otomatik olarak `config.yml` dosyasını oluşturacak

## Komutlar

- `/rutbe` - Rütbe menüsünü açar
- `/rutbe info` - Rütbe bilgilerinizi gösterir
- `/rutbe help` - Yardım menüsünü gösterir
- `/rutbe reload` - Config dosyasını yeniden yükler (Admin)

## İzinler

- `ranksystem.use` - Rütbe sistemini kullanma (Varsayılan: true)
- `ranksystem.admin` - Admin komutları (Varsayılan: op)

## Bağımlılıklar

- **PlaceholderAPI** (Opsiyonel) - Placeholder desteği için
- **Vault** (Opsiyonel) - Ekonomi sistemi entegrasyonu için

## Konfigürasyon

Plugin `config.yml` dosyası ile tamamen özelleştirilebilir:

- Rütbe gereksinimleri
- Mesajlar
- GUI ayarları
- Veritabanı ayarları
- Ödül sistemi

## Veri Saklama

Oyuncu verileri `playerdata.yml` dosyasında saklanır:
- Öldürme sayısı
- Para miktarı
- Oyun süresi
- Mevcut rütbe

## Teknik Detaylar

- **Minecraft Sürümü**: 1.18.2
- **Java Sürümü**: 17+
- **API**: Spigot API
- **Build Tool**: Maven

## Geliştirici

Bu plugin modern Java 17 özellikleri kullanılarak geliştirilmiştir ve performans odaklıdır.

## Lisans

Bu proje MIT lisansı altında lisanslanmıştır.