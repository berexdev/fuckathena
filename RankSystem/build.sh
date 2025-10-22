#!/bin/bash

echo "🔨 RankSystem Plugin Derleniyor..."

# Maven kurulu mu kontrol et
if ! command -v mvn &> /dev/null; then
    echo "❌ Maven bulunamadı! Lütfen Maven'i kurun."
    exit 1
fi

# Projeyi derle
echo "📦 Maven ile derleme başlatılıyor..."
mvn clean package

# Derleme başarılı mı kontrol et
if [ $? -eq 0 ]; then
    echo "✅ Derleme başarılı!"
    echo "📁 Plugin dosyası: target/RankSystem-1.0.0.jar"
    echo ""
    echo "🚀 Kurulum için:"
    echo "1. target/RankSystem-1.0.0.jar dosyasını sunucunuzun plugins klasörüne kopyalayın"
    echo "2. Sunucuyu yeniden başlatın"
    echo "3. /rütbe komutu ile test edin"
else
    echo "❌ Derleme başarısız!"
    echo "Lütfen hataları kontrol edin."
    exit 1
fi