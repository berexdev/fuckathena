# Rütbe Sistemi (Rank System)

Modern ve güzel arayüzlü Minecraft 1.18.2 rütbe sistemi plugini.

## Özellikler

- **4 Farklı Rütbe:**
  - 🗡️ Savaşçı - 1000 öldürme, 3000 para, 10 saat
  - ⚔️ Şövalye - 3000 öldürme, 6000 para, 20 saat
  - 💀 Terminatör - 5000 öldürme, 10000 para, 30 saat
  - 👻 Soul - 100000 öldürme, 50000 para, 100 saat

- **Modern GUI Menü Sistemi**
- **Otomatik İstatistik Takibi** (Öldürme, Para, Oyun Süresi)
- **Vault Entegrasyonu** (Ekonomi sistemi için)
- **Türkçe Dil Desteği**

## Gereksinimler

- Minecraft 1.18.2
- Java 17
- Spigot/Paper Server
- Vault Plugin
- Ekonomi Plugini (EssentialsX, etc.)

## Kurulum

1. Plugin'i derleyin:
   ```bash
   mvn clean package
   ```

2. Oluşan `RankSystem-1.0.0.jar` dosyasını sunucunuzun `plugins` klasörüne atın

3. Vault ve bir ekonomi plugini kurduğunuzdan emin olun

4. Sunucuyu başlatın

5. `config.yml` dosyasını isteğinize göre düzenleyin

## Komutlar

- `/rütbe` - Rütbe menüsünü açar
- `/rank` - Alternatif komut
- `/rutbe` - Alternatif komut (Türkçe karakter olmadan)

## İzinler

- `ranksystem.use` - Rütbe sistemini kullanma (Varsayılan: true)
- `ranksystem.admin` - Admin izinleri (Varsayılan: op)

## Rütbe İzinleri

- `ranksystem.rank.savasci` - Savaşçı rütbesi
- `ranksystem.rank.sovalye` - Şövalye rütbesi
- `ranksystem.rank.terminator` - Terminatör rütbesi
- `ranksystem.rank.soul` - Soul rütbesi

## Yapılandırma

`config.yml` dosyasından rütbe gereksinimlerini, mesajları ve diğer ayarları özelleştirebilirsiniz.

## Nasıl Çalışır?

1. Oyuncular `/rütbe` komutu ile menüyü açar
2. Menüde mevcut istatistikleri ve alabilecekleri rütbeler görünür
3. Yeşil (Emerald Block) = Aktif rütbe
4. Altın (Gold Block) = Alınabilir rütbe (Tıklayarak alın)
5. Kırmızı (Redstone Block) = Kilitli rütbe
6. Rütbe alındığında para çekilir ve özel izinler verilir

## Destek

Sorunlar için GitHub Issues kullanabilirsiniz.

## Lisans

Bu proje açık kaynaklıdır.
