#!/bin/bash

# Script para compilar la biblioteca Rust para Android
# Requiere: cargo, cargo-ndk, Android NDK

set -e

echo "🦀 Compilando biblioteca Rust para Android..."

# Directorio del proyecto Rust
RUST_DIR="$(pwd)/rust"
cd "$RUST_DIR"

# Verificar que cargo-ndk esté instalado
if ! command -v cargo-ndk &> /dev/null; then
    echo "❌ cargo-ndk no está instalado"
    echo "Instalando cargo-ndk..."
    cargo install cargo-ndk
fi

# Verificar que los targets de Android estén instalados
TARGETS=("aarch64-linux-android" "armv7-linux-androideabi" "i686-linux-android" "x86_64-linux-android")

for target in "${TARGETS[@]}"; do
    if ! rustup target list | grep -q "$target (installed)"; then
        echo "📦 Instalando target: $target"
        rustup target add "$target"
    fi
done

# Compilar para todas las arquitecturas
echo "🔨 Compilando para todas las arquitecturas..."

cargo ndk \
    --target aarch64-linux-android \
    --target armv7-linux-androideabi \
    --target i686-linux-android \
    --target x86_64-linux-android \
    --platform 21 \
    -- build --release

# Copiar las bibliotecas compiladas a jniLibs
echo "📋 Copiando bibliotecas a jniLibs..."

JNI_LIBS_DIR="../app/src/main/jniLibs"
mkdir -p "$JNI_LIBS_DIR"

# Mapeo manual para mayor compatibilidad
copy_lib() {
    local src_target=$1
    local android_arch=$2
    local src="target/$src_target/release/libwhatsapp_stickers_rust.so"
    local dest="$JNI_LIBS_DIR/$android_arch"
    
    if [ -f "$src" ]; then
        mkdir -p "$dest"
        cp "$src" "$dest/"
        echo "✅ Copiado: $android_arch"
    else
        echo "⚠️  No encontrado: $src"
    fi
}

copy_lib "aarch64-linux-android" "arm64-v8a"
copy_lib "armv7-linux-androideabi" "armeabi-v7a"
copy_lib "i686-linux-android" "x86"
copy_lib "x86_64-linux-android" "x86_64"

echo "✨ ¡Compilación completada!"
echo "Las bibliotecas están en: $JNI_LIBS_DIR"
