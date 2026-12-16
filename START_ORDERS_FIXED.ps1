# Crear Orders Service con IP PRIVADA de Kafka (172.31.26.237)
# Desde EC2 a EC2 se usa IP privada, no pública

$sshKey = "C:\Users\mocov\Downloads\pedidos360-key2.pem"
$ec2Host = "ubuntu@54.89.101.45"

Write-Host "Creando Orders Service con IP PRIVADA de Kafka..." -ForegroundColor Yellow
Write-Host "  RabbitMQ: 172.31.45.236:5672 (privada)" -ForegroundColor Cyan
Write-Host "  Kafka: 172.31.26.237:9092 (privada)" -ForegroundColor Cyan

ssh -i $sshKey $ec2Host "docker run -d --name orders-service -p 8081:8081 -e SPRING_RABBITMQ_HOST=172.31.45.236 -e SPRING_RABBITMQ_PORT=5672 -e SPRING_RABBITMQ_USERNAME=admin -e SPRING_RABBITMQ_PASSWORD=admin123 -e KAFKA_BOOTSTRAP_SERVERS=172.31.26.237:9092 -e SPRING_PROFILES_ACTIVE=default -e JAVA_OPTS=-Xmx256m\ -Xms128m orders-service:1.1.0-kafka"

Write-Host ""
Write-Host "Esperando 15 segundos..." -ForegroundColor Yellow
Start-Sleep -Seconds 15

Write-Host ""
Write-Host "Verificando estado..." -ForegroundColor Yellow
ssh -i $sshKey $ec2Host "docker ps --filter name=orders-service"

Write-Host ""
Write-Host "LISTO - Orders Service con IPs privadas" -ForegroundColor Green
