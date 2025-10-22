# RankSystem - Modern Rütbe Sistemi

Minecraft 1.18.2 Java 17 sunucuları için geliştirilmiş modern ve kullanıcı dostu rütbe sistemi plugin'i.

## 🎯 Özellikler

- **Modern Menü Tasarımı**: Güzel ve kullanıcı dostu GUI menü sistemi
- **4 Farklı Rütbe Seviyesi**: Savaşçı, Şövalye, Terminatör ve Soul rütbeleri
- **Otomatik Rütbe Kontrolü**: Oyuncu verilerine göre otomatik rütbe güncelleme
- **Detaylı İstatistikler**: Öldürme, para ve oyun süresi takibi
- **YAML Veri Saklama**: Güvenli ve hızlı veri saklama sistemi
- **Türkçe Dil Desteği**: Tamamen Türkçe arayüz ve mesajlar

## 🏆 Rütbe Sistemi

### Savaşçı Rütbesi
- **Gereksinimler**: 1000 öldürme, 3000 para, 10 saat oyun süresi
- **Açıklama**: İlk rütbe seviyesi, güçlü bir savaşçı olmaya başladığınızı gösterir

### Şövalye Rütbesi
- **Gereksinimler**: 3000 öldürme, 6000 para, 20 saat oyun süresi
- **Açıklama**: Onurlu bir şövalye olduğunuzu gösterir, daha güçlü silahlar kullanabilirsiniz

### Terminatör Rütbesi
- **Gereksinimler**: 5000 öldürme, 10000 para, 30 saat oyun süresi
- **Açıklama**: Korkunç bir terminatör olduğunuzu gösterir, düşmanlarınız sizi gördüklerinde kaçarlar

### Soul Rütbesi
- **Gereksinimler**: 100000 öldürme, 50000 para, 100 saat oyun süresi
- **Açıklama**: Efsanevi Soul rütbesi! Artık ruhsal güçlere sahipsiniz, bu rütbe çok az kişiye nasip olur

## 📋 Komutlar

- `/rutbe` - Rütbe menüsünü açar
- `/rutbe info` - Rütbe bilgilerinizi gösterir
- `/rutbe help` - Yardım menüsünü gösterir
- `/rutbe reload` - Konfigürasyonu yeniden yükler (admin)

## 🔧 Kurulum

1. `rank-system-1.0.0.jar` dosyasını sunucunuzun `plugins` klasörüne kopyalayın
2. Sunucuyu yeniden başlatın
3. Plugin otomatik olarak `plugins/RankSystem/` klasöründe konfigürasyon dosyalarını oluşturacaktır

## ⚙️ Konfigürasyon

Plugin, `plugins/RankSystem/config.yml` dosyasında tüm ayarları saklar. Bu dosyayı düzenleyerek:

- Rütbe açılma mesajlarını özelleştirebilirsiniz
- Otomatik rütbe kontrol süresini ayarlayabilirsiniz
- Mesajları değiştirebilirsiniz

## 📊 Veri Saklama

Oyuncu verileri `plugins/RankSystem/playerdata.yml` dosyasında saklanır. Bu dosya:

- Oyuncu öldürme sayılarını
- Para miktarlarını
- Oyun sürelerini
- Mevcut rütbelerini
- Son giriş zamanlarını

içerir.

## 🎮 Kullanım

1. Oyuna giriş yapın
2. `/rutbe` komutunu yazın
3. Rütbe menüsünde mevcut durumunuzu ve gereksinimleri görün
4. Rütbelerinizi yükseltmek için gereksinimleri tamamlayın
5. Otomatik olarak yeni rütbeleriniz açılacaktır!

## 🔒 İzinler

- `ranksystem.use` - Rütbe komutunu kullanma izni (varsayılan: true)
- `ranksystem.admin` - Rütbe sistemi yönetim izni (varsayılan: op)

## 📝 Gereksinimler

- Minecraft 1.18.2
- Java 17
- Spigot/Paper sunucu

## 🐛 Hata Bildirimi

Herhangi bir hata ile karşılaştığınızda lütfen:

1. Sunucu loglarını kontrol edin
2. Plugin konfigürasyonunu kontrol edin
3. Gerekirse plugin'i yeniden yükleyin

## 📄 Lisans

Bu plugin açık kaynak kodludur ve eğitim amaçlı geliştirilmiştir.

---

**Not**: Bu plugin tamamen Türkçe dil desteği ile geliştirilmiştir ve modern Minecraft sunucuları için optimize edilmiştir.