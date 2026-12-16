package cl.duoc.kafkaadmin.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.DescribeTopicsResult;
import org.apache.kafka.clients.admin.ListTopicsResult;
import org.apache.kafka.clients.admin.TopicDescription;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaAdminService {

    private final KafkaAdmin kafkaAdmin;

    public List<String> listTopics() {
        try (AdminClient adminClient = AdminClient.create(kafkaAdmin.getConfigurationProperties())) {
            ListTopicsResult topics = adminClient.listTopics();
            return topics.names().get().stream().sorted().toList();
        } catch (InterruptedException | ExecutionException e) {
            log.error("Error listando topics: {}", e.getMessage(), e);
            Thread.currentThread().interrupt();
            return Collections.emptyList();
        }
    }

    public Map<String, TopicDescription> describeTopics(List<String> topicNames) {
        try (AdminClient adminClient = AdminClient.create(kafkaAdmin.getConfigurationProperties())) {
            DescribeTopicsResult result = adminClient.describeTopics(topicNames);
            return result.all().get();
        } catch (InterruptedException | ExecutionException e) {
            log.error("Error describiendo topics: {}", e.getMessage(), e);
            Thread.currentThread().interrupt();
            return Collections.emptyMap();
        }
    }

    public TopicDescription getTopicInfo(String topicName) {
        try (AdminClient adminClient = AdminClient.create(kafkaAdmin.getConfigurationProperties())) {
            DescribeTopicsResult result = adminClient.describeTopics(Collections.singletonList(topicName));
            return result.values().get(topicName).get();
        } catch (InterruptedException | ExecutionException e) {
            log.error("Error obteniendo información del topic {}: {}", topicName, e.getMessage(), e);
            Thread.currentThread().interrupt();
            return null;
        }
    }
}
