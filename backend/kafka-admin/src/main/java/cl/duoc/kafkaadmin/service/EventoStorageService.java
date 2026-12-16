package cl.duoc.kafkaadmin.service;

import cl.duoc.kafkaadmin.dto.EventoConsumidoDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;

@Slf4j
@Service
public class EventoStorageService {

    private static final int MAX_EVENTOS = 100;
    private final ConcurrentLinkedDeque<EventoConsumidoDTO> eventos = new ConcurrentLinkedDeque<>();

    public void agregarEvento(EventoConsumidoDTO evento) {
        evento.setTimestamp(LocalDateTime.now());
        eventos.addFirst(evento); // Agregar al inicio (más recientes primero)
        
        // Mantener solo los últimos MAX_EVENTOS
        while (eventos.size() > MAX_EVENTOS) {
            eventos.removeLast();
        }
        
        log.debug("Evento almacenado. Total eventos en memoria: {}", eventos.size());
    }

    public List<EventoConsumidoDTO> obtenerEventos(int limit) {
        List<EventoConsumidoDTO> resultado = new ArrayList<>();
        int count = 0;
        for (EventoConsumidoDTO evento : eventos) {
            if (count >= limit) break;
            resultado.add(evento);
            count++;
        }
        return resultado;
    }

    public List<EventoConsumidoDTO> obtenerEventosPorTopic(String topic, int limit) {
        List<EventoConsumidoDTO> resultado = new ArrayList<>();
        int count = 0;
        for (EventoConsumidoDTO evento : eventos) {
            if (count >= limit) break;
            if (evento.getTopic().equals(topic)) {
                resultado.add(evento);
                count++;
            }
        }
        return resultado;
    }

    public int getTotalEventos() {
        return eventos.size();
    }

    public void limpiar() {
        eventos.clear();
        log.info("Eventos limpiados");
    }
}
