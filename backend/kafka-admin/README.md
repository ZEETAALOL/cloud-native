# Kafka Admin - Microservicio de Administración Kafka

Microservicio para administración y manejo de Apache Kafka en Pedidos360.

## Características

- ✅ Productor de mensajes Kafka con manejo de errores
- ✅ Consumidor con @KafkaListener y acknowledge manual
- ✅ 2 Topics: `pedidos.eventos` (3 particiones) y `pedidos.analytics` (2 particiones)
- ✅ Dead Letter Queue (DLQ) para mensajes fallidos
- ✅ Consumer Groups configurados
- ✅ Políticas de retención (24h y 7 días)
- ✅ API REST para enviar y administrar mensajes
- ✅ Idempotencia y reintentos configurados

## Tecnologías

- Spring Boot 3.2.0
- Spring Kafka
- Apache Kafka
- Lombok
- Maven

## Configuración

### Kafka Broker
```yaml
spring.kafka.bootstrap-servers: 34.203.198.195:9092
```

### Topics

| Topic | Particiones | Retención | Uso |
|-------|-------------|-----------|-----|
| pedidos.eventos | 3 | 24 horas | Eventos en tiempo real de pedidos |
| pedidos.analytics | 2 | 7 días | Datos de análisis y reportes |
| pedidos.dlq | 1 | 30 días | Mensajes fallidos |

## Endpoints

### Producer
- `POST /api/kafka/producer/send` - Enviar mensaje genérico
- `POST /api/kafka/producer/pedido-evento` - Enviar evento de pedido
- `POST /api/kafka/producer/analytics` - Enviar datos de analytics

### Admin
- `GET /api/kafka/admin/topics` - Listar todos los topics
- `GET /api/kafka/admin/topics/{name}` - Información de un topic
- `POST /api/kafka/admin/topics/describe` - Describir múltiples topics

## Ejemplo de Uso

### Enviar evento de pedido:
```bash
curl -X POST http://localhost:8085/api/kafka/producer/pedido-evento \
  -H "Content-Type: application/json" \
  -d '{
    "pedidoId": "PED-001",
    "tipoEvento": "CREADO",
    "monto": 15000.0,
    "clienteId": "CLI-123",
    "estado": "PENDIENTE",
    "detalles": "Pedido de prueba"
  }'
```

### Listar topics:
```bash
curl http://localhost:8085/api/kafka/admin/topics
```

## Consumer Groups

- `kafka-admin-eventos-group` - Consume eventos de pedidos
- `kafka-admin-analytics-group` - Consume datos de analytics
- `kafka-admin-dlq-group` - Procesa mensajes fallidos

## Ejecución

### Local
```bash
mvn spring-boot:run
```

### Docker
```bash
docker build -t kafka-admin:1.0.0 .
docker run -p 8085:8085 kafka-admin:1.0.0
```

## Puerto

- **8085** - API REST

## Logs

Los logs incluyen información detallada de:
- Mensajes enviados (topic, partition, offset)
- Mensajes consumidos
- Errores y reintentos
- Operaciones administrativas

## Manejo de Errores

- **Idempotencia habilitada** para evitar duplicados
- **Reintentos automáticos** (3 intentos)
- **Dead Letter Queue** para mensajes que fallan permanentemente
- **Acknowledge manual** para control fino de procesamiento
