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
public class EventoConsumidoDTO {
    private String topic;
    private int partition;
    private long offset;
    private String key;
    private String tipoEvento;
    private Object data;
    private LocalDateTime timestamp;
    private String estado; // PROCESADO, ERROR
}
