# ========================================
# SCRIPT PARA ACTUALIZAR IPS DE EC2
# Ejecutar MAÑANA si las IPs cambiaron
# ========================================

param(
    [Parameter(Mandatory=$true)]
    [string]$EC2_APPS,
    
    [Parameter(Mandatory=$true)]
    [string]$EC2_MQ,
    
    [Parameter(Mandatory=$true)]
    [string]$EC2_KAFKA
)

Write-Host "`n🔄 ACTUALIZANDO IPS EN EL PROYECTO...`n" -ForegroundColor Cyan

# 1. Actualizar VERIFY_SYSTEM.ps1
Write-Host "1️⃣  Actualizando VERIFY_SYSTEM.ps1..." -NoNewline
$verifyContent = Get-Content ".\VERIFY_SYSTEM.ps1" -Raw
$verifyContent = $verifyContent -replace '\$EC2_APPS = ".*?"', "`$EC2_APPS = `"$EC2_APPS`""
$verifyContent = $verifyContent -replace '\$EC2_MQ = ".*?"', "`$EC2_MQ = `"$EC2_MQ`""
$verifyContent = $verifyContent -replace '\$EC2_KAFKA = ".*?"', "`$EC2_KAFKA = `"$EC2_KAFKA`""
$verifyContent | Set-Content ".\VERIFY_SYSTEM.ps1" -NoNewline
Write-Host " ✅" -ForegroundColor Green

# 2. Actualizar DEMO_EXAMEN.md
Write-Host "2️⃣  Actualizando DEMO_EXAMEN.md..." -NoNewline
$demoContent = Get-Content ".\DEMO_EXAMEN.md" -Raw
$demoContent = $demoContent -replace 'http://\d+\.\d+\.\d+\.\d+:8090', "http://${EC2_KAFKA}:8090"
$demoContent = $demoContent -replace 'http://\d+\.\d+\.\d+\.\d+:15672', "http://${EC2_MQ}:15672"
$demoContent = $demoContent -replace 'http://\d+\.\d+\.\d+\.\d+:8087', "http://${EC2_KAFKA}:8087"
$demoContent | Set-Content ".\DEMO_EXAMEN.md" -NoNewline
Write-Host " ✅" -ForegroundColor Green

# 3. Actualizar frontend/src/services/report.service.js
Write-Host "3️⃣  Actualizando report.service.js..." -NoNewline
$reportServicePath = ".\frontend\src\services\report.service.js"
if (Test-Path $reportServicePath) {
    $reportContent = Get-Content $reportServicePath -Raw
    $reportContent = $reportContent -replace "REPORT_API_BASE_URL = 'http://\d+\.\d+\.\d+\.\d+:8087", "REPORT_API_BASE_URL = 'http://${EC2_KAFKA}:8087"
    $reportContent | Set-Content $reportServicePath -NoNewline
    Write-Host " ✅" -ForegroundColor Green
} else {
    Write-Host " ⚠️  No encontrado" -ForegroundColor Yellow
}

# 4. Actualizar backend/bff/src/main/resources/application.yml
Write-Host "4️⃣  Actualizando BFF application.yml..." -NoNewline
$bffYmlPath = ".\backend\bff\src\main\resources\application.yml"
if (Test-Path $bffYmlPath) {
    $ymlContent = Get-Content $bffYmlPath -Raw
    $ymlContent = $ymlContent -replace 'bootstrap-servers: \$\{SPRING_KAFKA_BOOTSTRAP_SERVERS:\d+\.\d+\.\d+\.\d+:9092\}', "bootstrap-servers: `${SPRING_KAFKA_BOOTSTRAP_SERVERS:${EC2_KAFKA}:9092}"
    $ymlContent = $ymlContent -replace 'url: \$\{ORDERS_SERVICE_URL:http://\d+\.\d+\.\d+\.\d+:8081\}', "url: `${ORDERS_SERVICE_URL:http://${EC2_APPS}:8081}"
    $ymlContent | Set-Content $bffYmlPath -NoNewline
    Write-Host " ✅" -ForegroundColor Green
} else {
    Write-Host " ⚠️  No encontrado" -ForegroundColor Yellow
}

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "✅ IPS ACTUALIZADAS" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "`n📝 Nuevas IPs configuradas:" -ForegroundColor Yellow
Write-Host "   EC2-1 (APPS):  $EC2_APPS" -ForegroundColor White
Write-Host "   EC2-2 (MQ):    $EC2_MQ" -ForegroundColor White
Write-Host "   EC2-3 (KAFKA): $EC2_KAFKA" -ForegroundColor White

Write-Host "`n⚠️  IMPORTANTE: Recompilar BFF:" -ForegroundColor Yellow
Write-Host "   cd backend\bff" -ForegroundColor White
Write-Host "   mvn clean package -DskipTests" -ForegroundColor White

Write-Host "`n✅ Ahora ejecuta:" -ForegroundColor Green
Write-Host "   .\VERIFY_SYSTEM.ps1`n" -ForegroundColor White
