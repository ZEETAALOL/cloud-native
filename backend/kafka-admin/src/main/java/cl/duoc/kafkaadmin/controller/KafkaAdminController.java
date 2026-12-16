package cl.duoc.kafkaadmin.controller;

import cl.duoc.kafkaadmin.dto.EventoConsumidoDTO;
import cl.duoc.kafkaadmin.service.EventoStorageService;
import cl.duoc.kafkaadmin.service.KafkaAdminService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.TopicDescription;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/kafka/admin")
@RequiredArgsConstructor
public class KafkaAdminController {

    private final KafkaAdminService adminService;
    private final EventoStorageService eventoStorage;

    @GetMapping("/topics")
    public ResponseEntity<List<String>> listTopics() {
        log.info("REST: Listando todos los topics");
        List<String> topics = adminService.listTopics();
        return ResponseEntity.ok(topics);
    }

    @GetMapping("/topics/{topicName}")
    public ResponseEntity<TopicDescription> getTopicInfo(@PathVariable String topicName) {
        log.info("REST: Obteniendo información del topic: {}", topicName);
        TopicDescription description = adminService.getTopicInfo(topicName);
        if (description != null) {
            return ResponseEntity.ok(description);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/topics/describe")
    public ResponseEntity<Map<String, TopicDescription>> describeTopics(
            @RequestBody List<String> topicNames
    ) {
        log.info("REST: Describiendo topics: {}", topicNames);
        Map<String, TopicDescription> descriptions = adminService.describeTopics(topicNames);
        return ResponseEntity.ok(descriptions);
    }

    @GetMapping("/eventos")
    public ResponseEntity<List<EventoConsumidoDTO>> getEventos(
            @RequestParam(defaultValue = "50") int limit
    ) {
        log.info("REST: Obteniendo últimos {} eventos", limit);
        List<EventoConsumidoDTO> eventos = eventoStorage.obtenerEventos(limit);
        return ResponseEntity.ok(eventos);
    }

    @GetMapping("/eventos/{topic}")
    public ResponseEntity<List<EventoConsumidoDTO>> getEventosPorTopic(
            @PathVariable String topic,
            @RequestParam(defaultValue = "50") int limit
    ) {
        log.info("REST: Obteniendo eventos del topic: {}", topic);
        List<EventoConsumidoDTO> eventos = eventoStorage.obtenerEventosPorTopic(topic, limit);
        return ResponseEntity.ok(eventos);
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        log.info("REST: Obteniendo estadísticas");
        return ResponseEntity.ok(Map.of(
                "totalEventos", eventoStorage.getTotalEventos(),
                "topics", adminService.listTopics().size()
        ));
    }
}
