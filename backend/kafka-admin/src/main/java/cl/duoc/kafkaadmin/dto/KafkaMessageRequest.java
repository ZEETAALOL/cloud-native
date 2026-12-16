package cl.duoc.kafkaadmin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KafkaMessageRequest {
    
    @NotBlank(message = "El topic es obligatorio")
    private String topic;
    
    private String key;
    
    @NotNull(message = "El mensaje es obligatorio")
    private Object message;
    
    private Integer partition;
}
