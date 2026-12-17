package br.com.maduviana.compensa.transferencias;

import br.com.maduviana.compensa.transferencias.mensageria.CicloFechado;
import br.com.maduviana.compensa.transferencias.mensageria.RabbitConfig;
import br.com.maduviana.compensa.transferencias.mensageria.TransferenciaCriada;
import br.com.maduviana.compensa.transferencias.transferencia.NovaTransferencia;
import br.com.maduviana.compensa.transferencias.transferencia.StatusTransferencia;
import br.com.maduviana.compensa.transferencias.transferencia.Transferencia;
import br.com.maduviana.compensa.transferencias.transferencia.TransferenciaRepository;
import br.com.maduviana.compensa.transferencias.transferencia.TransferenciaService;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.core.ParameterizedTypeReference;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static java.time.Duration.ofSeconds;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

// sobe postgres e rabbit de verdade no docker
@Testcontainers
@SpringBootTest
class FluxoTransferenciaIT {

    private static final String FILA_DE_TESTE = "teste.transferencia-criada";

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine");

    @Container
    @ServiceConnection
    static RabbitMQContainer rabbit = new RabbitMQContainer("rabbitmq:4-alpine");

    @Autowired
    private TransferenciaService service;
    @Autowired
    private TransferenciaRepository repository;
    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Test
    void devePublicarOEventoEDepoisMarcarComoCompensada() {
        Transferencia criada = service.criar(
                new NovaTransferencia("0101", "0202", new BigDecimal("99.90")));

        TransferenciaCriada evento = rabbitTemplate.receiveAndConvert(
                FILA_DE_TESTE, 10_000, new ParameterizedTypeReference<TransferenciaCriada>() { });
        assertThat(evento).isEqualTo(TransferenciaCriada.de(criada));

        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROTA_CICLO_FECHADO,
                new CicloFechado(UUID.randomUUID(), List.of(criada.getId())));

        await().atMost(ofSeconds(10)).untilAsserted(() ->
                assertThat(repository.findById(criada.getId()).orElseThrow().getStatus())
                        .isEqualTo(StatusTransferencia.COMPENSADA));
    }

    @TestConfiguration
    static class FilaDeTesteConfig {

        @Bean
        Queue filaDeTeste() {
            return new Queue(FILA_DE_TESTE);
        }

        @Bean
        Binding bindingDeTeste(Queue filaDeTeste, TopicExchange exchange) {
            return BindingBuilder.bind(filaDeTeste).to(exchange).with(RabbitConfig.ROTA_TRANSFERENCIA_CRIADA);
        }
    }
}
