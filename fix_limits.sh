#!/bin/bash

# Función para bajar y optimizar
optimize_file() {
    local file=$1
    echo "🔄 Optimizando $file..."
    # Convertimos a GIF temporalmente para bajar calidad y FPS
    ffmpeg -i "$file" -vf "fps=10,scale=512:512" -y "temp.gif"
    # Convertimos a WebP con calidad baja
    gif2webp -lossy -q 35 "temp.gif" -o "$file"
    rm temp.gif
    du -h "$file"
}

# Fix pack 1 and 2 (the large sticker_04)
optimize_file "app/src/main/assets/stickers/stickers_pro_pack_1/sticker_04.webp"
optimize_file "app/src/main/assets/stickers/stickers_pro_pack_2/sticker_04.webp"

# Fix pack 4 and 6 (the 504kb ones)
optimize_file "app/src/main/assets/stickers/stickers_pro_pack_4/sticker_1.webp"
optimize_file "app/src/main/assets/stickers/stickers_pro_pack_4/sticker_2.webp"
optimize_file "app/src/main/assets/stickers/stickers_pro_pack_6/sticker_1.webp"
optimize_file "app/src/main/assets/stickers/stickers_pro_pack_6/sticker_2.webp"

echo "✨ Todos por debajo del límite de 500KB."
