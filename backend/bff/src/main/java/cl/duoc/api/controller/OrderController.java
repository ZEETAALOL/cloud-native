package cl.duoc.api.controller;

import cl.duoc.api.service.KafkaProducerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.Random;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);
    private final KafkaProducerService kafkaProducerService;
    private final RestTemplate restTemplate;
    private final Random random = new Random();
    
    @Value("${services.orders.url:http://orders-service:8081}")
    private String ordersServiceUrl;
    
    public OrderController(KafkaProducerService kafkaProducerService, RestTemplate restTemplate) {
        this.kafkaProducerService = kafkaProducerService;
        this.restTemplate = restTemplate;
    }
    
    /**
     * POST /api/orders - Delegar creación de pedido al microservicio Orders
     */
    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody Map<String, Object> request) {
        try {
            logger.info("🛒 BFF: Delegando creación de pedido al microservicio Orders");
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);
            
            ResponseEntity<Map> response = restTemplate.exchange(
                ordersServiceUrl + "/api/orders",
                HttpMethod.POST,
                entity,
                Map.class
            );
            
            logger.info("✅ Pedido creado exitosamente: {}", response.getBody());
            return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
            
        } catch (Exception e) {
            logger.error("❌ Error delegando creación de pedido: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "Error al crear pedido: " + e.getMessage()));
        }
    }
    
    /**
     * GET /api/orders/{id} - Delegar consulta de pedido al microservicio Orders
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderById(@PathVariable Long id) {
        try {
            logger.info("📋 BFF: Obteniendo pedido {} del microservicio Orders", id);
            
            ResponseEntity<Map> response = restTemplate.exchange(
                ordersServiceUrl + "/api/orders/" + id,
                HttpMethod.GET,
                null,
                Map.class
            );
            
            return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
            
        } catch (Exception e) {
            logger.error("❌ Error obteniendo pedido {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Pedido no encontrado"));
        }
    }
    
    /**
     * GET /api/orders - Delegar listado de pedidos al microservicio Orders
     */
    @GetMapping
    public ResponseEntity<?> getAllOrders() {
        try {
            logger.info("📋 BFF: Obteniendo todos los pedidos del microservicio Orders");
            
            ResponseEntity<Object> response = restTemplate.exchange(
                ordersServiceUrl + "/api/orders",
                HttpMethod.GET,
                null,
                Object.class
            );
            
            return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
            
        } catch (Exception e) {
            logger.error("❌ Error obteniendo pedidos: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "Error al obtener pedidos"));
        }
    }
    
    @PostMapping("/simulate")
    public ResponseEntity<Map<String, Object>> simulateOrder(@RequestBody Map<String, Object> request) {
        try {
            Long orderId = random.nextLong(1000, 9999);
            String customerName = (String) request.getOrDefault("customerName", "Cliente Demo");
            String productName = (String) request.getOrDefault("productName", "Producto Demo");
            Integer quantity = (Integer) request.getOrDefault("quantity", 1);
            Number totalAmountNum = (Number) request.getOrDefault("totalAmount", 50000.0);
            Double totalAmount = totalAmountNum.doubleValue();
            
            logger.info("🛒 Simulando creación de pedido: orderId={}, customer={}", orderId, customerName);
            
            // Publicar evento ORDER_CREATED
            kafkaProducerService.publishOrderCreated(orderId, customerName, totalAmount, productName, quantity);
            
            return ResponseEntity.ok(Map.of(
                "orderId", orderId,
                "customerName", customerName,
                "productName", productName,
                "quantity", quantity,
                "totalAmount", totalAmount,
                "status", "PENDING",
                "message", "Pedido creado y evento publicado a Kafka"
            ));
            
        } catch (Exception e) {
            logger.error("Error simulando pedido: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/{orderId}/complete")
    public ResponseEntity<Map<String, Object>> completeOrder(@PathVariable Long orderId) {
        try {
            logger.info("✅ Completando pedido: orderId={}", orderId);
            
            kafkaProducerService.publishOrderCompleted(orderId, "Cliente Demo", 50000.0, "Producto Demo", 1);
            
            return ResponseEntity.ok(Map.of(
                "orderId", orderId,
                "status", "COMPLETED",
                "message", "Pedido completado y evento publicado a Kafka"
            ));
            
        } catch (Exception e) {
            logger.error("Error completando pedido: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                .body(Map.of("error", e.getMessage()));
        }
    }
}
