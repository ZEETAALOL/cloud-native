package cl.duoc.kafkaadmin.controller;

import cl.duoc.kafkaadmin.dto.KafkaMessageRequest;
import cl.duoc.kafkaadmin.dto.KafkaMessageResponse;
import cl.duoc.kafkaadmin.dto.PedidoEventoDTO;
import cl.duoc.kafkaadmin.service.KafkaProducerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

@Slf4j
@RestController
@RequestMapping("/api/kafka/producer")
@RequiredArgsConstructor
public class KafkaProducerController {

    private final KafkaProducerService producerService;

    @PostMapping("/send")
    public CompletableFuture<ResponseEntity<KafkaMessageResponse>> sendMessage(
            @Valid @RequestBody KafkaMessageRequest request
    ) {
        log.info("REST: Enviando mensaje al topic: {}", request.getTopic());
        return producerService.sendMessage(request)
                .thenApply(ResponseEntity::ok);
    }

    @PostMapping("/pedido-evento")
    public CompletableFuture<ResponseEntity<KafkaMessageResponse>> sendPedidoEvento(
            @Valid @RequestBody PedidoEventoDTO evento
    ) {
        log.info("REST: Enviando evento de pedido: {}", evento.getPedidoId());
        return producerService.sendPedidoEvento(evento)
                .thenApply(ResponseEntity::ok);
    }

    @PostMapping("/analytics")
    public CompletableFuture<ResponseEntity<KafkaMessageResponse>> sendAnalytics(
            @RequestParam String key,
            @RequestBody Object data
    ) {
        log.info("REST: Enviando datos de analytics");
        return producerService.sendAnalyticsData(data, key)
                .thenApply(ResponseEntity::ok);
    }
}
