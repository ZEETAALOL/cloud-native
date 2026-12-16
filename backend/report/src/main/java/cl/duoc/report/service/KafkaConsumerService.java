package cl.duoc.report.service;

import cl.duoc.report.dto.OrderEventDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {
    
    private static final Logger logger = LoggerFactory.getLogger(KafkaConsumerService.class);
    private final AnalyticsService analyticsService;
    private final ObjectMapper objectMapper;
    
    public KafkaConsumerService(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
        this.objectMapper = new ObjectMapper();
    }
    
    @KafkaListener(topics = "orders.events", groupId = "report-service-group")
    public void consumeOrderEvent(String message) {
        try {
            logger.info("📥 Evento recibido de Kafka: {}", message);
            
            // Intentar parsear como OrderEventDTO
            OrderEventDTO event = objectMapper.readValue(message, OrderEventDTO.class);
            
            // Procesar el evento en el servicio de analytics
            analyticsService.processOrderEvent(event);
            
            logger.info("✅ Evento procesado: Order #{} - Status: {}", 
                event.getOrderId(), event.getStatus());
                
        } catch (Exception e) {
            logger.error("❌ Error procesando evento de Kafka: {}", e.getMessage(), e);
        }
    }
    
    @KafkaListener(topics = "pedidos.eventos", groupId = "report-service-group")
    public void consumePedidosEvento(String message) {
        try {
            logger.info("📥 Evento pedidos.eventos recibido: {}", message);
            
            // Intentar parsear como OrderEventDTO
            OrderEventDTO event = objectMapper.readValue(message, OrderEventDTO.class);
            analyticsService.processOrderEvent(event);
            
            logger.info("✅ Evento pedidos procesado correctamente");
                
        } catch (Exception e) {
            logger.error("❌ Error procesando evento pedidos: {}", e.getMessage(), e);
        }
    }
}
