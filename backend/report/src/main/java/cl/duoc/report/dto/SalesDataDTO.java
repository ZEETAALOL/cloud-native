package cl.duoc.report.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SalesDataDTO {
    private List<String> labels; // Horas del día
    private List<Double> data;   // Ventas por hora
    private Double totalSales;
    private Integer totalOrders;
}
