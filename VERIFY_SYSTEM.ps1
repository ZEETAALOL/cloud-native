# ========================================
# SCRIPT DE VERIFICACIÓN PRE-EXAMEN
# Ejecutar ANTES de la presentación
# ========================================

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "🔍 VERIFICACIÓN DEL SISTEMA PEDIDOS360" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

# IPs de EC2 (ACTUALIZAR SI CAMBIAN)
$EC2_APPS = "54.89.101.45"
$EC2_MQ = "54.172.53.180"
$EC2_KAFKA = "98.94.32.6"

$allOk = $true

# 1. BFF Local
Write-Host "1️⃣  Verificando BFF (localhost:8081)..." -NoNewline
try {
    $bff = Invoke-RestMethod -Uri "http://localhost:8081/actuator/health" -TimeoutSec 5 -ErrorAction Stop
    Write-Host " ✅ OK" -ForegroundColor Green
} catch {
    Write-Host " ❌ FAIL - Iniciar BFF" -ForegroundColor Red
    Write-Host "   cd backend\bff; java -jar target\ms-pedidos360-bff-0.0.1-SNAPSHOT.jar --server.port=8081" -ForegroundColor Yellow
    $allOk = $false
}

# 2. Orders Service
Write-Host "2️⃣  Verificando Orders Service (EC2-1:8081)..." -NoNewline
try {
    $orders = Invoke-RestMethod -Uri "http://${EC2_APPS}:8081/actuator/health" -TimeoutSec 5 -ErrorAction Stop
    Write-Host " ✅ OK" -ForegroundColor Green
} catch {
    Write-Host " ❌ FAIL - Verificar EC2-1" -ForegroundColor Red
    $allOk = $false
}

# 3. Report Service
Write-Host "3️⃣  Verificando Report Service (EC2-3:8087)..." -NoNewline
try {
    $report = Invoke-RestMethod -Uri "http://${EC2_KAFKA}:8087/api/reports/health" -TimeoutSec 5 -ErrorAction Stop
    Write-Host " ✅ OK - $report" -ForegroundColor Green
} catch {
    Write-Host " ❌ FAIL - Verificar EC2-3" -ForegroundColor Red
    $allOk = $false
}

# 4. RabbitMQ UI
Write-Host "4️⃣  Verificando RabbitMQ UI (EC2-2:15672)..." -NoNewline
try {
    $rabbitmq = Invoke-WebRequest -Uri "http://${EC2_MQ}:15672" -TimeoutSec 5 -UseBasicParsing -ErrorAction Stop
    Write-Host " ✅ OK" -ForegroundColor Green
} catch {
    Write-Host " ❌ FAIL - Verificar EC2-2" -ForegroundColor Red
    $allOk = $false
}

# 5. Kafka UI
Write-Host "5️⃣  Verificando Kafka UI (EC2-3:8090)..." -NoNewline
try {
    $kafkaui = Invoke-WebRequest -Uri "http://${EC2_KAFKA}:8090" -TimeoutSec 5 -UseBasicParsing -ErrorAction Stop
    Write-Host " ✅ OK" -ForegroundColor Green
} catch {
    Write-Host " ❌ FAIL - Verificar EC2-3" -ForegroundColor Red
    $allOk = $false
}

# 6. Frontend
Write-Host "6️⃣  Verificando Frontend (localhost:5173)..." -NoNewline
try {
    $frontend = Invoke-WebRequest -Uri "http://localhost:5173" -TimeoutSec 5 -UseBasicParsing -ErrorAction Stop
    Write-Host " ✅ OK" -ForegroundColor Green
} catch {
    Write-Host " ❌ FAIL - Iniciar Frontend" -ForegroundColor Red
    Write-Host "   cd frontend; npm run dev" -ForegroundColor Yellow
    $allOk = $false
}

Write-Host "`n========================================" -ForegroundColor Cyan
if ($allOk) {
    Write-Host "✅ SISTEMA LISTO PARA PRESENTAR" -ForegroundColor Green
    Write-Host "`n📝 URLs de Demostración:" -ForegroundColor Yellow
    Write-Host "   Frontend:    http://localhost:5173/reports"
    Write-Host "   Kafka UI:    http://${EC2_KAFKA}:8090"
    Write-Host "   RabbitMQ UI: http://${EC2_MQ}:15672 (admin/admin123)"
} else {
    Write-Host "⚠️  HAY SERVICIOS CAÍDOS - REVISAR ARRIBA" -ForegroundColor Red
}
Write-Host "========================================`n" -ForegroundColor Cyan
