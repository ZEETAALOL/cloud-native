<template>
  <div class="create-order-container">
    <div class="card">
      <h1>🛒 Crear Nuevo Pedido</h1>
      
      <form @submit.prevent="createOrder" class="order-form">
        <div class="form-group">
          <label>📧 Email del Cliente:</label>
          <input 
            v-model="form.customerEmail" 
            type="email" 
            required 
            placeholder="cliente@ejemplo.com"
          />
        </div>

        <div class="form-group">
          <label>💰 Total del Pedido ($):</label>
          <input 
            v-model.number="form.total" 
            type="number" 
            min="1" 
            step="0.01" 
            required 
            placeholder="15000"
          />
        </div>

        <div class="form-group">
          <label>📝 Detalles (opcional):</label>
          <textarea 
            v-model="form.details" 
            placeholder="2x Café Latte, 1x Croissant..."
            rows="4"
          ></textarea>
        </div>

        <button type="submit" class="btn-submit" :disabled="loading">
          <span v-if="loading">⏳ Procesando...</span>
          <span v-else>✅ CREAR PEDIDO Y ENVIAR A RABBITMQ</span>
        </button>
      </form>

      <div v-if="response" class="response-box" :class="response.success ? 'success' : 'error'">
        <h3>{{ response.success ? '✅ ¡Pedido Creado!' : '❌ Error' }}</h3>
        <p><strong>Mensaje:</strong> {{ response.message }}</p>
        <p v-if="response.orderId"><strong>ID del Pedido:</strong> {{ response.orderId }}</p>
        <p v-if="response.status"><strong>Estado:</strong> {{ response.status }}</p>
        
        <div v-if="response.success" class="info-box">
          <p><strong>🎉 El pedido fue publicado a RabbitMQ en 3 colas:</strong></p>
          <ul>
            <li>📧 <strong>q.cmd.email</strong> → Notificación al cliente</li>
            <li>👨‍🍳 <strong>q.cmd.kitchen</strong> → Ticket para cocina</li>
            <li>🧾 <strong>q.cmd.invoice</strong> → Generar factura</li>
          </ul>
          <p class="small-text">Revisa los logs de Notify en EC2 para ver los mensajes procesados.</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios';
import { API_BASE_URL } from '../config';

export default {
  name: 'CreateOrder',
  data() {
    return {
      form: {
        customerEmail: 'cliente@pedidos360.cl',
        total: 25000,
        details: '2x Café Americano, 1x Sandwich Vegano, 1x Brownie'
      },
      loading: false,
      response: null
    };
  },
  methods: {
    async createOrder() {
      this.loading = true;
      this.response = null;

      try {
        const res = await axios.post(`${API_BASE_URL}/orders`, this.form);
        this.response = res.data;
        
        if (this.response.success) {
          // Limpiar formulario tras éxito
          setTimeout(() => {
            this.form.details = '';
          }, 3000);
        }
      } catch (error) {
        console.error('Error creando pedido:', error);
        this.response = {
          success: false,
          message: error.response?.data?.message || 'Error al crear el pedido'
        };
      } finally {
        this.loading = false;
      }
    }
  }
};
</script>

<style scoped>
.create-order-container {
  max-width: 700px;
  margin: 2rem auto;
  padding: 1rem;
}

.card {
  background: white;
  border-radius: 12px;
  padding: 2rem;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

h1 {
  color: #2c3e50;
  margin-bottom: 1.5rem;
}

.order-form {
  margin-bottom: 2rem;
}

.form-group {
  margin-bottom: 1.5rem;
}

label {
  display: block;
  font-weight: 600;
  margin-bottom: 0.5rem;
  color: #34495e;
}

input, textarea {
  width: 100%;
  padding: 0.75rem;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 1rem;
  transition: border-color 0.3s;
}

input:focus, textarea:focus {
  outline: none;
  border-color: #3498db;
}

.btn-submit {
  width: 100%;
  padding: 1rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 1.1rem;
  font-weight: 600;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.btn-submit:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.btn-submit:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.response-box {
  padding: 1.5rem;
  border-radius: 8px;
  margin-top: 1.5rem;
}

.response-box.success {
  background: #d4edda;
  border: 2px solid #28a745;
  color: #155724;
}

.response-box.error {
  background: #f8d7da;
  border: 2px solid #dc3545;
  color: #721c24;
}

.response-box h3 {
  margin-top: 0;
}

.info-box {
  margin-top: 1rem;
  padding: 1rem;
  background: #fff3cd;
  border: 2px solid #ffc107;
  border-radius: 8px;
}

.info-box ul {
  margin: 0.5rem 0;
  padding-left: 1.5rem;
}

.info-box li {
  margin: 0.5rem 0;
}

.small-text {
  font-size: 0.9rem;
  color: #666;
  margin-top: 0.5rem;
}
</style>
