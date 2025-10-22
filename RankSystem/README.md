# 🎖️ RankSystem - Modern Rütbe Sistemi

Minecraft 1.18.2 için modern ve güzel tasarımlı rütbe sistemi eklentisi.

## ✨ Özellikler

- 🎨 **Modern GUI Menü** - Güzel tasarlanmış, kullanıcı dostu arayüz
- 🏆 **4 Farklı Rütbe** - Savaşçı, Şövalye, Terminatör, Soul
- 📊 **İstatistik Takibi** - Öldürme, para ve oyun süresi takibi
- 💾 **Otomatik Kayıt** - Oyuncu verilerini otomatik olarak kaydetme
- 💰 **Vault Entegrasyonu** - Ekonomi sistemi desteği
- 🎯 **Gereksinim Sistemi** - Her rütbe için özel gereksinimler
- 🎆 **Görsel Efektler** - Rütbe alımında özel sesler ve efektler

## 📋 Rütbeler

### ⚔️ Savaşçı
- Öldürme: 1,000
- Para: 3,000
- Oyun Süresi: 10 saat

### ⚔️ Şövalye
- Öldürme: 3,000
- Para: 6,000
- Oyun Süresi: 20 saat

### ☠️ Terminatör
- Öldürme: 5,000
- Para: 10,000
- Oyun Süresi: 30 saat

### ✦ Soul
- Öldürme: 100,000
- Para: 50,000
- Oyun Süresi: 100 saat

## 🛠️ Kurulum

1. **Gereksinimler:**
   - Minecraft 1.18.2
   - Java 17
   - Vault eklentisi (ekonomi sistemi için)

2. **Derleme:**
   ```bash
   mvn clean package
   ```

3. **Yükleme:**
   - `target/RankSystem-1.0.0.jar` dosyasını sunucu `plugins` klasörüne kopyalayın
   - Sunucuyu yeniden başlatın

## 🎮 Komutlar

- `/rütbe` - Rütbe menüsünü açar
- Alternatif komutlar: `/rank`, `/rutbe`, `/ranks`

## ⚙️ Yapılandırma

`config.yml` dosyasından mesajları ve ayarları özelleştirebilirsiniz:

```yaml
messages:
  prefix: "&8[&6★&e Rütbe &6★&8]&r "
  rank-up: "&a✔ Tebrikler! &e%rank% &arütbesine terfi ettiniz!"
  # ... diğer mesajlar

data:
  save-interval: 300 # saniye (5 dakika)
```

## 📊 Veri Saklama

- Oyuncu verileri `plugins/RankSystem/playerdata/` klasöründe YAML formatında saklanır
- Her oyuncu için ayrı bir dosya oluşturulur: `UUID.yml`
- Veriler otomatik olarak 5 dakikada bir kaydedilir
- Oyuncu çıkış yaptığında veriler kaydedilir

## 🎨 Menü Özellikleri

- Modern ve şık tasarım
- Renk kodlu gereksinim gösterimi
- İlerleme takibi
- Parıltı efektleri
- Bilgilendirici lore metinleri
- Oyuncu istatistikleri gösterimi

## 🔧 Teknik Detaylar

- **API Version:** 1.18
- **Java Version:** 17
- **Dependencies:** Spigot API 1.18.2, Vault API
- **Build Tool:** Maven
- **Async Support:** Evet (veri kaydetme)

## 📝 Lisans

Bu proje açık kaynaklıdır ve serbestçe kullanılabilir.

## 🤝 Katkıda Bulunma

Hata bildirimleri ve özellik önerileri her zaman beklenir!

## 💡 İpuçları

- Vault ve bir ekonomi eklentisi yüklediğinizden emin olun
- İlk kurulumda `config.yml` dosyasını kontrol edin
- Oyuncu verilerini düzenli olarak yedekleyin
- Sunucu performansı için auto-save süresini ayarlayın

## 🎯 Gelecek Özellikler

- [ ] Özel rütbe komutları
- [ ] Rütbe chat prefix entegrasyonu
- [ ] Liderlik tablosu
- [ ] Daha fazla rütbe seçeneği
- [ ] MySQL desteği

---

**İyi oyunlar!** 🎮
