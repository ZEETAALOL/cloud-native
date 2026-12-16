import axios from 'axios';

const KAFKA_BASE_URL = 'http://23.22.135.102:8085/api/kafka';

class KafkaService {
  // Enviar evento de pedido a Kafka
  async enviarEventoPedido(evento) {
    try {
      const response = await axios.post(`${KAFKA_BASE_URL}/producer/pedido-evento`, evento);
      return response.data;
    } catch (error) {
      console.error('Error enviando evento a Kafka:', error);
      throw error;
    }
  }

  // Obtener lista de topics
  async obtenerTopics() {
    try {
      const response = await axios.get(`${KAFKA_BASE_URL}/admin/topics`);
      return response.data;
    } catch (error) {
      console.error('Error obteniendo topics:', error);
      throw error;
    }
  }

  // Obtener información de un topic específico
  async obtenerInfoTopic(topicName) {
    try {
      const response = await axios.get(`${KAFKA_BASE_URL}/admin/topics/${topicName}`);
      return response.data;
    } catch (error) {
      console.error('Error obteniendo info del topic:', error);
      throw error;
    }
  }

  // Obtener eventos consumidos
  async obtenerEventos(limit = 50) {
    try {
      const response = await axios.get(`${KAFKA_BASE_URL}/admin/eventos`, {
        params: { limit }
      });
      return response.data;
    } catch (error) {
      console.error('Error obteniendo eventos:', error);
      throw error;
    }
  }

  // Obtener eventos por topic
  async obtenerEventosPorTopic(topic, limit = 50) {
    try {
      const response = await axios.get(`${KAFKA_BASE_URL}/admin/eventos/${topic}`, {
        params: { limit }
      });
      return response.data;
    } catch (error) {
      console.error('Error obteniendo eventos del topic:', error);
      throw error;
    }
  }

  // Obtener estadísticas
  async obtenerEstadisticas() {
    try {
      const response = await axios.get(`${KAFKA_BASE_URL}/admin/stats`);
      return response.data;
    } catch (error) {
      console.error('Error obteniendo estadísticas:', error);
      throw error;
    }
  }

  // Enviar datos de analytics
  async enviarAnalytics(data, key) {
    try {
      const response = await axios.post(`${KAFKA_BASE_URL}/producer/analytics`, data, {
        params: { key }
      });
      return response.data;
    } catch (error) {
      console.error('Error enviando analytics:', error);
      throw error;
    }
  }

  // Enviar mensaje genérico
  async enviarMensaje(topic, key, message) {
    try {
      const response = await axios.post(`${KAFKA_BASE_URL}/producer/send`, {
        topic: topic,
        key: key,
        message: message
      });
      return response.data;
    } catch (error) {
      console.error('Error enviando mensaje:', error);
      throw error;
    }
  }
}

export default new KafkaService();
