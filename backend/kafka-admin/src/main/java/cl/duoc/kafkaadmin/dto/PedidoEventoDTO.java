package cl.duoc.kafkaadmin.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PedidoEventoDTO {
    
    @NotBlank(message = "El ID del pedido es obligatorio")
    private String pedidoId;
    
    @NotBlank(message = "El tipo de evento es obligatorio")
    private String tipoEvento; // CREADO, ACTUALIZADO, CANCELADO, COMPLETADO
    
    @NotNull(message = "El monto es obligatorio")
    @Positive(message = "El monto debe ser positivo")
    private Double monto;
    
    @NotBlank(message = "El cliente es obligatorio")
    private String clienteId;
    
    private String estado; // PENDIENTE, PROCESANDO, COMPLETADO, CANCELADO
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;
    
    private String detalles;
}
