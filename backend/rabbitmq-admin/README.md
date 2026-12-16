# 🐰 RabbitMQ Admin Service

Microservicio administrador de RabbitMQ para gestión dinámica de infraestructura de mensajería.

## 📋 Descripción

Este microservicio proporciona una API REST para administrar dinámicamente:
- ✅ Colas (crear, eliminar, purgar, consultar)
- ✅ Exchanges (crear, eliminar)
- ✅ Bindings (crear, eliminar)

## 🚀 Características

- **API REST completa** con endpoints bien definidos
- **Validación de parámetros** con Jakarta Validation
- **Servicio encapsulado** (RabbitAdminService)
- **Documentación OpenAPI/Swagger** automática
- **Manejo robusto de errores** con respuestas estandarizadas
- **Logging detallado** para auditoría
- **Soporte para DLQs** (Dead Letter Queues)

## 🛠️ Stack Tecnológico

- **Java:** 17
- **Spring Boot:** 3.2.0
- **Spring AMQP:** Para administración de RabbitMQ
- **Swagger/OpenAPI:** Documentación de API
- **Maven:** Gestión de dependencias

## 📡 Endpoints Disponibles

### Colas
```bash
# Crear cola
POST /api/admin/rabbitmq/queues
{
  "name": "mi.cola",
  "durable": true,
  "deadLetterExchange": "dlx.exchange",
  "deadLetterRoutingKey": "mi.cola.dlq"
}

# Eliminar cola
DELETE /api/admin/rabbitmq/queues/{name}

# Purgar cola (eliminar mensajes sin eliminar la cola)
POST /api/admin/rabbitmq/queues/{name}/purge

# Consultar información de cola
GET /api/admin/rabbitmq/queues/{name}
```

### Exchanges
```bash
# Crear exchange
POST /api/admin/rabbitmq/exchanges
{
  "name": "mi.exchange",
  "type": "direct",
  "durable": true
}

# Eliminar exchange
DELETE /api/admin/rabbitmq/exchanges/{name}
```

### Bindings
```bash
# Crear binding
POST /api/admin/rabbitmq/bindings
{
  "queueName": "mi.cola",
  "exchangeName": "mi.exchange",
  "routingKey": "mi.routing.key"
}

# Eliminar binding
DELETE /api/admin/rabbitmq/bindings
{
  "queueName": "mi.cola",
  "exchangeName": "mi.exchange",
  "routingKey": "mi.routing.key"
}
```

### Información
```bash
# Health check
GET /api/admin/rabbitmq/health

# Información del servicio
GET /api/admin/rabbitmq/info
```

## 🏃 Ejecutar Localmente

### Prerequisitos
- Java 17+
- Maven 3.8+
- RabbitMQ corriendo (localhost:5672)

### Pasos

1. **Compilar:**
```powershell
cd backend/rabbitmq-admin
mvn clean package
```

2. **Ejecutar:**
```powershell
mvn spring-boot:run
```

O con variables de entorno personalizadas:
```powershell
$env:SPRING_RABBITMQ_HOST="localhost"
$env:SPRING_RABBITMQ_PORT="5672"
$env:SPRING_RABBITMQ_USERNAME="admin"
$env:SPRING_RABBITMQ_PASSWORD="admin123"
mvn spring-boot:run
```

3. **Verificar:**
- Servicio: http://localhost:8087/api/admin/rabbitmq/health
- Swagger UI: http://localhost:8087/swagger-ui.html
- API Docs: http://localhost:8087/api-docs

## 📚 Documentación API (Swagger)

Una vez iniciado el servicio, accede a:

**http://localhost:8087/swagger-ui.html**

Desde ahí puedes:
- Ver todos los endpoints disponibles
- Probar las APIs directamente desde el navegador
- Ver los modelos de datos (DTOs)
- Consultar ejemplos de request/response

## 🧪 Ejemplos de Uso

### Ejemplo 1: Crear cola con DLQ

```bash
curl -X POST http://localhost:8087/api/admin/rabbitmq/queues \
  -H "Content-Type: application/json" \
  -d '{
    "name": "pedidos.queue",
    "durable": true,
    "deadLetterExchange": "dlx.direct",
    "deadLetterRoutingKey": "pedidos.queue.dlq"
  }'
```

### Ejemplo 2: Crear exchange topic

```bash
curl -X POST http://localhost:8087/api/admin/rabbitmq/exchanges \
  -H "Content-Type: application/json" \
  -d '{
    "name": "events.topic",
    "type": "topic",
    "durable": true
  }'
```

### Ejemplo 3: Crear binding

```bash
curl -X POST http://localhost:8087/api/admin/rabbitmq/bindings \
  -H "Content-Type: application/json" \
  -d '{
    "queueName": "pedidos.queue",
    "exchangeName": "events.topic",
    "routingKey": "order.created"
  }'
```

### Ejemplo 4: Eliminar cola

```bash
curl -X DELETE http://localhost:8087/api/admin/rabbitmq/queues/pedidos.queue
```

## 🐳 Docker

### Construir imagen
```bash
docker build -t rabbitmq-admin:1.0.0 .
```

### Ejecutar contenedor
```bash
docker run -d \
  --name rabbitmq-admin \
  -p 8087:8087 \
  -e SPRING_RABBITMQ_HOST=rabbitmq \
  -e SPRING_RABBITMQ_PORT=5672 \
  -e SPRING_RABBITMQ_USERNAME=admin \
  -e SPRING_RABBITMQ_PASSWORD=admin123 \
  rabbitmq-admin:1.0.0
```

## ⚙️ Configuración

Variables de entorno disponibles:

| Variable | Descripción | Valor por Defecto |
|----------|-------------|-------------------|
| `SPRING_RABBITMQ_HOST` | Host de RabbitMQ | localhost |
| `SPRING_RABBITMQ_PORT` | Puerto de RabbitMQ | 5672 |
| `SPRING_RABBITMQ_USERNAME` | Usuario de RabbitMQ | admin |
| `SPRING_RABBITMQ_PASSWORD` | Contraseña de RabbitMQ | admin123 |
| `SERVER_PORT` | Puerto del microservicio | 8087 |

## 🔒 Validaciones Implementadas

El servicio valida automáticamente:

### Colas
- ✅ Nombre no vacío
- ✅ Nombre con formato válido (solo letras, números, ., -, _)
- ✅ Configuración DLQ consistente

### Exchanges
- ✅ Nombre no vacío
- ✅ Nombre con formato válido
- ✅ Tipo válido (direct, topic, fanout, headers)
- ✅ No permitir eliminar exchange por defecto

### Bindings
- ✅ Cola, exchange y routing key no vacíos
- ✅ Nombres con formato válido

## 📊 Arquitectura

```
┌─────────────────┐
│   Controller    │  ← Endpoints REST
│  (REST API)     │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│    Service      │  ← Lógica de negocio encapsulada
│ (RabbitAdmin)   │     + Validaciones
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│   RabbitAdmin   │  ← Spring AMQP
│  (Spring AMQP)  │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│   RabbitMQ      │  ← Broker
│   Server        │
└─────────────────┘
```

## 🎯 Casos de Uso

1. **Crear infraestructura dinámica**
   - Crear colas bajo demanda según necesidades
   - Configurar DLQs automáticamente

2. **Gestión de entornos**
   - Crear topología de mensajería para testing
   - Limpiar recursos después de pruebas

3. **Mantenimiento**
   - Purgar colas con mensajes acumulados
   - Eliminar recursos obsoletos

4. **Debugging**
   - Consultar estado de colas
   - Verificar configuraciones

## 📝 Logging

El servicio registra todas las operaciones:

```
14:30:45.123 [main] INFO  RabbitAdminService - 📥 Creando cola: QueueRequest{name='test.queue', durable=true}
14:30:45.234 [main] INFO  RabbitAdminService - ✅ Cola creada exitosamente: test.queue
14:30:46.100 [main] INFO  RabbitAdminService - 🗑️  Eliminando cola: test.queue
14:30:46.150 [main] INFO  RabbitAdminService - ✅ Cola eliminada exitosamente: test.queue
```

## 🧪 Testing

Para probar el servicio, primero asegúrate de que RabbitMQ esté corriendo:

```powershell
# Levantar RabbitMQ con Docker
docker compose -f infra/mq/docker-compose.yml up -d

# Verificar que esté healthy
docker compose -f infra/mq/docker-compose.yml ps
```

Luego prueba los endpoints:

```powershell
# Health check
curl http://localhost:8087/api/admin/rabbitmq/health

# Crear cola de prueba
curl -X POST http://localhost:8087/api/admin/rabbitmq/queues `
  -H "Content-Type: application/json" `
  -d '{"name":"test.queue","durable":false}'

# Verificar en RabbitMQ UI
# http://localhost:15672 (admin/admin123)

# Eliminar cola de prueba
curl -X DELETE http://localhost:8087/api/admin/rabbitmq/queues/test.queue
```

## 🚨 Troubleshooting

### Error: Connection refused
```
❌ Error al crear cola: Connection refused
```
**Solución:** Verificar que RabbitMQ esté corriendo en el host y puerto configurados.

### Error: Access refused
```
❌ Error al crear cola: Access refused - user 'admin'
```
**Solución:** Verificar credenciales de RabbitMQ en variables de entorno.

### Error: Validation failed
```
❌ Validación fallida: El nombre de la cola no puede estar vacío
```
**Solución:** Revisar el request body y asegurar que cumple con las validaciones.

## 📄 Licencia

Proyecto académico - DuocUC 2025

## 👥 Autores

Equipo Pedidos360
