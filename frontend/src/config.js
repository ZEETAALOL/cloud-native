// Configuración de la API Backend
export const API_BASE_URL = 'http://localhost:8081/api';

// Kafka Admin API (EC2-3)
export const KAFKA_API_BASE_URL = 'http://23.22.135.102:8085/api/kafka';

export const API_ENDPOINTS = {
  products: `${API_BASE_URL}/products`,
  orders: `${API_BASE_URL}/orders`,
  audit: `${API_BASE_URL}/audit`,
  data: `${API_BASE_URL}/data`,
  notify: `${API_BASE_URL}/messaging/send-email`,
  
  // Kafka endpoints
  kafkaTopics: `${KAFKA_API_BASE_URL}/admin/topics`,
  kafkaPublish: `${KAFKA_API_BASE_URL}/producer/publish`,
  kafkaEvents: `${KAFKA_API_BASE_URL}/admin/events`,
};
