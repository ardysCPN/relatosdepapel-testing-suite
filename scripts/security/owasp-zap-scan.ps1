# Invoke desde la raiz del repositorio de pruebas:
#   .\scripts\security\owasp-zap-scan.ps1
#   .\scripts\security\owasp-zap-scan.ps1 -TargetUrl "http://localhost:8762" -ReportDir "reports/security"
[CmdletBinding()]
param(
    [string]$TargetUrl    = "http://localhost:8762",
    [string]$ReportDir    = "reports/security",
    [string]$ZapImage     = "owasp/zap2docker-stable",
    [string]$ZapApiKey    = "relatosdepapel-zap-key-2026",
    [int]   $ScanMinutes  = 5
)

Write-Host "======================================================" -ForegroundColor Cyan
Write-Host "  OWASP ZAP - Escaneo DAST de Seguridad" -ForegroundColor Cyan
Write-Host "  Target: $TargetUrl" -ForegroundColor Cyan
Write-Host "======================================================`n" -ForegroundColor Cyan

# -------------------------------------------------------
# 1. Crear directorio de reportes si no existe
# -------------------------------------------------------
if (-not (Test-Path $ReportDir)) {
    New-Item -ItemType Directory -Path $ReportDir -Force | Out-Null
    Write-Host "[INFO] Directorio de reportes creado: $ReportDir" -ForegroundColor Green
}

# -------------------------------------------------------
# 2. Verificar que Docker está disponible
# -------------------------------------------------------
try {
    docker info | Out-Null
    Write-Host "[OK] Docker está disponible" -ForegroundColor Green
} catch {
    Write-Error "[ERROR] Docker no está disponible o no está en ejecución. Instale Docker Desktop."
    exit 1
}

# -------------------------------------------------------
# 3. Descargar imagen OWASP ZAP si no existe localmente
# -------------------------------------------------------
Write-Host "[INFO] Verificando imagen Docker de ZAP: $ZapImage ..." -ForegroundColor Yellow
docker pull $ZapImage
if ($LASTEXITCODE -ne 0) {
    Write-Error "[ERROR] No se pudo descargar la imagen $ZapImage"
    exit 1
}
Write-Host "[OK] Imagen ZAP disponible`n" -ForegroundColor Green

# -------------------------------------------------------
# 4. Obtener ruta absoluta del directorio de reporte
#    para montarla como volumen en Docker
# -------------------------------------------------------
$AbsReportDir = (Resolve-Path -Path $ReportDir -ErrorAction SilentlyContinue)?.Path
if (-not $AbsReportDir) {
    $AbsReportDir = Join-Path (Get-Location) $ReportDir
}

# -------------------------------------------------------
# 5. Ejecutar escaneo ZAP Baseline (modo pasivo)
#    - Identifica vulnerabilidades sin explotar activamente
#    - Ideal para APIs que no tienen autenticación
# -------------------------------------------------------
Write-Host "[INFO] Iniciando escaneo ZAP Baseline (pasivo) sobre: $TargetUrl ..." -ForegroundColor Yellow
Write-Host "[INFO] Duración estimada: ~2-5 minutos`n" -ForegroundColor Yellow

docker run --rm `
    -v "${AbsReportDir}:/zap/wrk" `
    --network="host" `
    $ZapImage `
    zap-baseline.py `
    -t $TargetUrl `
    -r /zap/wrk/zap-baseline-report.html `
    -J /zap/wrk/zap-baseline-report.json `
    -x /zap/wrk/zap-baseline-report.xml `
    -I `
    --hook=/zap/auth_hook.py 2>&1

Write-Host "`n[OK] Escaneo Baseline completado" -ForegroundColor Green

# -------------------------------------------------------
# 6. Ejecutar escaneo ZAP API (modo activo sobre la API)
#    - Usa zap-api-scan.py para APIs REST
#    - Target: OpenAPI endpoint del Gateway
# -------------------------------------------------------
Write-Host "[INFO] Iniciando escaneo ZAP de API REST activo ..." -ForegroundColor Yellow
Write-Host "[INFO] Esto puede tardar $ScanMinutes minutos`n" -ForegroundColor Yellow

docker run --rm `
    -v "${AbsReportDir}:/zap/wrk" `
    --network="host" `
    $ZapImage `
    zap-api-scan.py `
    -t "${TargetUrl}/catalogue/api/v1/books" `
    -f openapi `
    -r /zap/wrk/zap-api-report.html `
    -J /zap/wrk/zap-api-report.json `
    -I `
    -m $ScanMinutes 2>&1

Write-Host "`n[OK] Escaneo de API completado" -ForegroundColor Green

# -------------------------------------------------------
# 7. Mostrar resumen de reportes generados
# -------------------------------------------------------
Write-Host "`n======================================================" -ForegroundColor Cyan
Write-Host "  REPORTES GENERADOS:" -ForegroundColor Cyan
Write-Host "======================================================" -ForegroundColor Cyan
Get-ChildItem -Path $ReportDir | ForEach-Object {
    Write-Host "  ► $($_.Name)  ($([math]::Round($_.Length / 1KB, 1)) KB)" -ForegroundColor White
}

Write-Host "`n[COMPLETADO] Abra '$ReportDir/zap-baseline-report.html' en su navegador para ver el informe." -ForegroundColor Green
