# ========================================
# TEST FINAL ANTES DEL EXAMEN
# Ejecutar 5 minutos antes de presentar
# ========================================

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "🧪 TEST FINAL DEL SISTEMA" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

$allOk = $true

# 1. Orders Service en EC2
Write-Host "1️⃣  Orders Service (EC2)..." -NoNewline
try {
    $orders = Invoke-RestMethod -Uri "http://54.89.101.45:8081/actuator/health" -TimeoutSec 5
    Write-Host " ✅" -ForegroundColor Green
} catch {
    Write-Host " ❌" -ForegroundColor Red
    $allOk = $false
}

# 2. Report Service
Write-Host "2️⃣  Report Service..." -NoNewline
try {
    $report = Invoke-RestMethod -Uri "http://98.94.32.6:8087/api/reports/health" -TimeoutSec 5
    Write-Host " ✅ ($report)" -ForegroundColor Green
} catch {
    Write-Host " ❌" -ForegroundColor Red
    $allOk = $false
}

# 3. Kafka UI
Write-Host "3️⃣  Kafka UI..." -NoNewline
try {
    $kafka = Invoke-WebRequest -Uri "http://98.94.32.6:8090" -TimeoutSec 5 -UseBasicParsing
    Write-Host " ✅" -ForegroundColor Green
} catch {
    Write-Host " ❌" -ForegroundColor Red
    $allOk = $false
}

# 4. RabbitMQ UI
Write-Host "4️⃣  RabbitMQ UI..." -NoNewline
try {
    $rabbit = Invoke-WebRequest -Uri "http://54.172.53.180:15672" -TimeoutSec 5 -UseBasicParsing
    Write-Host " ✅" -ForegroundColor Green
} catch {
    Write-Host " ❌" -ForegroundColor Red
    $allOk = $false
}

# 5. Frontend
Write-Host "5️⃣  Frontend..." -NoNewline
try {
    $frontend = Invoke-WebRequest -Uri "http://localhost:5173" -TimeoutSec 5 -UseBasicParsing
    Write-Host " ✅" -ForegroundColor Green
} catch {
    Write-Host " ❌" -ForegroundColor Red
    $allOk = $false
}

Write-Host "`n----------------------------------------" -ForegroundColor Yellow
Write-Host "🧪 TEST FUNCIONAL: Crear pedido..." -ForegroundColor Yellow
Write-Host "----------------------------------------`n" -ForegroundColor Yellow

# 6. Test funcional - Crear pedido
$body = @{
    customerName = "TEST PRE-EXAMEN"
    productName = "Mouse Logitech MX"
    quantity = 1
    totalAmount = 85000
} | ConvertTo-Json

try {
    $result = Invoke-RestMethod -Uri "http://54.89.101.45:8081/api/orders/simulate" `
        -Method POST `
        -ContentType "application/json" `
        -Body $body `
        -TimeoutSec 10
    
    Write-Host "✅ PEDIDO CREADO:" -ForegroundColor Green
    Write-Host "   Order ID: $($result.orderId)"
    Write-Host "   Cliente: $($result.customerName)"
    Write-Host "   Producto: $($result.productName)"
    Write-Host "   Total: `$$($result.totalAmount)`n"
}
catch {
    Write-Host "❌ ERROR creando pedido: $($_.Exception.Message)`n" -ForegroundColor Red
    $allOk = $false
}

Write-Host "========================================" -ForegroundColor Cyan
if ($allOk) {
    Write-Host "🎉 SISTEMA 100% LISTO PARA EL EXAMEN" -ForegroundColor Green
    Write-Host "`n📝 PRÓXIMOS PASOS:" -ForegroundColor Yellow
    Write-Host "   1. Abre Kafka UI: http://98.94.32.6:8090"
    Write-Host "   2. Ve a Topics → orders.events → Messages"
    Write-Host "   3. Verás el pedido 'TEST PRE-EXAMEN'"
    Write-Host "`n🎬 DURANTE EL EXAMEN:" -ForegroundColor Yellow
    Write-Host "   - Usa: .\SIMULATE_ORDERS.ps1 -Count 5"
    Write-Host "   - Recarga Kafka UI (F5) para ver mensajes"
    Write-Host "   - Muestra RabbitMQ UI: http://54.172.53.180:15672`n"
} else {
    Write-Host "⚠️  HAY PROBLEMAS - REVISAR ARRIBA" -ForegroundColor Red
}
Write-Host "========================================`n" -ForegroundColor Cyan
