#!/bin/bash
# Script para desplegar orders microservice con Kafka en EC2-1

# Variables
EC2_HOST="ubuntu@32.200.170.167"
SERVICE_NAME="orders-service"
SERVICE_PORT="8081"
KAFKA_HOST="54.227.95.175:9092"
RABBITMQ_HOST="34.239.187.70"

echo "🚀 Desplegando Orders Service con Kafka en EC2-1..."

# 1. Crear directorio temporal
echo "📁 Creando directorio temporal..."
ssh $EC2_HOST "mkdir -p ~/orders-build"

# 2. Transferir archivos del microservicio
echo "📤 Transfiriendo archivos..."
scp -r backend/orders/* $EC2_HOST:~/orders-build/

# 3. Construir imagen Docker en EC2
echo "🔨 Construyendo imagen Docker en EC2..."
ssh $EC2_HOST << 'EOF'
cd ~/orders-build
docker build -t orders-service:1.1.0-kafka .
EOF

# 4. Detener y eliminar contenedor anterior si existe
echo "🛑 Deteniendo contenedor anterior..."
ssh $EC2_HOST << 'EOF'
docker stop orders-service 2>/dev/null || true
docker rm orders-service 2>/dev/null || true
EOF

# 5. Ejecutar nuevo contenedor
echo "▶️ Ejecutando nuevo contenedor..."
ssh $EC2_HOST << EOF
docker run -d \
  --name orders-service \
  --network ubuntu_pedidos360-network \
  -p 8081:8081 \
  -e KAFKA_BOOTSTRAP_SERVERS=$KAFKA_HOST \
  -e SPRING_RABBITMQ_HOST=$RABBITMQ_HOST \
  -e SPRING_RABBITMQ_PORT=5672 \
  -e SPRING_RABBITMQ_USERNAME=admin \
  -e SPRING_RABBITMQ_PASSWORD=admin123 \
  orders-service:1.1.0-kafka
EOF

# 6. Verificar logs
echo "📋 Verificando logs..."
sleep 5
ssh $EC2_HOST "docker logs --tail 50 orders-service"

echo "✅ Despliegue completado!"
echo "🔍 Verifica que el servicio esté publicando eventos a Kafka"
echo "📊 URL: http://32.200.170.167:8081/api/orders"
