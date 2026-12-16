package cl.duoc.rabbitmqadmin.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO para solicitudes de creación de bindings
 */
public class BindingRequest {
    
    @NotBlank(message = "El nombre de la cola es obligatorio")
    private String queueName;
    
    @NotBlank(message = "El nombre del exchange es obligatorio")
    private String exchangeName;
    
    @NotBlank(message = "La routing key es obligatoria")
    private String routingKey;
    
    // Constructores
    public BindingRequest() {}
    
    public BindingRequest(String queueName, String exchangeName, String routingKey) {
        this.queueName = queueName;
        this.exchangeName = exchangeName;
        this.routingKey = routingKey;
    }
    
    // Getters y Setters
    public String getQueueName() {
        return queueName;
    }
    
    public void setQueueName(String queueName) {
        this.queueName = queueName;
    }
    
    public String getExchangeName() {
        return exchangeName;
    }
    
    public void setExchangeName(String exchangeName) {
        this.exchangeName = exchangeName;
    }
    
    public String getRoutingKey() {
        return routingKey;
    }
    
    public void setRoutingKey(String routingKey) {
        this.routingKey = routingKey;
    }
    
    @Override
    public String toString() {
        return "BindingRequest{" +
                "queueName='" + queueName + '\'' +
                ", exchangeName='" + exchangeName + '\'' +
                ", routingKey='" + routingKey + '\'' +
                '}';
    }
}
