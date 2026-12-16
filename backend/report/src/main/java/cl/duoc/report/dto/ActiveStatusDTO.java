package cl.duoc.report.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ActiveStatusDTO {
    private Map<String, Integer> statusCounts; // PENDING: 5, PROCESSING: 3, etc.
    private Integer totalActiveOrders;
}
