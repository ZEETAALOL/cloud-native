package cl.duoc.rabbitmqadmin.config;

import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de RabbitMQ para el microservicio administrador
 */
@Configuration
public class RabbitMQConfiguration {
    
    /**
     * Bean de RabbitAdmin para administrar la infraestructura de RabbitMQ
     * 
     * @param connectionFactory Factory de conexiones autoconfigurable por Spring Boot
     * @return Instancia de RabbitAdmin
     */
    @Bean
    public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
        return new RabbitAdmin(connectionFactory);
    }
    
    /**
     * Bean de RabbitTemplate para enviar mensajes (opcional, pero útil)
     * 
     * @param connectionFactory Factory de conexiones autoconfigurable por Spring Boot
     * @return Instancia de RabbitTemplate
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        return new RabbitTemplate(connectionFactory);
    }
}
