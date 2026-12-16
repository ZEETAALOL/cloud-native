package cl.duoc.rabbitmqadmin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * DTO para solicitudes de creación de exchanges
 */
public class ExchangeRequest {
    
    @NotBlank(message = "El nombre del exchange no puede estar vacío")
    @Pattern(regexp = "^[a-zA-Z0-9._-]+$", 
             message = "El nombre del exchange solo puede contener letras, números, puntos, guiones y guiones bajos")
    private String name;
    
    @NotBlank(message = "El tipo de exchange es obligatorio")
    @Pattern(regexp = "^(direct|topic|fanout|headers)$", 
             message = "El tipo debe ser: direct, topic, fanout o headers")
    private String type = "direct";
    
    private boolean durable = true;
    private boolean autoDelete = false;
    
    // Constructores
    public ExchangeRequest() {}
    
    public ExchangeRequest(String name, String type) {
        this.name = name;
        this.type = type;
    }
    
    public ExchangeRequest(String name, String type, boolean durable) {
        this.name = name;
        this.type = type;
        this.durable = durable;
    }
    
    // Getters y Setters
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public boolean isDurable() {
        return durable;
    }
    
    public void setDurable(boolean durable) {
        this.durable = durable;
    }
    
    public boolean isAutoDelete() {
        return autoDelete;
    }
    
    public void setAutoDelete(boolean autoDelete) {
        this.autoDelete = autoDelete;
    }
    
    @Override
    public String toString() {
        return "ExchangeRequest{" +
                "name='" + name + '\'' +
                ", type='" + type + '\'' +
                ", durable=" + durable +
                ", autoDelete=" + autoDelete +
                '}';
    }
}
