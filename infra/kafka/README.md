# Infraestructura Kafka - Pedidos360

## 🚀 Inicio rápido

### Levantar Kafka + Zookeeper + Kafka UI

```bash
cd infra/kafka
docker-compose up -d
```

### Verificar que están corriendo

```bash
docker-compose ps
```

Deberías ver:
- `pedidos360-zookeeper` (puerto 2181)
- `pedidos360-kafka` (puertos 9092, 9093)
- `pedidos360-kafka-ui` (puerto 8090)

### Acceder a Kafka UI

Abre en tu navegador: **http://localhost:8090**

---

## 📊 Tópicos configurados

| Tópico | Particiones | Réplicas | Retención |
|--------|-------------|----------|-----------|
| `pedidos.eventos` | 3 | 1 | 24 horas |
| `pedidos.analytics` | 2 | 1 | 7 días |

---

## 🔧 Comandos útiles

### Crear tópico manualmente (si es necesario)

```bash
docker exec -it pedidos360-kafka kafka-topics --create \
  --bootstrap-server localhost:9092 \
  --topic pedidos.eventos \
  --partitions 3 \
  --replication-factor 1 \
  --config retention.ms=86400000
```

### Listar tópicos

```bash
docker exec -it pedidos360-kafka kafka-topics --list \
  --bootstrap-server localhost:9092
```

### Ver consumer groups

```bash
docker exec -it pedidos360-kafka kafka-consumer-groups --list \
  --bootstrap-server localhost:9092
```

### Ver detalles de un consumer group

```bash
docker exec -it pedidos360-kafka kafka-consumer-groups --describe \
  --bootstrap-server localhost:9092 \
  --group pedidos360-group
```

---

## 🛑 Detener servicios

```bash
docker-compose down
```

**⚠️ IMPORTANTE:** NO uses `docker-compose down -v` porque elimina los volúmenes con datos.

---

## 🔗 Conexión desde microservicios

**Bootstrap servers:** `localhost:9093` (desde Windows/host)  
**Bootstrap servers:** `kafka:9092` (desde otros contenedores Docker)
