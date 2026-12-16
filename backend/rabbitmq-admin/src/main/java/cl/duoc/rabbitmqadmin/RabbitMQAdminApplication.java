package cl.duoc.rabbitmqadmin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Microservicio Administrador de RabbitMQ
 * 
 * Propósito: Gestión dinámica de infraestructura de mensajería
 * - Crear/eliminar colas
 * - Crear/eliminar exchanges
 * - Crear/eliminar bindings
 * - Consultar estado de componentes
 * 
 * @author Equipo Pedidos360
 * @version 1.0.0
 */
@SpringBootApplication
public class RabbitMQAdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(RabbitMQAdminApplication.class, args);
        System.out.println("\n" + "=".repeat(60));
        System.out.println("🐰 RabbitMQ Admin Service - INICIADO");
        System.out.println("=".repeat(60));
        System.out.println("📡 Puerto: 8087");
        System.out.println("📚 Swagger UI: http://localhost:8087/swagger-ui.html");
        System.out.println("📋 API Docs: http://localhost:8087/api-docs");
        System.out.println("=".repeat(60) + "\n");
    }
}
