# Script de Análisis de Optimización de Imágenes - Habby App
Write-Host "🚀 Analizando imágenes para optimización..." -ForegroundColor Green

# Directorio de drawable
$DrawableDir = "habby_app\app\src\main\res\drawable"

if (!(Test-Path $DrawableDir)) {
    Write-Host "❌ Directorio no encontrado: $DrawableDir" -ForegroundColor Red
    Write-Host "📂 Contenido actual:"
    Get-ChildItem | Select-Object Name, Mode | Format-Table
    exit 1
}

Write-Host "📂 Analizando: $DrawableDir" -ForegroundColor Cyan

# Buscar archivos PNG grandes
$PngFiles = Get-ChildItem -Path $DrawableDir -Filter "*.png" | Sort-Object Length -Descending

$TotalSize = 0
$LargeFiles = @()

Write-Host "📊 ARCHIVOS PNG ENCONTRADOS:" -ForegroundColor Yellow

foreach ($File in $PngFiles) {
    $SizeMB = [math]::Round($File.Length / 1MB, 2)
    $TotalSize += $File.Length
    
    if ($File.Length -gt 500KB) {
        $LargeFiles += $File
        Write-Host "  🔴 $($File.Name) - $SizeMB MB (GRANDE)" -ForegroundColor Red
    } elseif ($File.Length -gt 100KB) {
        Write-Host "  🟡 $($File.Name) - $SizeMB MB (MEDIO)" -ForegroundColor Yellow
    } else {
        Write-Host "  🟢 $($File.Name) - $SizeMB MB (PEQUEÑO)" -ForegroundColor Green
    }
}

$TotalSizeMB = [math]::Round($TotalSize / 1MB, 2)
Write-Host ""
Write-Host "📈 RESUMEN:" -ForegroundColor Cyan
Write-Host "  📁 Total archivos PNG: $($PngFiles.Count)"
Write-Host "  📦 Tamaño total: $TotalSizeMB MB"
Write-Host "  🎯 Archivos grandes (>500KB): $($LargeFiles.Count)"

if ($LargeFiles.Count -gt 0) {
    $LargeTotalSize = ($LargeFiles | Measure-Object -Property Length -Sum).Sum
    $LargeSizeMB = [math]::Round($LargeTotalSize / 1MB, 2)
    $EstimatedSavings = [math]::Round($LargeSizeMB * 0.7, 2)
    
    Write-Host "  💰 Potencial ahorro: ~$EstimatedSavings MB (70% reducción con WebP)" -ForegroundColor Green
    
    Write-Host ""
    Write-Host "🎯 ARCHIVOS PRIORITARIOS PARA OPTIMIZAR:" -ForegroundColor Magenta
    $LargeFiles | Select-Object Name, @{Name="Size(MB)";Expression={[math]::Round($_.Length/1MB,2)}} | Format-Table
}

Write-Host ""
Write-Host "✅ Análisis completado. Revisar archivos marcados en ROJO para optimización." -ForegroundColor Green