package cl.duoc.rabbitmqadmin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * DTO para solicitudes de creación de colas
 */
public class QueueRequest {
    
    @NotBlank(message = "El nombre de la cola no puede estar vacío")
    @Pattern(regexp = "^[a-zA-Z0-9._-]+$", 
             message = "El nombre de la cola solo puede contener letras, números, puntos, guiones y guiones bajos")
    private String name;
    
    private boolean durable = true;
    private boolean exclusive = false;
    private boolean autoDelete = false;
    
    // Configuración opcional de DLQ
    private String deadLetterExchange;
    private String deadLetterRoutingKey;
    
    // Constructores
    public QueueRequest() {}
    
    public QueueRequest(String name) {
        this.name = name;
    }
    
    public QueueRequest(String name, boolean durable) {
        this.name = name;
        this.durable = durable;
    }
    
    // Getters y Setters
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public boolean isDurable() {
        return durable;
    }
    
    public void setDurable(boolean durable) {
        this.durable = durable;
    }
    
    public boolean isExclusive() {
        return exclusive;
    }
    
    public void setExclusive(boolean exclusive) {
        this.exclusive = exclusive;
    }
    
    public boolean isAutoDelete() {
        return autoDelete;
    }
    
    public void setAutoDelete(boolean autoDelete) {
        this.autoDelete = autoDelete;
    }
    
    public String getDeadLetterExchange() {
        return deadLetterExchange;
    }
    
    public void setDeadLetterExchange(String deadLetterExchange) {
        this.deadLetterExchange = deadLetterExchange;
    }
    
    public String getDeadLetterRoutingKey() {
        return deadLetterRoutingKey;
    }
    
    public void setDeadLetterRoutingKey(String deadLetterRoutingKey) {
        this.deadLetterRoutingKey = deadLetterRoutingKey;
    }
    
    @Override
    public String toString() {
        return "QueueRequest{" +
                "name='" + name + '\'' +
                ", durable=" + durable +
                ", exclusive=" + exclusive +
                ", autoDelete=" + autoDelete +
                ", deadLetterExchange='" + deadLetterExchange + '\'' +
                ", deadLetterRoutingKey='" + deadLetterRoutingKey + '\'' +
                '}';
    }
}
