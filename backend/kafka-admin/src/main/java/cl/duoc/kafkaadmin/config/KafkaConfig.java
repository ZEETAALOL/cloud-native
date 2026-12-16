package cl.duoc.kafkaadmin.config;

import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Bean
    public KafkaAdmin kafkaAdmin() {
        Map<String, Object> configs = new HashMap<>();
        configs.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        return new KafkaAdmin(configs);
    }

    @Bean
    public NewTopic pedidosEventosTopic() {
        return TopicBuilder.name("pedidos.eventos")
                .partitions(3)
                .replicas(1)
                .config("retention.ms", "86400000") // 24 horas
                .build();
    }

    @Bean
    public NewTopic pedidosAnalyticsTopic() {
        return TopicBuilder.name("pedidos.analytics")
                .partitions(2)
                .replicas(1)
                .config("retention.ms", "604800000") // 7 días
                .build();
    }

    @Bean
    public NewTopic deadLetterTopic() {
        return TopicBuilder.name("pedidos.dlq")
                .partitions(1)
                .replicas(1)
                .config("retention.ms", "2592000000") // 30 días
                .build();
    }
}
