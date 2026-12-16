package cl.duoc.kafkaadmin.service;

import cl.duoc.kafkaadmin.dto.EventoConsumidoDTO;
import cl.duoc.kafkaadmin.dto.PedidoEventoDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaConsumerService {

    private final EventoStorageService eventoStorage;

    @KafkaListener(
            topics = "pedidos.eventos",
            groupId = "kafka-admin-eventos-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumePedidoEvento(
            @Payload PedidoEventoDTO evento,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset,
            @Header(KafkaHeaders.RECEIVED_KEY) String key,
            Acknowledgment acknowledgment
    ) {
        try {
            log.info("Consumiendo evento de pedido - Topic: {}, Partition: {}, Offset: {}, Key: {}",
                    topic, partition, offset, key);
            log.info("Evento: {} - {} - Estado: {}", 
                    evento.getPedidoId(), evento.getTipoEvento(), evento.getEstado());

            // Procesar el evento según el tipo
            procesarEvento(evento);

            // Guardar evento en storage
            eventoStorage.agregarEvento(EventoConsumidoDTO.builder()
                    .topic(topic)
                    .partition(partition)
                    .offset(offset)
                    .key(key)
                    .tipoEvento(evento.getTipoEvento())
                    .data(evento)
                    .estado("PROCESADO")
                    .build());

            // Acknowledge manual del mensaje
            if (acknowledgment != null) {
                acknowledgment.acknowledge();
            }

            log.info("Evento procesado exitosamente: {}", evento.getPedidoId());

        } catch (Exception e) {
            log.error("Error procesando evento de pedido: {}", e.getMessage(), e);
            
            // Guardar evento con error
            eventoStorage.agregarEvento(EventoConsumidoDTO.builder()
                    .topic(topic)
                    .partition(partition)
                    .offset(offset)
                    .key(key)
                    .tipoEvento("ERROR")
                    .data(e.getMessage())
                    .estado("ERROR")
                    .build());
            
            // En caso de error, no hacer acknowledge para reintentar
            throw e;
        }
    }

    @KafkaListener(
            topics = "pedidos.analytics",
            groupId = "kafka-admin-analytics-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeAnalyticsData(
            @Payload Object data,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset,
            @Header(KafkaHeaders.RECEIVED_KEY) String key,
            Acknowledgment acknowledgment
    ) {
        try {
            log.info("Consumiendo datos de analytics - Topic: {}, Partition: {}, Offset: {}, Key: {}",
                    topic, partition, offset, key);
            log.info("Datos: {}", data);

            // Procesar los datos de analytics
            procesarAnalytics(data);

            // Guardar evento en storage
            eventoStorage.agregarEvento(EventoConsumidoDTO.builder()
                    .topic(topic)
                    .partition(partition)
                    .offset(offset)
                    .key(key)
                    .tipoEvento("ANALYTICS")
                    .data(data)
                    .estado("PROCESADO")
                    .build());

            // Acknowledge manual
            if (acknowledgment != null) {
                acknowledgment.acknowledge();
            }

            log.info("Datos de analytics procesados exitosamente");

        } catch (Exception e) {
            log.error("Error procesando datos de analytics: {}", e.getMessage(), e);
            
            eventoStorage.agregarEvento(EventoConsumidoDTO.builder()
                    .topic(topic)
                    .partition(partition)
                    .offset(offset)
                    .key(key)
                    .tipoEvento("ERROR")
                    .data(e.getMessage())
                    .estado("ERROR")
                    .build());
            
            throw e;
        }
    }

    @KafkaListener(
            topics = "pedidos.dlq",
            groupId = "kafka-admin-dlq-group"
    )
    public void consumeDeadLetterQueue(
            @Payload Object message,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset,
            Acknowledgment acknowledgment
    ) {
        log.error("Mensaje en Dead Letter Queue - Topic: {}, Partition: {}, Offset: {}",
                topic, partition, offset);
        log.error("Mensaje fallido: {}", message);

        // Guardar en storage
        eventoStorage.agregarEvento(EventoConsumidoDTO.builder()
                .topic(topic)
                .partition(partition)
                .offset(offset)
                .key("DLQ")
                .tipoEvento("DEAD_LETTER")
                .data(message)
                .estado("FALLIDO")
                .build());

        // Aquí se podría enviar notificación, guardar en BD, etc.

        if (acknowledgment != null) {
            acknowledgment.acknowledge();
        }
    }

    private void procesarEvento(PedidoEventoDTO evento) {
        // Lógica de procesamiento según el tipo de evento
        switch (evento.getTipoEvento()) {
            case "CREADO":
                log.info("Procesando pedido creado: {}", evento.getPedidoId());
                // Lógica para pedido creado
                break;
            case "ACTUALIZADO":
                log.info("Procesando pedido actualizado: {}", evento.getPedidoId());
                // Lógica para pedido actualizado
                break;
            case "CANCELADO":
                log.info("Procesando pedido cancelado: {}", evento.getPedidoId());
                // Lógica para pedido cancelado
                break;
            case "COMPLETADO":
                log.info("Procesando pedido completado: {}", evento.getPedidoId());
                // Lógica para pedido completado
                break;
            default:
                log.warn("Tipo de evento desconocido: {}", evento.getTipoEvento());
        }
    }

    private void procesarAnalytics(Object data) {
        // Lógica de procesamiento de analytics
        log.info("Procesando datos de analytics");
        // Aquí se podrían hacer cálculos, guardar en BD, generar reportes, etc.
    }
}
