package br.com.maduviana.compensa.compensacao;

import br.com.maduviana.compensa.compensacao.ciclo.CicloResposta;
import br.com.maduviana.compensa.compensacao.ciclo.CicloService;
import br.com.maduviana.compensa.compensacao.lancamento.LancamentoRepository;
import br.com.maduviana.compensa.compensacao.mensageria.RabbitConfig;
import br.com.maduviana.compensa.compensacao.mensageria.TransferenciaCriada;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.UUID;

import static java.time.Duration.ofSeconds;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

// sobe postgres e rabbit de verdade no docker
@Testcontainers
@SpringBootTest
class FluxoCompensacaoIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine");

    @Container
    @ServiceConnection
    static RabbitMQContainer rabbit = new RabbitMQContainer("rabbitmq:4-alpine");

    @Autowired
    private RabbitTemplate rabbitTemplate;
    @Autowired
    private LancamentoRepository lancamentoRepository;
    @Autowired
    private CicloService cicloService;

    @Test
    void mensagemRepetidaSoContaUmaVezNoCiclo() {
        TransferenciaCriada ida = evento("0101", "0202", "100.00");
        TransferenciaCriada volta = evento("0202", "0101", "40.00");
        publicar(ida);
        publicar(ida);
        publicar(volta);

        await().atMost(ofSeconds(10)).until(() -> lancamentoRepository.existsById(volta.id()));
        CicloResposta ciclo = cicloService.fechar();

        assertThat(ciclo.totalBruto()).isEqualByComparingTo("140.00");
        assertThat(ciclo.saldos()).extracting(CicloResposta.SaldoResposta::liquido)
                .usingElementComparator(BigDecimal::compareTo)
                .containsExactly(new BigDecimal("-60"), new BigDecimal("60"));
    }

    @Test
    void mensagemInvalidaVaiPraDlq() {
        publicar(evento("0101", "0101", "10.00"));

        assertThat(rabbitTemplate.receive(RabbitConfig.DLQ_TRANSFERENCIA_CRIADA, 15_000)).isNotNull();
    }

    private void publicar(TransferenciaCriada evento) {
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROTA_TRANSFERENCIA_CRIADA, evento);
    }

    private TransferenciaCriada evento(String origem, String destino, String valor) {
        return new TransferenciaCriada(UUID.randomUUID(), origem, destino, new BigDecimal(valor));
    }
}
