package cl.duoc.report.controller;

import cl.duoc.report.dto.*;
import cl.duoc.report.service.AnalyticsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportController {
    
    private static final Logger logger = LoggerFactory.getLogger(ReportController.class);
    private final AnalyticsService analyticsService;
    
    public ReportController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }
    
    @GetMapping("/sales")
    public ResponseEntity<SalesDataDTO> getSalesData() {
        try {
            logger.info("📊 Consultando datos de ventas");
            SalesDataDTO sales = analyticsService.getSalesData();
            return ResponseEntity.ok(sales);
        } catch (Exception e) {
            logger.error("Error obteniendo datos de ventas: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/leadtime")
    public ResponseEntity<LeadTimeDataDTO> getLeadTimeData() {
        try {
            logger.info("⏱️ Consultando lead time");
            LeadTimeDataDTO leadTime = analyticsService.getLeadTimeData();
            return ResponseEntity.ok(leadTime);
        } catch (Exception e) {
            logger.error("Error obteniendo lead time: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/top-products")
    public ResponseEntity<List<TopProductDTO>> getTopProducts(
            @RequestParam(defaultValue = "10") int limit) {
        try {
            logger.info("🏆 Consultando top {} productos", limit);
            List<TopProductDTO> topProducts = analyticsService.getTopProducts(limit);
            return ResponseEntity.ok(topProducts);
        } catch (Exception e) {
            logger.error("Error obteniendo top productos: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/active-status")
    public ResponseEntity<ActiveStatusDTO> getActiveStatus() {
        try {
            logger.info("📈 Consultando estados activos");
            ActiveStatusDTO activeStatus = analyticsService.getActiveStatus();
            return ResponseEntity.ok(activeStatus);
        } catch (Exception e) {
            logger.error("Error obteniendo estados activos: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        int eventCount = analyticsService.getTotalEventsCount();
        return ResponseEntity.ok("Report Service OK - Eventos procesados: " + eventCount);
    }
}
