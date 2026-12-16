package cl.duoc.kafkaadmin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KafkaMessageResponse {
    
    private String topic;
    private Integer partition;
    private Long offset;
    private String key;
    private String status;
    private String message;
    private LocalDateTime timestamp;
}
