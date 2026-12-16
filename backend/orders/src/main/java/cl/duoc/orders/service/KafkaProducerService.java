package cl.duoc.orders.service;

import cl.duoc.orders.dto.OrderEventDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

/**
 * Servicio para publicar eventos de pedidos en Kafka
 */
@Service
public class KafkaProducerService {

    private static final Logger log = LoggerFactory.getLogger(KafkaProducerService.class);
    private static final String ORDERS_TOPIC = "orders.events";

    @Autowired
    private KafkaTemplate<String, OrderEventDTO> kafkaTemplate;

    /**
     * Publica un evento de pedido creado en Kafka
     */
    public void publishOrderCreated(OrderEventDTO event) {
        try {
            log.info("📤 Publicando evento ORDER_CREATED en Kafka: {}", event);
            
            CompletableFuture<SendResult<String, OrderEventDTO>> future = 
                kafkaTemplate.send(ORDERS_TOPIC, event.getOrderId().toString(), event);
            
            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    log.info("✅ Evento publicado exitosamente - Topic: {}, Partition: {}, Offset: {}", 
                            ORDERS_TOPIC,
                            result.getRecordMetadata().partition(),
                            result.getRecordMetadata().offset());
                } else {
                    log.error("❌ Error publicando evento en Kafka: {}", ex.getMessage(), ex);
                }
            });
            
        } catch (Exception e) {
            log.error("❌ Excepción al publicar evento en Kafka: {}", e.getMessage(), e);
        }
    }

    /**
     * Publica un evento de cambio de estado de pedido en Kafka
     */
    public void publishOrderStatusChanged(OrderEventDTO event) {
        try {
            log.info("📤 Publicando evento ORDER_STATUS_CHANGED en Kafka: {}", event);
            
            CompletableFuture<SendResult<String, OrderEventDTO>> future = 
                kafkaTemplate.send(ORDERS_TOPIC, event.getOrderId().toString(), event);
            
            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    log.info("✅ Evento de cambio de estado publicado - Topic: {}, Partition: {}, Offset: {}", 
                            ORDERS_TOPIC,
                            result.getRecordMetadata().partition(),
                            result.getRecordMetadata().offset());
                } else {
                    log.error("❌ Error publicando cambio de estado en Kafka: {}", ex.getMessage(), ex);
                }
            });
            
        } catch (Exception e) {
            log.error("❌ Excepción al publicar cambio de estado en Kafka: {}", e.getMessage(), e);
        }
    }
}
