#!/bin/bash

# Directorio de destino
DEST_DIR="app/src/main/assets/stickers/stickers_pro_pack_3"
mkdir -p "$DEST_DIR"

# Lista de URLs
URLS=(
    "https://media0.giphy.com/media/Pv6eTiHrRihB6rWLc0/giphy.gif"
    "https://media2.giphy.com/media/yGhIqFuOx84KY/giphy.gif"
    "https://media4.giphy.com/media/9OI5NbeBlmoLLI0out/giphy.gif"
    "https://media4.giphy.com/media/axZc5RSMXQqDm/giphy.gif"
    "https://media3.giphy.com/media/CZVWsYLQT9NZk8iwMF/giphy.gif"
    "https://media2.giphy.com/media/LMnaw2lESuKnd42hnk/giphy.gif"
)

echo "🚀 Optimizando stickers para WhatsApp (< 500KB)..."

for i in "${!URLS[@]}"; do
    url="${URLS[$i]}"
    output_gif="temp_$i.gif"
    output_webp="$DEST_DIR/giphy_sticker_$i.webp"
    
    echo "📥 Descargando: $url"
    curl -L "$url" -o "$output_gif"
    
    echo "🔄 Optimizando y Convirtiendo..."
    # 1. Redimensionar a 512x512
    # 2. Reducir FPS a 12 (suficiente para stickers)
    # 3. Limitar a máximo 3 segundos para ahorrar espacio
    ffmpeg -i "$output_gif" -t 3 -vf "fps=12,scale=512:512:force_original_aspect_ratio=decrease,pad=512:512:(ow-iw)/2:(oh-ih)/2:color=#00000000" -y "resized_$i.gif"
    
    # Usar q=50 y lossy comprimido para asegurar < 500KB
    gif2webp -lossy -q 50 "resized_$i.gif" -o "$output_webp"
    
    size=$(du -k "$output_webp" | cut -f1)
    echo "📊 Tamaño final: ${size}KB"
    
    # Si sigue siendo muy grande, intentamos q=30
    if [ "$size" -gt 490 ]; then
        echo "⚠️  Aún muy grande, comprimiendo más..."
        gif2webp -lossy -q 30 "resized_$i.gif" -o "$output_webp"
        size=$(du -k "$output_webp" | cut -f1)
        echo "📊 Nuevo tamaño: ${size}KB"
    fi

    # Limpieza temporal
    rm "$output_gif" "resized_$i.gif"
    
    echo "✅ Sticker $i listo."
done

# Copiar uno como tray_icon
cp "$DEST_DIR/giphy_sticker_0.webp" "$DEST_DIR/tray_icon.webp"

echo "✨ Packs optimizados."
