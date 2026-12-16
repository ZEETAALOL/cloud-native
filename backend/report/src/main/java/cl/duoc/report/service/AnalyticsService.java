package cl.duoc.report.service;

import cl.duoc.report.dto.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {
    
    private static final Logger logger = LoggerFactory.getLogger(AnalyticsService.class);
    
    // Almacenamiento en memoria de eventos
    private final List<OrderEventDTO> orderEvents = Collections.synchronizedList(new ArrayList<>());
    private final Map<Long, LocalDateTime> orderCreationTimes = new ConcurrentHashMap<>();
    private final Map<Long, LocalDateTime> orderCompletionTimes = new ConcurrentHashMap<>();
    
    private static final int MAX_EVENTS = 1000; // Mantener últimos 1000 eventos
    
    public void processOrderEvent(OrderEventDTO event) {
        try {
            // Agregar evento a la lista
            synchronized (orderEvents) {
                orderEvents.add(event);
                
                // Limitar tamaño de la lista
                if (orderEvents.size() > MAX_EVENTS) {
                    orderEvents.remove(0);
                }
            }
            
            // Registrar tiempos para cálculo de lead time
            if ("ORDER_CREATED".equals(event.getEventType()) || "PENDING".equals(event.getStatus())) {
                orderCreationTimes.put(event.getOrderId(), LocalDateTime.now());
            } else if ("COMPLETED".equals(event.getStatus()) || "ORDER_COMPLETED".equals(event.getEventType())) {
                orderCompletionTimes.put(event.getOrderId(), LocalDateTime.now());
            }
            
            logger.debug("Evento procesado y almacenado: Order #{}", event.getOrderId());
            
        } catch (Exception e) {
            logger.error("Error procesando evento: {}", e.getMessage(), e);
        }
    }
    
    public SalesDataDTO getSalesData() {
        Map<Integer, Double> salesByHour = new HashMap<>();
        double totalSales = 0.0;
        int totalOrders = 0;
        
        synchronized (orderEvents) {
            for (OrderEventDTO event : orderEvents) {
                if (event.getTotalAmount() != null) {
                    // Extraer hora del timestamp
                    int hour = extractHour(event.getTimestamp());
                    salesByHour.merge(hour, event.getTotalAmount(), Double::sum);
                    totalSales += event.getTotalAmount();
                    totalOrders++;
                }
            }
        }
        
        // Crear labels y data para las últimas 24 horas
        List<String> labels = new ArrayList<>();
        List<Double> data = new ArrayList<>();
        
        LocalDateTime now = LocalDateTime.now();
        for (int i = 23; i >= 0; i--) {
            int hour = now.minusHours(i).getHour();
            labels.add(String.format("%02d:00", hour));
            data.add(salesByHour.getOrDefault(hour, 0.0));
        }
        
        return new SalesDataDTO(labels, data, totalSales, totalOrders);
    }
    
    public LeadTimeDataDTO getLeadTimeData() {
        List<Double> leadTimes = new ArrayList<>();
        
        for (Map.Entry<Long, LocalDateTime> entry : orderCompletionTimes.entrySet()) {
            Long orderId = entry.getKey();
            LocalDateTime completionTime = entry.getValue();
            LocalDateTime creationTime = orderCreationTimes.get(orderId);
            
            if (creationTime != null) {
                long minutes = ChronoUnit.MINUTES.between(creationTime, completionTime);
                if (minutes >= 0) {
                    leadTimes.add((double) minutes);
                }
            }
        }
        
        if (leadTimes.isEmpty()) {
            return new LeadTimeDataDTO(0.0, 0.0, 0.0, 0);
        }
        
        double avg = leadTimes.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        double min = leadTimes.stream().mapToDouble(Double::doubleValue).min().orElse(0.0);
        double max = leadTimes.stream().mapToDouble(Double::doubleValue).max().orElse(0.0);
        
        return new LeadTimeDataDTO(avg, min, max, leadTimes.size());
    }
    
    public List<TopProductDTO> getTopProducts(int limit) {
        Map<String, TopProductDTO> productMap = new HashMap<>();
        
        synchronized (orderEvents) {
            for (OrderEventDTO event : orderEvents) {
                if (event.getProductName() != null) {
                    productMap.computeIfAbsent(event.getProductName(), 
                        k -> new TopProductDTO(k, 0, 0.0));
                    
                    TopProductDTO product = productMap.get(event.getProductName());
                    product.setQuantity(product.getQuantity() + (event.getQuantity() != null ? event.getQuantity() : 1));
                    product.setRevenue(product.getRevenue() + (event.getTotalAmount() != null ? event.getTotalAmount() : 0.0));
                }
            }
        }
        
        return productMap.values().stream()
                .sorted(Comparator.comparingDouble(TopProductDTO::getRevenue).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }
    
    public ActiveStatusDTO getActiveStatus() {
        Map<String, Integer> statusCounts = new HashMap<>();
        
        synchronized (orderEvents) {
            for (OrderEventDTO event : orderEvents) {
                if (event.getStatus() != null && !"COMPLETED".equals(event.getStatus()) && !"CANCELLED".equals(event.getStatus())) {
                    statusCounts.merge(event.getStatus(), 1, Integer::sum);
                }
            }
        }
        
        int totalActive = statusCounts.values().stream().mapToInt(Integer::intValue).sum();
        
        return new ActiveStatusDTO(statusCounts, totalActive);
    }
    
    private int extractHour(String timestamp) {
        try {
            if (timestamp != null) {
                // Intentar parsear el timestamp ISO
                LocalDateTime dateTime = LocalDateTime.parse(timestamp, DateTimeFormatter.ISO_DATE_TIME);
                return dateTime.getHour();
            }
        } catch (Exception e) {
            logger.debug("No se pudo parsear timestamp: {}", timestamp);
        }
        // Si falla, retornar hora actual
        return LocalDateTime.now().getHour();
    }
    
    public int getTotalEventsCount() {
        synchronized (orderEvents) {
            return orderEvents.size();
        }
    }
}
