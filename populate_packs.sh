#!/bin/bash

# Función para bajar y optimizar
process_sticker() {
    local url=$1
    local dest=$2
    local name=$3
    
    echo "📥 Descargando $name de $url..."
    curl -L "$url" -o "temp.gif"
    
    # Optimizamos a 512x512, 12fps, máximo 2.5 segundos para asegurar espacio
    ffmpeg -i "temp.gif" -t 2.5 -vf "fps=12,scale=512:512:force_original_aspect_ratio=decrease,pad=512:512:(ow-iw)/2:(oh-ih)/2:color=#00000000" -y "resized.gif"
    
    # Compresión para WhatsApp (< 500KB)
    gif2webp -lossy -q 45 "resized.gif" -o "$dest/$name.webp"
    
    rm temp.gif resized.gif
}

# Pack 1: Dancing
mkdir -p app/src/main/assets/stickers/stickers_pro_pack_1
process_sticker "https://media.giphy.com/media/opvm3FXT2qYus/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_1" "sticker_0"
process_sticker "https://media.giphy.com/media/NitS36ljNxQcfT0QIT/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_1" "sticker_1"
process_sticker "https://media.giphy.com/media/ElIvMEwikysDK/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_1" "sticker_2"
process_sticker "https://media.giphy.com/media/l3q2PZPh9i2SxD5O8/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_1" "sticker_3"
process_sticker "https://media2.giphy.com/media/LMnaw2lESuKnd42hnk/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_1" "sticker_4"
process_sticker "https://media.giphy.com/media/10Bb1Bq7BMi9Co/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_1" "sticker_5"
cp app/src/main/assets/stickers/stickers_pro_pack_1/sticker_0.webp app/src/main/assets/stickers/stickers_pro_pack_1/tray_icon.webp

# Pack 2: Animals
mkdir -p app/src/main/assets/stickers/stickers_pro_pack_2
process_sticker "https://media.giphy.com/media/CAKpbsAk91a9sT5Nak/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_2" "sticker_0"
process_sticker "https://media.giphy.com/media/hY8zxeuFn4tjRw0SXf/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_2" "sticker_1"
process_sticker "https://media.giphy.com/media/CZVWsYLQT9NZk8iwMF/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_2" "sticker_2"
process_sticker "https://media.giphy.com/media/c2BbRRh67drLG/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_2" "sticker_3"
process_sticker "https://media3.giphy.com/media/vR46Q7xS3E72U/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_2" "sticker_4"
process_sticker "https://media0.giphy.com/media/iXU6u8g1D2f0NqM70J/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_2" "sticker_5"
cp app/src/main/assets/stickers/stickers_pro_pack_2/sticker_0.webp app/src/main/assets/stickers/stickers_pro_pack_2/tray_icon.webp

# Pack 3: Funny
mkdir -p app/src/main/assets/stickers/stickers_pro_pack_3
process_sticker "https://media0.giphy.com/media/Pv6eTiHrRihB6rWLc0/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_3" "sticker_0"
process_sticker "https://media2.giphy.com/media/yGhIqFuOx84KY/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_3" "sticker_1"
process_sticker "https://media4.giphy.com/media/9OI5NbeBlmoLLI0out/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_3" "sticker_2"
process_sticker "https://media4.giphy.com/media/axZc5RSMXQqDm/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_3" "sticker_3"
process_sticker "https://media.giphy.com/media/3oriff4q6fUUp8x5S0/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_3" "sticker_4"
process_sticker "https://media.giphy.com/media/I8m030i2Lh7tL1qP8F/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_3" "sticker_5"
cp app/src/main/assets/stickers/stickers_pro_pack_3/sticker_0.webp app/src/main/assets/stickers/stickers_pro_pack_3/tray_icon.webp

# Pack 4: Elite
mkdir -p app/src/main/assets/stickers/stickers_pro_pack_4
process_sticker "https://media.giphy.com/media/opvm3FXT2qYus/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_4" "sticker_0"
process_sticker "https://media.giphy.com/media/NitS36ljNxQcfT0QIT/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_4" "sticker_1"
process_sticker "https://media.giphy.com/media/ElIvMEwikysDK/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_4" "sticker_2"
process_sticker "https://media.giphy.com/media/l3q2PZPh9i2SxD5O8/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_4" "sticker_3"
process_sticker "https://media2.giphy.com/media/LMnaw2lESuKnd42hnk/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_4" "sticker_4"
process_sticker "https://media.giphy.com/media/10Bb1Bq7BMi9Co/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_4" "sticker_5"
cp app/src/main/assets/stickers/stickers_pro_pack_4/sticker_0.webp app/src/main/assets/stickers/stickers_pro_pack_4/tray_icon.webp

# Pack 5 & 6 (Mixed from Giphy list)
mkdir -p app/src/main/assets/stickers/stickers_pro_pack_5
process_sticker "https://media.giphy.com/media/f2SxrK0Ye9JM8zpvxi/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_5" "sticker_0"
process_sticker "https://media.giphy.com/media/3XtJmVnsvdAJudsK0n/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_5" "sticker_1"
process_sticker "https://media.giphy.com/media/c8MCqsK9RSolIBnDoD/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_5" "sticker_2"
process_sticker "https://media.giphy.com/media/lYkVVbiT4P8qVmcWFY/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_5" "sticker_3"
process_sticker "https://media.giphy.com/media/Znpwxa4Aa2bUtH13QW/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_5" "sticker_4"
process_sticker "https://media.giphy.com/media/L6zY306XInl7AnD4q7/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_5" "sticker_5"
cp app/src/main/assets/stickers/stickers_pro_pack_5/sticker_0.webp app/src/main/assets/stickers/stickers_pro_pack_5/tray_icon.webp

mkdir -p app/src/main/assets/stickers/stickers_pro_pack_6
process_sticker "https://media.giphy.com/media/3orif03IdTih47mIqA/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_6" "sticker_0"
process_sticker "https://media.giphy.com/media/opvm3FXT2qYus/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_6" "sticker_1"
process_sticker "https://media.giphy.com/media/NitS36ljNxQcfT0QIT/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_6" "sticker_2"
process_sticker "https://media.giphy.com/media/ElIvMEwikysDK/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_6" "sticker_3"
process_sticker "https://media.giphy.com/media/l3q2PZPh9i2SxD5O8/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_6" "sticker_4"
process_sticker "https://media2.giphy.com/media/LMnaw2lESuKnd42hnk/giphy.gif" "app/src/main/assets/stickers/stickers_pro_pack_6" "sticker_5"
cp app/src/main/assets/stickers/stickers_pro_pack_6/sticker_0.webp app/src/main/assets/stickers/stickers_pro_pack_6/tray_icon.webp

echo "✅ Todos los packs poblados con 6 stickers animados cada uno."
