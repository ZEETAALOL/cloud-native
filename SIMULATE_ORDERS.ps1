# ========================================
# SCRIPT DE SIMULACIÓN DE PEDIDOS
# Para demostrar en la presentación
# ========================================

param(
    [int]$Count = 5
)

Write-Host "`n🛒 SIMULANDO $Count PEDIDOS...`n" -ForegroundColor Cyan

$productos = @(
    "Laptop Dell XPS 13",
    "Mouse Logitech MX Master",
    "Teclado Mecánico Corsair",
    "Monitor Samsung 27'",
    "Webcam Logitech C920",
    "Auriculares Sony WH-1000XM4",
    "SSD Samsung 1TB",
    "Memoria RAM 16GB DDR4"
)

for ($i = 1; $i -le $Count; $i++) {
    $producto = $productos | Get-Random
    $cantidad = Get-Random -Minimum 1 -Maximum 5
    $monto = Get-Random -Minimum 50000 -Maximum 500000
    
    $body = @{
        customerName = "Cliente Demo $i"
        productName = $producto
        quantity = $cantidad
        totalAmount = $monto
    } | ConvertTo-Json

    try {
        $response = Invoke-RestMethod -Uri "http://localhost:8081/api/orders/simulate" `
            -Method POST `
            -ContentType "application/json" `
            -Body $body `
            -TimeoutSec 10

        Write-Host "✅ Pedido $i creado - $producto x$cantidad - `$$monto" -ForegroundColor Green
        Start-Sleep -Milliseconds 800
    }
    catch {
        Write-Host "❌ Error en pedido $i : $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host "`n✨ Simulación completada!`n" -ForegroundColor Cyan
Write-Host "📊 Ahora recarga:" -ForegroundColor Yellow
Write-Host "   1. Kafka UI → Topics → orders.events → Messages (F5)" -ForegroundColor White
Write-Host "   2. Frontend → http://localhost:5173/reports (F5)" -ForegroundColor White
Write-Host ""
