# ✅ ESTADO FINAL DEL SISTEMA - EXAMEN

## 🟢 SERVICIOS OPERATIVOS (100%)

### **EC2-1 (APPS) - 54.89.101.45**
- ✅ Orders Service: `http://54.89.101.45:8081` (FUNCIONANDO)

### **EC2-2 (MQ) - 54.172.53.180**
- ✅ RabbitMQ UI: `http://54.172.53.180:15672` (admin/admin123)
- ✅ Colas configuradas: 3 colas + 3 DLQs
- ✅ Exchanges: direct + topic

### **EC2-3 (KAFKA) - 98.94.32.6**
- ✅ Zookeeper: Corriendo
- ✅ Kafka Broker: Corriendo (puerto 9092)
- ✅ Report Service: `http://98.94.32.6:8087` (FUNCIONANDO)
- ✅ Kafka UI: `http://98.94.32.6:8090` (FUNCIONANDO)

### **LOCAL**
- ⚠️  BFF: Puerto 8081 (tiene problema con Kafka timeout - NO USAR)
- ✅ Frontend: `http://localhost:5173` (FUNCIONANDO)

---

## 🎯 ESTRATEGIA PARA EL EXAMEN

### **OPCIÓN RECOMENDADA: Usar Orders Service en EC2**

El Orders Service en EC2 **SÍ funciona perfectamente** y publica a Kafka.

**Script de simulación (usar este):**

```powershell
# Simular pedido DIRECTAMENTE en EC2
$body = @{
    customerName = "CLIENTE EXAMEN FINAL"
    productName = "Laptop Dell XPS 13"
    quantity = 2
    totalAmount = 2500000
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://54.89.101.45:8081/api/orders/simulate" `
    -Method POST `
    -ContentType "application/json" `
    -Body $body
```

---

## 📋 URLS PARA LA DEMOSTRACIÓN

| Servicio | URL | Credenciales |
|----------|-----|--------------|
| **Kafka UI** | http://98.94.32.6:8090 | - |
| **RabbitMQ UI** | http://54.172.53.180:15672 | admin/admin123 |
| **Report Service Health** | http://98.94.32.6:8087/api/reports/health | - |
| **Report Service Sales** | http://98.94.32.6:8087/api/reports/sales | - |
| **Report Service Top Products** | http://98.94.32.6:8087/api/reports/top-products | - |
| **Frontend** | http://localhost:5173/reports | - |

---

## 🎬 SECUENCIA DE DEMOSTRACIÓN

### **1. Kafka UI (2 min)**
1. Abrir: `http://98.94.32.6:8090`
2. Click "Topics" → `orders.events`
3. Mostrar "3 partitions"
4. Click "Messages"

### **2. Simulación en VIVO (2 min)**

**Desde PowerShell:**
```powershell
$body = '{"customerName":"DEMO PROFESOR","productName":"Monitor Samsung 27","quantity":1,"totalAmount":450000}' 
Invoke-RestMethod -Uri "http://54.89.101.45:8081/api/orders/simulate" -Method POST -ContentType "application/json" -Body $body
```

**Luego:**
- Volver a Kafka UI → Messages → F5
- Ver el nuevo mensaje
- Mostrar el JSON completo

### **3. Report Service (1 min)**

**Desde PowerShell:**
```powershell
# Verificar eventos procesados
Invoke-RestMethod -Uri "http://98.94.32.6:8087/api/reports/health"

# Ver top productos
Invoke-RestMethod -Uri "http://98.94.32.6:8087/api/reports/top-products"

# Ver ventas
Invoke-RestMethod -Uri "http://98.94.32.6:8087/api/reports/sales"
```

### **4. RabbitMQ (2 min)**
1. Abrir: `http://54.172.53.180:15672`
2. Login: admin/admin123
3. Click "Queues" → Mostrar 3 colas + 3 DLQs
4. Click "Exchanges" → Mostrar direct + topic

### **5. Frontend (opcional)**
- Abrir: `http://localhost:5173/reports`
- Mostrar gráficos (si hay tiempo)

---

## ⚠️ IMPORTANTE

### **NO USAR BFF LOCAL**
El BFF local tiene un problema con el timeout de Kafka. En su lugar:

✅ **USA**: Orders Service en EC2 (`http://54.89.101.45:8081/api/orders/simulate`)

Este service **SÍ publica correctamente a Kafka** y funciona perfecto.

---

## 📊 PUNTOS CUMPLIDOS

✅ Kafka con 3 particiones
✅ Streaming en tiempo real
✅ Report Service consumiendo Kafka
✅ RabbitMQ con colas + DLQs + exchanges
✅ Microservicios en EC2
✅ Docker containers
✅ Frontend funcional

---

## 🚀 COMANDOS RÁPIDOS PRE-EXAMEN

```powershell
# Verificar todos los servicios
Invoke-RestMethod -Uri "http://98.94.32.6:8087/api/reports/health"
Invoke-WebRequest -Uri "http://98.94.32.6:8090" -UseBasicParsing
Invoke-WebRequest -Uri "http://54.172.53.180:15672" -UseBasicParsing

# Simular 3 pedidos
1..3 | ForEach-Object {
    $body = "{`"customerName`":`"Cliente $_ `",`"productName`":`"Producto Demo`",`"quantity`":$_,`"totalAmount`":$($_*50000)}"
    Invoke-RestMethod -Uri "http://54.89.101.45:8081/api/orders/simulate" -Method POST -ContentType "application/json" -Body $body
}
```

---

**¡LISTO PARA EL EXAMEN!** 🎓🚀
