package cl.duoc.rabbitmqadmin.controller;

import cl.duoc.rabbitmqadmin.dto.*;
import cl.duoc.rabbitmqadmin.service.RabbitAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * REST Controller para administración de RabbitMQ
 * 
 * Endpoints disponibles:
 * - POST   /api/admin/rabbitmq/queues        - Crear cola
 * - DELETE /api/admin/rabbitmq/queues/{name} - Eliminar cola
 * - POST   /api/admin/rabbitmq/queues/{name}/purge - Purgar cola
 * - POST   /api/admin/rabbitmq/exchanges     - Crear exchange
 * - DELETE /api/admin/rabbitmq/exchanges/{name} - Eliminar exchange
 * - POST   /api/admin/rabbitmq/bindings      - Crear binding
 * - DELETE /api/admin/rabbitmq/bindings      - Eliminar binding
 * - GET    /api/admin/rabbitmq/info          - Información del servicio
 * 
 * @author Equipo Pedidos360
 */
@RestController
@RequestMapping("/api/admin/rabbitmq")
@Tag(name = "RabbitMQ Admin", description = "APIs para administrar colas, exchanges y bindings de RabbitMQ")
public class RabbitAdminController {
    
    private static final Logger logger = LoggerFactory.getLogger(RabbitAdminController.class);
    
    @Autowired
    private RabbitAdminService rabbitAdminService;
    
    // ==================== ENDPOINTS DE COLAS ====================
    
    @PostMapping("/queues")
    @Operation(summary = "Crear cola", description = "Crea una nueva cola en RabbitMQ con la configuración especificada")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Cola creada exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Parámetros inválidos"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<ApiResponse<String>> createQueue(
            @Valid @RequestBody QueueRequest request,
            BindingResult bindingResult) {
        
        logger.info("📥 POST /api/admin/rabbitmq/queues - Request: {}", request);
        
        try {
            // Validar errores de binding
            if (bindingResult.hasErrors()) {
                String errors = bindingResult.getAllErrors().stream()
                    .map(error -> error.getDefaultMessage())
                    .collect(Collectors.joining(", "));
                
                logger.warn("❌ Validación fallida: {}", errors);
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Errores de validación: " + errors));
            }
            
            // Crear la cola
            rabbitAdminService.createQueue(request);
            
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                    "Cola '" + request.getName() + "' creada exitosamente",
                    request.getName()
                ));
                
        } catch (IllegalArgumentException e) {
            logger.error("❌ Error de validación: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
                
        } catch (Exception e) {
            logger.error("❌ Error al crear cola", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Error al crear cola: " + e.getMessage()));
        }
    }
    
    @DeleteMapping("/queues/{name}")
    @Operation(summary = "Eliminar cola", description = "Elimina una cola existente de RabbitMQ")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Cola eliminada exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Cola no encontrada"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<ApiResponse<Boolean>> deleteQueue(
            @Parameter(description = "Nombre de la cola a eliminar", required = true)
            @PathVariable String name) {
        
        logger.info("🗑️  DELETE /api/admin/rabbitmq/queues/{} ", name);
        
        try {
            boolean deleted = rabbitAdminService.deleteQueue(name);
            
            if (deleted) {
                return ResponseEntity.ok(
                    ApiResponse.success("Cola '" + name + "' eliminada exitosamente", true)
                );
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("La cola '" + name + "' no existe"));
            }
            
        } catch (IllegalArgumentException e) {
            logger.error("❌ Error de validación: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
                
        } catch (Exception e) {
            logger.error("❌ Error al eliminar cola", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Error al eliminar cola: " + e.getMessage()));
        }
    }
    
    @PostMapping("/queues/{name}/purge")
    @Operation(summary = "Purgar cola", description = "Elimina todos los mensajes de una cola sin eliminar la cola")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Cola purgada exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<ApiResponse<String>> purgeQueue(
            @Parameter(description = "Nombre de la cola a purgar", required = true)
            @PathVariable String name) {
        
        logger.info("🧹 POST /api/admin/rabbitmq/queues/{}/purge", name);
        
        try {
            rabbitAdminService.purgeQueue(name);
            
            return ResponseEntity.ok(
                ApiResponse.success("Cola '" + name + "' purgada exitosamente", name)
            );
            
        } catch (Exception e) {
            logger.error("❌ Error al purgar cola", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Error al purgar cola: " + e.getMessage()));
        }
    }
    
    @GetMapping("/queues/{name}")
    @Operation(summary = "Consultar cola", description = "Obtiene información de una cola")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Información obtenida"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Cola no encontrada")
    })
    public ResponseEntity<ApiResponse<Properties>> getQueue(
            @Parameter(description = "Nombre de la cola", required = true)
            @PathVariable String name) {
        
        logger.info("🔍 GET /api/admin/rabbitmq/queues/{}", name);
        
        try {
            Properties props = rabbitAdminService.getQueueProperties(name);
            
            if (props != null) {
                return ResponseEntity.ok(
                    ApiResponse.success("Información de cola '" + name + "'", props)
                );
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("La cola '" + name + "' no existe o no se pudo consultar"));
            }
            
        } catch (Exception e) {
            logger.error("❌ Error al consultar cola", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Error al consultar cola: " + e.getMessage()));
        }
    }
    
    // ==================== ENDPOINTS DE EXCHANGES ====================
    
    @PostMapping("/exchanges")
    @Operation(summary = "Crear exchange", description = "Crea un nuevo exchange en RabbitMQ")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Exchange creado exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Parámetros inválidos"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<ApiResponse<String>> createExchange(
            @Valid @RequestBody ExchangeRequest request,
            BindingResult bindingResult) {
        
        logger.info("📤 POST /api/admin/rabbitmq/exchanges - Request: {}", request);
        
        try {
            // Validar errores de binding
            if (bindingResult.hasErrors()) {
                String errors = bindingResult.getAllErrors().stream()
                    .map(error -> error.getDefaultMessage())
                    .collect(Collectors.joining(", "));
                
                logger.warn("❌ Validación fallida: {}", errors);
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Errores de validación: " + errors));
            }
            
            // Crear el exchange
            rabbitAdminService.createExchange(request);
            
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                    "Exchange '" + request.getName() + "' (tipo: " + request.getType() + ") creado exitosamente",
                    request.getName()
                ));
                
        } catch (IllegalArgumentException e) {
            logger.error("❌ Error de validación: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
                
        } catch (Exception e) {
            logger.error("❌ Error al crear exchange", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Error al crear exchange: " + e.getMessage()));
        }
    }
    
    @DeleteMapping("/exchanges/{name}")
    @Operation(summary = "Eliminar exchange", description = "Elimina un exchange existente de RabbitMQ")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Exchange eliminado exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Parámetros inválidos"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<ApiResponse<Boolean>> deleteExchange(
            @Parameter(description = "Nombre del exchange a eliminar", required = true)
            @PathVariable String name) {
        
        logger.info("🗑️  DELETE /api/admin/rabbitmq/exchanges/{}", name);
        
        try {
            boolean deleted = rabbitAdminService.deleteExchange(name);
            
            return ResponseEntity.ok(
                ApiResponse.success("Exchange '" + name + "' eliminado exitosamente", deleted)
            );
            
        } catch (IllegalArgumentException e) {
            logger.error("❌ Error de validación: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
                
        } catch (Exception e) {
            logger.error("❌ Error al eliminar exchange", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Error al eliminar exchange: " + e.getMessage()));
        }
    }
    
    // ==================== ENDPOINTS DE BINDINGS ====================
    
    @PostMapping("/bindings")
    @Operation(summary = "Crear binding", description = "Crea un binding entre una cola y un exchange")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Binding creado exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Parámetros inválidos"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<ApiResponse<String>> createBinding(
            @Valid @RequestBody BindingRequest request,
            BindingResult bindingResult) {
        
        logger.info("🔗 POST /api/admin/rabbitmq/bindings - Request: {}", request);
        
        try {
            // Validar errores de binding
            if (bindingResult.hasErrors()) {
                String errors = bindingResult.getAllErrors().stream()
                    .map(error -> error.getDefaultMessage())
                    .collect(Collectors.joining(", "));
                
                logger.warn("❌ Validación fallida: {}", errors);
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Errores de validación: " + errors));
            }
            
            // Crear el binding
            rabbitAdminService.createBinding(request);
            
            String message = String.format(
                "Binding creado: cola='%s' -> exchange='%s' con routingKey='%s'",
                request.getQueueName(),
                request.getExchangeName(),
                request.getRoutingKey()
            );
            
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(message));
                
        } catch (IllegalArgumentException e) {
            logger.error("❌ Error de validación: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
                
        } catch (Exception e) {
            logger.error("❌ Error al crear binding", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Error al crear binding: " + e.getMessage()));
        }
    }
    
    @DeleteMapping("/bindings")
    @Operation(summary = "Eliminar binding", description = "Elimina un binding entre una cola y un exchange")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Binding eliminado exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Parámetros inválidos"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<ApiResponse<String>> deleteBinding(
            @Valid @RequestBody BindingRequest request,
            BindingResult bindingResult) {
        
        logger.info("🗑️  DELETE /api/admin/rabbitmq/bindings - Request: {}", request);
        
        try {
            // Validar errores de binding
            if (bindingResult.hasErrors()) {
                String errors = bindingResult.getAllErrors().stream()
                    .map(error -> error.getDefaultMessage())
                    .collect(Collectors.joining(", "));
                
                logger.warn("❌ Validación fallida: {}", errors);
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Errores de validación: " + errors));
            }
            
            // Eliminar el binding
            rabbitAdminService.deleteBinding(request);
            
            String message = String.format(
                "Binding eliminado: cola='%s' -> exchange='%s' con routingKey='%s'",
                request.getQueueName(),
                request.getExchangeName(),
                request.getRoutingKey()
            );
            
            return ResponseEntity.ok(ApiResponse.success(message));
                
        } catch (IllegalArgumentException e) {
            logger.error("❌ Error de validación: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
                
        } catch (Exception e) {
            logger.error("❌ Error al eliminar binding", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Error al eliminar binding: " + e.getMessage()));
        }
    }
    
    // ==================== ENDPOINTS DE INFORMACIÓN ====================
    
    @GetMapping("/info")
    @Operation(summary = "Información del servicio", description = "Obtiene información básica del servicio de administración")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Información obtenida exitosamente")
    })
    public ResponseEntity<ApiResponse<Map<String, Object>>> getInfo() {
        logger.info("ℹ️  GET /api/admin/rabbitmq/info");
        
        Map<String, Object> info = rabbitAdminService.getAdminInfo();
        
        return ResponseEntity.ok(
            ApiResponse.success("Información del servicio", info)
        );
    }
    
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Verifica el estado del servicio")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Servicio saludable")
    })
    public ResponseEntity<ApiResponse<String>> healthCheck() {
        return ResponseEntity.ok(
            ApiResponse.success("RabbitMQ Admin Service is running", "OK")
        );
    }
}
