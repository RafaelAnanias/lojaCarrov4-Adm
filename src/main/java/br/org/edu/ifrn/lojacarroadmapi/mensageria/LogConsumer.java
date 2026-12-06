package br.org.edu.ifrn.lojacarroadmapi.mensageria;

import br.org.edu.ifrn.lojacarroadmapi.models.LogAuditoria;
import br.org.edu.ifrn.lojacarroadmapi.repositories.LogAuditoriaRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.rabbitmq.client.*;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@Component
public class LogConsumer {

    private static final String QUEUE_NAME = "fila_logs";
    private final LogAuditoriaRepository repository;
    private final ObjectMapper objectMapper;

    @Value("${spring.rabbitmq.host:localhost}")
    private String rabbitHost;

    @Value("${spring.rabbitmq.port:5672}")
    private int rabbitPort;

    @Value("${spring.rabbitmq.username:aluno}")
    private String rabbitUser;

    @Value("${spring.rabbitmq.password:12345}")
    private String rabbitPass;

    public LogConsumer(LogAuditoriaRepository repository) {
        this.repository = repository;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    @PostConstruct
    public void iniciarConsumidor() {
        Thread thread = new Thread(() -> {
            try {
                ConnectionFactory factory = new ConnectionFactory();
                factory.setHost(rabbitHost);
                factory.setPort(rabbitPort);
                factory.setUsername(rabbitUser);
                factory.setPassword(rabbitPass);

                Connection connection = factory.newConnection();
                Channel channel = connection.createChannel();
                channel.queueDeclare(QUEUE_NAME, true, false, false, null);

                DeliverCallback deliverCallback = (consumerTag, delivery) -> {
                    long deliveryTag = delivery.getEnvelope().getDeliveryTag();
                    String json = new String(delivery.getBody(), StandardCharsets.UTF_8);
                    try {
                        LogAuditoria log = objectMapper.readValue(json, LogAuditoria.class);
                        if (log.getDataHora() == null) {
                            log.setDataHora(LocalDateTime.now());
                        }
                        repository.save(log);
                        // Confirma o recebimento apenas após salvar no banco
                        channel.basicAck(deliveryTag, false);
                        System.out.println("LOG SALVO: " + log.getAcao() + " - " + log.getAfetado());
                    } catch (Exception e) {
                        System.out.println("Erro ao processar log: " + e.getMessage());
                        // Reenfileira em caso de falha na gravação
                        channel.basicNack(deliveryTag, false, true);
                    }
                };

                // autoAck = false (ACK manual)
                channel.basicConsume(QUEUE_NAME, false, deliverCallback, consumerTag -> {});
                System.out.println("Aguardando mensagens na fila: " + QUEUE_NAME + " em " + rabbitHost);
            } catch (Exception e) {
                System.out.println("Erro ao conectar no RabbitMQ (LogConsumer): " + e.getMessage());
            }
        });
        thread.setDaemon(true);
        thread.start();
    }
}