#!/bin/bash

# 🧹 Script de Limpieza - Stickers PRO
# Elimina archivos temporales y directorios de build

echo "🧹 Iniciando limpieza de Stickers PRO..."
echo ""

# Función para mostrar tamaño antes de eliminar
show_size() {
    if [ -e "$1" ]; then
        SIZE=$(du -sh "$1" 2>/dev/null | cut -f1)
        echo "  📦 $1: $SIZE"
    fi
}

# Mostrar espacio actual
echo "📊 Espacio actual del proyecto:"
du -sh . 2>/dev/null | tail -1
echo ""

echo "🗑️  Eliminando archivos temporales..."
# Archivos temporales en raíz
find . -maxdepth 1 -name "temp*.gif" -type f -delete 2>/dev/null
find . -maxdepth 1 -name "temp*.webp" -type f -delete 2>/dev/null
find . -maxdepth 1 -name "*.tmp" -type f -delete 2>/dev/null
find . -maxdepth 1 -name "resized.gif" -type f -delete 2>/dev/null

# Archivos temporales en assets
find app/src/main/assets -name "temp*.gif" -type f -delete 2>/dev/null
find app/src/main/assets -name "temp*.webp" -type f -delete 2>/dev/null

echo "✅ Archivos temporales eliminados"
echo ""

echo "🗑️  Eliminando directorios de build..."

# Mostrar tamaños antes de eliminar
if [ -d "app/build" ]; then
    show_size "app/build"
    rm -rf app/build
fi

if [ -d "build" ]; then
    show_size "build"
    rm -rf build
fi

if [ -d ".gradle" ]; then
    show_size ".gradle"
    rm -rf .gradle
fi

if [ -d "rust/target" ]; then
    show_size "rust/target"
    rm -rf rust/target
fi

echo "✅ Directorios de build eliminados"
echo ""

# Limpiar cache de Gradle global (opcional)
read -p "¿Limpiar cache global de Gradle? (s/N): " -n 1 -r
echo
if [[ $REPLY =~ ^[Ss]$ ]]; then
    echo "🗑️  Limpiando cache global de Gradle..."
    rm -rf ~/.gradle/caches/
    echo "✅ Cache global limpiado"
fi

echo ""
echo "📊 Espacio final del proyecto:"
du -sh . 2>/dev/null | tail -1
echo ""
echo "✨ ¡Limpieza completada!"
echo ""
echo "💡 Tip: Ejecuta './gradlew clean' para limpiar solo el build de Android"
echo "💡 Tip: Ejecuta 'cargo clean' en rust/ para limpiar solo el build de Rust"
