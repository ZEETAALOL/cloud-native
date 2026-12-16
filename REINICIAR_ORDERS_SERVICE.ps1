# Script para reiniciar Orders Service con IPs correctas
# Debe ejecutarse MANUALMENTE en PowerShell

Write-Host "=====================================" -ForegroundColor Cyan
Write-Host " REINICIAR ORDERS SERVICE - EXAM" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host ""

$sshKey = "C:\Users\mocov\Downloads\pedidos360-key2.pem"
$ec2Host = "ubuntu@54.89.101.45"

Write-Host "Paso 1: Deteniendo y eliminando contenedor viejo..." -ForegroundColor Yellow
ssh -i $sshKey $ec2Host "docker stop orders-service && docker rm orders-service"

Write-Host ""
Write-Host "Paso 2: Creando contenedor con IPs NUEVAS..." -ForegroundColor Yellow
Write-Host "  RabbitMQ: 54.172.53.180:5672" -ForegroundColor Cyan
Write-Host "  Kafka: 98.94.32.6:9092" -ForegroundColor Cyan
Write-Host ""

# Comando Docker Run con las IPs correctas
$dockerCmd = @"
docker run -d \
  --name orders-service \
  -p 8081:8081 \
  -e SPRING_RABBITMQ_HOST=54.172.53.180 \
  -e SPRING_RABBITMQ_PORT=5672 \
  -e SPRING_RABBITMQ_USERNAME=admin \
  -e SPRING_RABBITMQ_PASSWORD=admin123 \
  -e KAFKA_BOOTSTRAP_SERVERS=98.94.32.6:9092 \
  -e SPRING_PROFILES_ACTIVE=default \
  -e 'JAVA_OPTS=-Xmx256m -Xms128m' \
  orders-service:1.1.0-kafka
"@

ssh -i $sshKey $ec2Host $dockerCmd

Write-Host ""
Write-Host "Paso 3: Esperando 15 segundos para que inicie..." -ForegroundColor Yellow
Start-Sleep -Seconds 15

Write-Host ""
Write-Host "Paso 4: Verificando estado del contenedor..." -ForegroundColor Yellow
ssh -i $sshKey $ec2Host "docker ps --filter name=orders-service --format 'table {{.Names}}\t{{.Status}}\t{{.Ports}}'"

Write-Host ""
Write-Host "=====================================" -ForegroundColor Green
Write-Host " ORDERS SERVICE REINICIADO" -ForegroundColor Green
Write-Host "=====================================" -ForegroundColor Green
Write-Host ""
Write-Host "Ahora puedes ejecutar: .\CREAR_PEDIDO_PRUEBA.ps1" -ForegroundColor Cyan
