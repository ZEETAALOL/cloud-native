# Script para crear pedidos de prueba directamente en Orders Service
# Para el examen final - crear pedidos que fluyen a Kafka y Report Service

Write-Host "=====================================" -ForegroundColor Cyan
Write-Host " CREAR PEDIDO DE PRUEBA - EXAMEN" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host ""

$ordersServiceUrl = "http://54.89.101.45:8081"

# Crear pedido de prueba
$orderPayload = @{
    customerId = "CUST-EXAM-001"
    customerName = "Cliente Examen Final"
    customerEmail = "examen@duoc.cl"
    deliveryAddress = "Duoc UC, Sede Plaza Vespucio, La Florida, Santiago"
    items = @(
        @{
            productId = 101
            productName = "Pizza Napolitana"
            quantity = 2
            price = 12990.0
            notes = "Sin aceitunas"
        },
        @{
            productId = 102
            productName = "Coca Cola 1.5L"
            quantity = 1
            price = 1990.0
            notes = ""
        }
    )
    notes = "Pedido de demostración para examen final EFT"
}

$jsonPayload = $orderPayload | ConvertTo-Json -Depth 10

Write-Host "Creando pedido en: $ordersServiceUrl/api/orders" -ForegroundColor Yellow
Write-Host ""
Write-Host "Payload:" -ForegroundColor Gray
Write-Host $jsonPayload -ForegroundColor Gray
Write-Host ""

try {
    $response = Invoke-RestMethod -Uri "$ordersServiceUrl/api/orders" `
        -Method POST `
        -ContentType "application/json" `
        -Body $jsonPayload `
        -TimeoutSec 10
    
    Write-Host "✓ PEDIDO CREADO EXITOSAMENTE" -ForegroundColor Green
    Write-Host ""
    Write-Host "ID del pedido: $($response.id)" -ForegroundColor Cyan
    Write-Host "Estado: $($response.status)" -ForegroundColor Cyan
    Write-Host "Cliente: $($response.customerName)" -ForegroundColor Cyan
    Write-Host "Total: `$$($response.total)" -ForegroundColor Cyan
    Write-Host "Fecha: $($response.createdAt)" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "✓ Este pedido debería aparecer en:" -ForegroundColor Yellow
    Write-Host "  1. Kafka UI: http://98.94.32.6:8090" -ForegroundColor White
    Write-Host "     Topic: pedidos360-topic" -ForegroundColor White
    Write-Host "  2. Report Service: http://98.94.32.6:8087/api/reports/orders" -ForegroundColor White
    Write-Host ""
    
} catch {
    Write-Host "✗ ERROR creando pedido" -ForegroundColor Red
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
    
    if ($_.Exception.Response) {
        $statusCode = $_.Exception.Response.StatusCode.value__
        Write-Host "Código HTTP: $statusCode" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host " FIN DEL SCRIPT" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan
