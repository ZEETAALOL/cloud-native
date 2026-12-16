package cl.duoc.api.service;

import cl.duoc.api.dto.OrderEventDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducerService {
    
    private static final Logger logger = LoggerFactory.getLogger(KafkaProducerService.class);
    private static final String ORDERS_TOPIC = "orders.events";
    
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    
    public KafkaProducerService(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = new ObjectMapper();
    }
    
    public void publishOrderEvent(OrderEventDTO event) {
        try {
            String eventJson = objectMapper.writeValueAsString(event);
            
            kafkaTemplate.send(ORDERS_TOPIC, event.getOrderId().toString(), eventJson)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        logger.info("📤 Evento publicado a Kafka: topic={}, orderId={}, eventType={}", 
                            ORDERS_TOPIC, event.getOrderId(), event.getEventType());
                    } else {
                        logger.error("❌ Error publicando evento a Kafka: {}", ex.getMessage(), ex);
                    }
                });
                
        } catch (Exception e) {
            logger.error("❌ Error serializando evento: {}", e.getMessage(), e);
        }
    }
    
    public void publishOrderCreated(Long orderId, String customerName, Double totalAmount, 
                                   String productName, Integer quantity) {
        OrderEventDTO event = new OrderEventDTO(
            orderId, customerName, "PENDING", totalAmount, 
            productName, quantity, "ORDER_CREATED"
        );
        publishOrderEvent(event);
    }
    
    public void publishOrderUpdated(Long orderId, String customerName, String status, 
                                   Double totalAmount, String productName, Integer quantity) {
        OrderEventDTO event = new OrderEventDTO(
            orderId, customerName, status, totalAmount, 
            productName, quantity, "ORDER_UPDATED"
        );
        publishOrderEvent(event);
    }
    
    public void publishOrderCompleted(Long orderId, String customerName, Double totalAmount,
                                     String productName, Integer quantity) {
        OrderEventDTO event = new OrderEventDTO(
            orderId, customerName, "COMPLETED", totalAmount,
            productName, quantity, "ORDER_COMPLETED"
        );
        publishOrderEvent(event);
    }
}
