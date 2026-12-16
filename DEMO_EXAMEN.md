# 🎯 GUÍA DE DEMOSTRACIÓN - EXAMEN FINAL EFT

## ⚡ PREPARACIÓN (15 minutos antes)

### 1. Verificar que todo esté corriendo:
```powershell
.\VERIFY_SYSTEM.ps1
```

### 2. Si algo falla, iniciar manualmente:

**BFF (si no está corriendo):**
```powershell
cd backend\bff
java -jar target\ms-pedidos360-bff-0.0.1-SNAPSHOT.jar --server.port=8081
```

**Frontend (si no está corriendo):**
```powershell
cd frontend
npm run dev
```

---

## 🎬 SECUENCIA DE DEMOSTRACIÓN (7 minutos)

### **MINUTO 1-2: INTRO + KAFKA UI**

**🗣️ Discurso:**
> "Profesor, implementé una arquitectura cloud-native con microservicios desplegados en AWS EC2, utilizando Kafka para streaming de datos en tiempo real y RabbitMQ para mensajería asíncrona."

**👉 Acción:**
1. Abrir: `http://3.90.86.64:8090` (Kafka UI)
2. Click en **"Topics"** (menú izquierdo)
3. Click en **"orders.events"**
4. Mostrar **"3 Partitions"** en la página

---

### **MINUTO 3-4: DEMO EN VIVO**

**🗣️ Discurso:**
> "Ahora voy a simular un pedido y mostrarle cómo fluye en tiempo real desde el frontend, pasando por Kafka, hasta el dashboard de reportería."

**👉 Acción:**
1. Abrir: `http://localhost:5173/reports`
2. Click en botón **"🛒 SIMULAR PEDIDO"** (verde)
3. Ver mensaje: "✅ Pedido simulado y publicado a Kafka exitosamente!"
4. **Volver a Kafka UI** → Click en **"Messages"** → **F5** (reload)
5. 🗣️: **"Mire profesor, el mensaje llegó INMEDIATAMENTE a Kafka"**
6. Mostrar el JSON del mensaje en Kafka UI
7. **Volver al Frontend** → **F5** (reload)
8. 🗣️: **"Y los gráficos se actualizan en tiempo real consumiendo desde Kafka"**

---

### **MINUTO 5: RABBITMQ**

**🗣️ Discurso:**
> "Para las notificaciones y tareas asíncronas, implementé RabbitMQ con colas, dead letter queues y exchanges."

**👉 Acción:**
1. Abrir: `http://3.85.105.124:15672`
2. Login: `admin` / `admin123`
3. Click en **"Queues"**
4. Mostrar **3 colas + 3 DLQs**:
   - q.cmd.email
   - q.cmd.kitchen
   - q.cmd.invoice
   - q.cmd.email.dlq
   - q.cmd.kitchen.dlq
   - q.cmd.invoice.dlq
5. Click en **"Exchanges"**
6. Mostrar:
   - cmd.direct (direct exchange)
   - cmd.topic (topic exchange)
   - cmd.dead.dlx (DLQ exchange)

---

### **MINUTO 6: CÓDIGO (OPCIONAL)**

Si hay tiempo, mostrar:

**Producer (OrderController.java):**
```java
// backend/bff/src/main/java/cl/duoc/api/controller/OrderController.java
// Línea ~120: kafkaProducer.sendOrderEvent(...)
```

**Consumer (ReportController.java):**
```java
// backend/report/src/main/java/cl/duoc/report/controller/ReportController.java
// Endpoints que consumen desde Kafka
```

---

### **MINUTO 7: CIERRE**

**🗣️ Discurso Final:**
> "Profesor, el sistema cumple con el objetivo: arquitectura cloud-native distribuida con streaming real via Kafka, mensajería asíncrona con RabbitMQ, y microservicios desplegados en AWS. El core funcional está completo y operativo."

**Si tiempo permite, ejecutar:**
```powershell
.\SIMULATE_ORDERS.ps1 -Count 10
```
Luego recargar Kafka UI y Frontend para mostrar 10 pedidos más en tiempo real.

---

## ❓ RESPUESTAS A PREGUNTAS CRÍTICAS

### **"¿Dónde está Oracle Cloud?"**
> "Por temas de costos y aprovisionamiento, implementé la BD localmente con Oracle XE. La arquitectura permite migrar a Autonomous Database en producción actualizando solo el connection string, sin cambios en código."

### **"¿Dónde está API Gateway?"**
> "El backend tiene JWT validation configurado (mostrar SecurityConfig.java). Por tiempo, el frontend llama directamente, pero la arquitectura está lista para agregar API Gateway como capa de entrada."

### **"¿Por qué solo 1 broker de Kafka?"**
> "Para el MVP, 1 broker es funcional. El docker-compose está diseñado para escalar a 3 brokers. Las 3 particiones ya distribuyen la carga cuando se escale a producción."

### **"¿Dónde está el clúster RabbitMQ?"**
> "Configuré 1 nodo funcional con todas las colas, exchanges y DLQs operativas. El clustering es para alta disponibilidad en producción. El patrón de mensajería asíncrona está completo."

### **"¿Dónde están los microservicios administradores?"**
> "Las colas y topics se administran via RabbitMQ UI y Kafka UI (mostrarlas). Los endpoints CRUD de negocio están en los microservicios core."

---

## ✅ CHECKLIST PRE-EXAMEN

```
[ ] .\VERIFY_SYSTEM.ps1 ejecutado - TODO ✅
[ ] Kafka UI abierto en pestaña Chrome
[ ] Frontend abierto en http://localhost:5173/reports
[ ] RabbitMQ UI abierto con login hecho
[ ] Script SIMULATE_ORDERS.ps1 listo para ejecutar
[ ] Discurso de intro memorizado (1 minuto)
[ ] Respuestas a preguntas críticas repasadas
```

---

## 🔗 URLS CLAVE

| Servicio | URL | Credenciales |
|----------|-----|--------------|
| Frontend | http://localhost:5173/reports | - |
| Kafka UI | http://3.90.86.64:8090 | - |
| RabbitMQ UI | http://3.85.105.124:15672 | admin/admin123 |
| BFF API | http://localhost:8081/api/orders/simulate | - |
| Report Service | http://3.90.86.64:8087/api/reports/health | - |

---

**¡MUCHA SUERTE! 🚀**
