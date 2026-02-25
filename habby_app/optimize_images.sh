#!/bin/bash

# 🎨 Script de Optimización de Imágenes para Habby App
# Convierte PNGs grandes a WebP para reducir significativamente el tamaño

echo "🚀 Iniciando optimización de imágenes para Habby App..."

# Directorio de recursos drawable
DRAWABLE_DIR="app/src/main/res/drawable"
BACKUP_DIR="image_backup_$(date +%Y%m%d_%H%M%S)"

# Crear backup
echo "📦 Creando backup en $BACKUP_DIR..."
mkdir -p "$BACKUP_DIR"

# Lista de imágenes grandes identificadas
declare -a LARGE_IMAGES=(
    "roadmap.png"
    "roadmapfinal.png" 
    "roadmapfinal2.png"
    "roadmapfinal3.png"
    "tree1.png"
    "tree2.png"
    "tree3.png"
    "tree4.png"
    "tree5.png"
    "tree6.png"
    "tree7.png"
    "tree8.png"
    "tree9.png"
    "tree10.png"
    "tree11.png"
    "tree12.png"
    "tree13.png"
    "tree14.png"
    "tree15.png"
)

total_before=0
total_after=0

echo "🎯 Procesando ${#LARGE_IMAGES[@]} imágenes..."

for image in "${LARGE_IMAGES[@]}"; do
    source_path="$DRAWABLE_DIR/$image"
    backup_path="$BACKUP_DIR/$image"
    webp_path="$DRAWABLE_DIR/${image%.*}.webp"
    
    if [ -f "$source_path" ]; then
        # Crear backup
        cp "$source_path" "$backup_path"
        
        # Obtener tamaño original
        original_size=$(stat -c%s "$source_path" 2>/dev/null || stat -f%z "$source_path" 2>/dev/null || echo "0")
        total_before=$((total_before + original_size))
        
        echo "  🔄 Procesando $image ($(numfmt --to=iec $original_size))..."
        
        # Convertir a WebP con calidad 80 (buen balance calidad/tamaño)
        if command -v cwebp &> /dev/null; then
            cwebp -q 80 "$source_path" -o "$webp_path"
            
            if [ -f "$webp_path" ]; then
                # Obtener tamaño nuevo
                new_size=$(stat -c%s "$webp_path" 2>/dev/null || stat -f%z "$webp_path" 2>/dev/null || echo "0")
                total_after=$((total_after + new_size))
                
                # Calcular reducción
                reduction=$((100 - (new_size * 100 / original_size)))
                
                echo "    ✅ $image → ${image%.*}.webp"
                echo "    📉 $(numfmt --to=iec $original_size) → $(numfmt --to=iec $new_size) (-${reduction}%)"
                
                # Eliminar PNG original
                rm "$source_path"
            else
                echo "    ❌ Error convirtiendo $image"
            fi
        else
            echo "    ⚠️  cwebp no encontrado. Instalar con:"
            echo "       - Ubuntu/Debian: sudo apt-get install webp"
            echo "       - macOS: brew install webp"
            echo "       - Windows: Descargar desde https://developers.google.com/speed/webp/download"
        fi
    else
        echo "  ⚠️  $image no encontrado en $DRAWABLE_DIR"
    fi
done

# Mostrar estadísticas finales
echo ""
echo "📊 RESUMEN DE OPTIMIZACIÓN:"
echo "   📦 Tamaño original: $(numfmt --to=iec $total_before)"
echo "   🎯 Tamaño optimizado: $(numfmt --to=iec $total_after)"

if [ $total_before -gt 0 ]; then
    total_reduction=$((100 - (total_after * 100 / total_before)))
    saved_space=$((total_before - total_after))
    echo "   💰 Espacio ahorrado: $(numfmt --to=iec $saved_space) (-${total_reduction}%)"
else
    echo "   ⚠️  No se procesaron archivos"
fi

echo ""
echo "🔄 Siguiente paso: Actualizar referencias en el código Kotlin"
echo "   Buscar: @drawable/nombre_imagen"
echo "   Cambiar: .png → .webp en los nombres"
echo ""
echo "📂 Backup guardado en: $BACKUP_DIR"
echo "✨ ¡Optimización completada!"