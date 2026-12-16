package cl.duoc.kafkaadmin.service;

import cl.duoc.kafkaadmin.dto.KafkaMessageRequest;
import cl.duoc.kafkaadmin.dto.KafkaMessageResponse;
import cl.duoc.kafkaadmin.dto.PedidoEventoDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaProducerService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public CompletableFuture<KafkaMessageResponse> sendMessage(KafkaMessageRequest request) {
        log.info("Enviando mensaje al topic: {}, key: {}", request.getTopic(), request.getKey());

        CompletableFuture<SendResult<String, Object>> future;

        if (request.getPartition() != null) {
            future = kafkaTemplate.send(
                    request.getTopic(),
                    request.getPartition(),
                    request.getKey(),
                    request.getMessage()
            );
        } else {
            future = kafkaTemplate.send(
                    request.getTopic(),
                    request.getKey(),
                    request.getMessage()
            );
        }

        return future.handle((result, ex) -> {
            if (ex != null) {
                log.error("Error enviando mensaje al topic {}: {}", request.getTopic(), ex.getMessage());
                return KafkaMessageResponse.builder()
                        .topic(request.getTopic())
                        .key(request.getKey())
                        .status("ERROR")
                        .message("Error al enviar mensaje: " + ex.getMessage())
                        .timestamp(LocalDateTime.now())
                        .build();
            }

            var metadata = result.getRecordMetadata();
            log.info("Mensaje enviado exitosamente - Topic: {}, Partition: {}, Offset: {}",
                    metadata.topic(), metadata.partition(), metadata.offset());

            return KafkaMessageResponse.builder()
                    .topic(metadata.topic())
                    .partition(metadata.partition())
                    .offset(metadata.offset())
                    .key(request.getKey())
                    .status("SUCCESS")
                    .message("Mensaje enviado correctamente")
                    .timestamp(LocalDateTime.now())
                    .build();
        });
    }

    public CompletableFuture<KafkaMessageResponse> sendPedidoEvento(PedidoEventoDTO evento) {
        log.info("Enviando evento de pedido: {} - {}", evento.getPedidoId(), evento.getTipoEvento());

        if (evento.getTimestamp() == null) {
            evento.setTimestamp(LocalDateTime.now());
        }

        KafkaMessageRequest request = KafkaMessageRequest.builder()
                .topic("pedidos.eventos")
                .key(evento.getPedidoId())
                .message(evento)
                .build();

        return sendMessage(request);
    }

    public CompletableFuture<KafkaMessageResponse> sendAnalyticsData(Object data, String key) {
        log.info("Enviando datos de analytics con key: {}", key);

        KafkaMessageRequest request = KafkaMessageRequest.builder()
                .topic("pedidos.analytics")
                .key(key)
                .message(data)
                .build();

        return sendMessage(request);
    }
}
