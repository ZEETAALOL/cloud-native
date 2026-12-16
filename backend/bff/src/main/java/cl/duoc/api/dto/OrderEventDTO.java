package cl.duoc.api.dto;

import java.time.LocalDateTime;

public class OrderEventDTO {
    private Long orderId;
    private String customerName;
    private String status;
    private Double totalAmount;
    private String productName;
    private Integer quantity;
    private String timestamp;
    private String eventType;

    public OrderEventDTO() {
        this.timestamp = LocalDateTime.now().toString();
    }

    public OrderEventDTO(Long orderId, String customerName, String status, Double totalAmount, 
                        String productName, Integer quantity, String eventType) {
        this.orderId = orderId;
        this.customerName = customerName;
        this.status = status;
        this.totalAmount = totalAmount;
        this.productName = productName;
        this.quantity = quantity;
        this.eventType = eventType;
        this.timestamp = LocalDateTime.now().toString();
    }

    // Getters and Setters
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
}
