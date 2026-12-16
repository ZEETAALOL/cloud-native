package cl.duoc.rabbitmqadmin.service;

import cl.duoc.rabbitmqadmin.dto.BindingRequest;
import cl.duoc.rabbitmqadmin.dto.ExchangeRequest;
import cl.duoc.rabbitmqadmin.dto.QueueRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Servicio encapsulado para administración de RabbitMQ
 * 
 * Responsabilidades:
 * - Crear/eliminar colas con configuración DLQ opcional
 * - Crear/eliminar exchanges (direct, topic, fanout, headers)
 * - Crear/eliminar bindings entre colas y exchanges
 * - Consultar información de componentes
 * 
 * @author Equipo Pedidos360
 */
@Service
public class RabbitAdminService {
    
    private static final Logger logger = LoggerFactory.getLogger(RabbitAdminService.class);
    
    @Autowired
    private RabbitAdmin rabbitAdmin;
    
    // ==================== GESTIÓN DE COLAS ====================
    
    /**
     * Crea una cola en RabbitMQ
     * 
     * @param request Solicitud con configuración de la cola
     * @throws IllegalArgumentException si la cola ya existe
     */
    public void createQueue(QueueRequest request) {
        logger.info("📥 Creando cola: {}", request);
        
        try {
            // Validación adicional de negocio
            if (request.getName() == null || request.getName().trim().isEmpty()) {
                throw new IllegalArgumentException("El nombre de la cola no puede estar vacío");
            }
            
            // Configurar argumentos de la cola
            Map<String, Object> args = new HashMap<>();
            
            // Configurar DLQ si se especificó
            if (request.getDeadLetterExchange() != null && !request.getDeadLetterExchange().isEmpty()) {
                args.put("x-dead-letter-exchange", request.getDeadLetterExchange());
                
                if (request.getDeadLetterRoutingKey() != null) {
                    args.put("x-dead-letter-routing-key", request.getDeadLetterRoutingKey());
                }
                
                logger.info("🔀 Configurando DLQ: exchange={}, routingKey={}", 
                           request.getDeadLetterExchange(), 
                           request.getDeadLetterRoutingKey());
            }
            
            // Crear la cola
            Queue queue = new Queue(
                request.getName(),
                request.isDurable(),
                request.isExclusive(),
                request.isAutoDelete(),
                args.isEmpty() ? null : args
            );
            
            // Declarar en RabbitMQ
            String queueName = rabbitAdmin.declareQueue(queue);
            
            logger.info("✅ Cola creada exitosamente: {}", queueName);
            
        } catch (Exception e) {
            logger.error("❌ Error al crear cola: {}", request.getName(), e);
            throw new RuntimeException("Error al crear cola: " + e.getMessage(), e);
        }
    }
    
    /**
     * Elimina una cola de RabbitMQ
     * 
     * @param queueName Nombre de la cola a eliminar
     * @return true si se eliminó, false si no existía
     */
    public boolean deleteQueue(String queueName) {
        logger.info("🗑️  Eliminando cola: {}", queueName);
        
        try {
            // Validación
            if (queueName == null || queueName.trim().isEmpty()) {
                throw new IllegalArgumentException("El nombre de la cola no puede estar vacío");
            }
            
            // Eliminar la cola
            boolean deleted = rabbitAdmin.deleteQueue(queueName);
            
            if (deleted) {
                logger.info("✅ Cola eliminada exitosamente: {}", queueName);
            } else {
                logger.warn("⚠️  La cola no existía: {}", queueName);
            }
            
            return deleted;
            
        } catch (Exception e) {
            logger.error("❌ Error al eliminar cola: {}", queueName, e);
            throw new RuntimeException("Error al eliminar cola: " + e.getMessage(), e);
        }
    }
    
    /**
     * Purga todos los mensajes de una cola
     * 
     * @param queueName Nombre de la cola a purgar
     */
    public void purgeQueue(String queueName) {
        logger.info("🧹 Purgando cola: {}", queueName);
        
        try {
            rabbitAdmin.purgeQueue(queueName);
            logger.info("✅ Cola purgada exitosamente: {}", queueName);
            
        } catch (Exception e) {
            logger.error("❌ Error al purgar cola: {}", queueName, e);
            throw new RuntimeException("Error al purgar cola: " + e.getMessage(), e);
        }
    }
    
    // ==================== GESTIÓN DE EXCHANGES ====================
    
    /**
     * Crea un exchange en RabbitMQ
     * 
     * @param request Solicitud con configuración del exchange
     */
    public void createExchange(ExchangeRequest request) {
        logger.info("📤 Creando exchange: {}", request);
        
        try {
            // Validaciones
            if (request.getName() == null || request.getName().trim().isEmpty()) {
                throw new IllegalArgumentException("El nombre del exchange no puede estar vacío");
            }
            
            if (request.getType() == null || request.getType().trim().isEmpty()) {
                throw new IllegalArgumentException("El tipo de exchange es obligatorio");
            }
            
            // Crear el exchange según el tipo
            Exchange exchange;
            
            switch (request.getType().toLowerCase()) {
                case "direct":
                    exchange = new DirectExchange(
                        request.getName(),
                        request.isDurable(),
                        request.isAutoDelete()
                    );
                    break;
                    
                case "topic":
                    exchange = new TopicExchange(
                        request.getName(),
                        request.isDurable(),
                        request.isAutoDelete()
                    );
                    break;
                    
                case "fanout":
                    exchange = new FanoutExchange(
                        request.getName(),
                        request.isDurable(),
                        request.isAutoDelete()
                    );
                    break;
                    
                case "headers":
                    exchange = new HeadersExchange(
                        request.getName(),
                        request.isDurable(),
                        request.isAutoDelete()
                    );
                    break;
                    
                default:
                    throw new IllegalArgumentException(
                        "Tipo de exchange inválido: " + request.getType() + 
                        ". Tipos válidos: direct, topic, fanout, headers"
                    );
            }
            
            // Declarar en RabbitMQ
            rabbitAdmin.declareExchange(exchange);
            
            logger.info("✅ Exchange creado exitosamente: {} (tipo: {})", 
                       request.getName(), request.getType());
            
        } catch (IllegalArgumentException e) {
            logger.error("❌ Validación fallida: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("❌ Error al crear exchange: {}", request.getName(), e);
            throw new RuntimeException("Error al crear exchange: " + e.getMessage(), e);
        }
    }
    
    /**
     * Elimina un exchange de RabbitMQ
     * 
     * @param exchangeName Nombre del exchange a eliminar
     * @return true si se eliminó
     */
    public boolean deleteExchange(String exchangeName) {
        logger.info("🗑️  Eliminando exchange: {}", exchangeName);
        
        try {
            // Validación
            if (exchangeName == null || exchangeName.trim().isEmpty()) {
                throw new IllegalArgumentException("El nombre del exchange no puede estar vacío");
            }
            
            // No permitir eliminar el exchange por defecto
            if (exchangeName.isEmpty() || exchangeName.equals("amq.direct")) {
                throw new IllegalArgumentException(
                    "No se puede eliminar el exchange por defecto"
                );
            }
            
            // Eliminar el exchange
            boolean deleted = rabbitAdmin.deleteExchange(exchangeName);
            
            logger.info("✅ Exchange eliminado exitosamente: {}", exchangeName);
            
            return deleted;
            
        } catch (IllegalArgumentException e) {
            logger.error("❌ Validación fallida: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("❌ Error al eliminar exchange: {}", exchangeName, e);
            throw new RuntimeException("Error al eliminar exchange: " + e.getMessage(), e);
        }
    }
    
    // ==================== GESTIÓN DE BINDINGS ====================
    
    /**
     * Crea un binding entre una cola y un exchange
     * 
     * @param request Solicitud con configuración del binding
     */
    public void createBinding(BindingRequest request) {
        logger.info("🔗 Creando binding: {}", request);
        
        try {
            // Validaciones
            if (request.getQueueName() == null || request.getQueueName().trim().isEmpty()) {
                throw new IllegalArgumentException("El nombre de la cola es obligatorio");
            }
            
            if (request.getExchangeName() == null || request.getExchangeName().trim().isEmpty()) {
                throw new IllegalArgumentException("El nombre del exchange es obligatorio");
            }
            
            if (request.getRoutingKey() == null || request.getRoutingKey().trim().isEmpty()) {
                throw new IllegalArgumentException("La routing key es obligatoria");
            }
            
            // Crear el binding
            Binding binding = BindingBuilder
                .bind(new Queue(request.getQueueName()))
                .to(new DirectExchange(request.getExchangeName()))
                .with(request.getRoutingKey());
            
            // Declarar en RabbitMQ
            rabbitAdmin.declareBinding(binding);
            
            logger.info("✅ Binding creado exitosamente: queue={}, exchange={}, routingKey={}", 
                       request.getQueueName(), 
                       request.getExchangeName(), 
                       request.getRoutingKey());
            
        } catch (IllegalArgumentException e) {
            logger.error("❌ Validación fallida: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("❌ Error al crear binding", e);
            throw new RuntimeException("Error al crear binding: " + e.getMessage(), e);
        }
    }
    
    /**
     * Elimina un binding entre una cola y un exchange
     * 
     * @param request Solicitud con la configuración del binding a eliminar
     */
    public void deleteBinding(BindingRequest request) {
        logger.info("🗑️  Eliminando binding: {}", request);
        
        try {
            // Validaciones
            if (request.getQueueName() == null || request.getQueueName().trim().isEmpty()) {
                throw new IllegalArgumentException("El nombre de la cola es obligatorio");
            }
            
            if (request.getExchangeName() == null || request.getExchangeName().trim().isEmpty()) {
                throw new IllegalArgumentException("El nombre del exchange es obligatorio");
            }
            
            if (request.getRoutingKey() == null || request.getRoutingKey().trim().isEmpty()) {
                throw new IllegalArgumentException("La routing key es obligatoria");
            }
            
            // Crear el binding para eliminarlo
            Binding binding = BindingBuilder
                .bind(new Queue(request.getQueueName()))
                .to(new DirectExchange(request.getExchangeName()))
                .with(request.getRoutingKey());
            
            // Eliminar de RabbitMQ
            rabbitAdmin.removeBinding(binding);
            
            logger.info("✅ Binding eliminado exitosamente: queue={}, exchange={}, routingKey={}", 
                       request.getQueueName(), 
                       request.getExchangeName(), 
                       request.getRoutingKey());
            
        } catch (IllegalArgumentException e) {
            logger.error("❌ Validación fallida: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("❌ Error al eliminar binding", e);
            throw new RuntimeException("Error al eliminar binding: " + e.getMessage(), e);
        }
    }
    
    // ==================== CONSULTAS ====================
    
    /**
     * Obtiene propiedades de una cola
     * 
     * @param queueName Nombre de la cola
     * @return Propiedades de la cola o null si no existe
     */
    public Properties getQueueProperties(String queueName) {
        try {
            return rabbitAdmin.getQueueProperties(queueName);
        } catch (Exception e) {
            logger.warn("⚠️  No se pudieron obtener propiedades de la cola: {}", queueName);
            return null;
        }
    }
    
    /**
     * Obtiene información del estado de RabbitAdmin
     * 
     * @return Información básica del servicio
     */
    public Map<String, Object> getAdminInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("service", "RabbitMQ Admin Service");
        info.put("version", "1.0.0");
        info.put("status", "running");
        info.put("timestamp", System.currentTimeMillis());
        
        return info;
    }
}
