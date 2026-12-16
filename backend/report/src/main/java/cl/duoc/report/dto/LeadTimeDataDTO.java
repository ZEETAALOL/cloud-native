package cl.duoc.report.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeadTimeDataDTO {
    private Double averageLeadTimeMinutes;
    private Double minLeadTimeMinutes;
    private Double maxLeadTimeMinutes;
    private Integer completedOrders;
}
