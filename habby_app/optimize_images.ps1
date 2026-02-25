# 🎨 Script de Optimización de Imágenes para Habby App (Windows PowerShell)
# Analiza y prepara la conversión de PNGs grandes a WebP

Write-Host "🚀 Iniciando análisis de optimización para Habby App..." -ForegroundColor Green

# Directorio de recursos drawable
$DrawableDir = "habby_app\app\src\main\res\drawable"
$BackupDir = "image_backup_$(Get-Date -Format 'yyyyMMdd_HHmmss')"

# Verificar si el directorio existe
if (!(Test-Path $DrawableDir)) {
    Write-Host "❌ Directorio no encontrado: $DrawableDir" -ForegroundColor Red
    Write-Host "📂 Directorio actual: $(Get-Location)"
    Write-Host "📁 Contenido actual:"
    Get-ChildItem | Select-Object Name, Mode | Format-Table
    exit 1
}

Write-Host "📂 Analizando directorio: $DrawableDir" -ForegroundColor Cyan

# Lista de imágenes grandes identificadas
$LargeImages = @(
    "roadmap.png",
    "roadmapfinal.png", 
    "roadmapfinal2.png",
    "roadmapfinal3.png",
    "tree1.png",
    "tree2.png",
    "tree3.png",
    "tree4.png",
    "tree5.png",
    "tree6.png",
    "tree7.png",
    "tree8.png",
    "tree9.png",
    "tree10.png",
    "tree11.png",
    "tree12.png",
    "tree13.png",
    "tree14.png",
    "tree15.png"
)

$TotalBefore = 0
$FilesFound = 0
$OptimizationPlan = @()

Write-Host "🎯 Analizando $($LargeImages.Count) imágenes objetivo..." -ForegroundColor Yellow

foreach ($Image in $LargeImages) {
    $SourcePath = Join-Path $DrawableDir $Image
    
    if (Test-Path $SourcePath) {
        $FileInfo = Get-Item $SourcePath
        $SizeBytes = $FileInfo.Length
        $SizeMB = [math]::Round($SizeBytes / 1MB, 2)
        $TotalBefore += $SizeBytes
        $FilesFound++
        
        # Estimar reducción con WebP (típicamente 25-35% del tamaño original)
        $EstimatedWebPSize = [math]::Round($SizeBytes * 0.3)
        $EstimatedSavings = $SizeBytes - $EstimatedWebPSize
        $EstimatedReduction = [math]::Round((1 - ($EstimatedWebPSize / $SizeBytes)) * 100, 1)
        
        $OptimizationPlan += [PSCustomObject]@{
            File = $Image
            CurrentSize = $SizeMB
            EstimatedNewSize = [math]::Round($EstimatedWebPSize / 1MB, 2)
            EstimatedSavings = [math]::Round($EstimatedSavings / 1MB, 2)
            EstimatedReduction = "$EstimatedReduction%"
        }
        
        Write-Host "  ✅ $Image - $SizeMB MB" -ForegroundColor Green
    } else {
        Write-Host "  ⚠️  $Image - No encontrado" -ForegroundColor Yellow
    }
}

Write-Host ""
Write-Host "📊 ANÁLISIS COMPLETO:" -ForegroundColor Cyan
Write-Host "   📁 Archivos encontrados: $FilesFound de $($LargeImages.Count)"
Write-Host "   📦 Tamaño total actual: $([math]::Round($TotalBefore / 1MB, 2)) MB"

if ($FilesFound -gt 0) {
    $EstimatedTotalAfter = $TotalBefore * 0.3
    $EstimatedTotalSavings = $TotalBefore - $EstimatedTotalAfter
    $EstimatedOverallReduction = [math]::Round((1 - ($EstimatedTotalAfter / $TotalBefore)) * 100, 1)
    
    Write-Host "   🎯 Tamaño estimado después: $([math]::Round($EstimatedTotalAfter / 1MB, 2)) MB"
    Write-Host "   💰 Ahorro estimado: $([math]::Round($EstimatedTotalSavings / 1MB, 2)) MB (-$EstimatedOverallReduction%)" -ForegroundColor Green
    
    Write-Host ""
    Write-Host "📋 PLAN DE OPTIMIZACIÓN DETALLADO:" -ForegroundColor Cyan
    $OptimizationPlan | Format-Table -AutoSize
    
    Write-Host ""
    Write-Host "🛠️  PASOS PARA IMPLEMENTAR:" -ForegroundColor Yellow
    Write-Host "   1. 📦 Crear backup: New-Item -ItemType Directory -Name '$BackupDir'"
    Write-Host "   2. 🔄 Instalar herramientas WebP:"
    Write-Host "      - Descargar libwebp desde: https://developers.google.com/speed/webp/download"
    Write-Host "      - O usar: winget install Google.WebP"
    Write-Host "   3. 🎨 Convertir imágenes con: cwebp -q 80 input.png -o output.webp"
    Write-Host "   4. 🔍 Actualizar referencias en código Kotlin (.png → .webp)"
    Write-Host "   5. 🧪 Probar en dispositivos para verificar compatibilidad"
    
    Write-Host ""
    Write-Host "⚡ COMANDO RÁPIDO PARA CONVERSIÓN:" -ForegroundColor Magenta
    Write-Host "foreach(`$img in @('roadmap','roadmapfinal','roadmapfinal2','roadmapfinal3')) {"
    Write-Host "  cwebp -q 80 '$DrawableDir\`$img.png' -o '$DrawableDir\`$img.webp'"
    Write-Host "  Remove-Item '$DrawableDir\`$img.png'"
    Write-Host "}"
    
} else {
    Write-Host "   ⚠️  No se encontraron archivos para optimizar"
}

Write-Host ""
Write-Host "🔍 OTRAS OPTIMIZACIONES DISPONIBLES:" -ForegroundColor Cyan
Write-Host "   • Vector Drawables para íconos simples"
Write-Host "   • Compresión PNG sin pérdida para imágenes complejas"
Write-Host "   • Múltiples densidades optimizadas (mdpi, hdpi, xhdpi, etc.)"

Write-Host ""
Write-Host "✨ Análisis completado! Revisa el plan de optimización arriba." -ForegroundColor Green