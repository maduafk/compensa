package br.com.maduviana.compensa.compensacao.mensageria;

import br.com.maduviana.compensa.compensacao.ciclo.Ciclo;
import br.com.maduviana.compensa.compensacao.ciclo.CicloRepository;
import br.com.maduviana.compensa.compensacao.lancamento.LancamentoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

@Component
public class AvisoDeCicloFechado {

    private static final Logger log = LoggerFactory.getLogger(AvisoDeCicloFechado.class);
    private static final int ESPERA_CONFIRMACAO_SEGUNDOS = 5;

    private final CicloRepository cicloRepository;
    private final LancamentoRepository lancamentoRepository;
    private final RabbitTemplate rabbitTemplate;

    public AvisoDeCicloFechado(CicloRepository cicloRepository,
                               LancamentoRepository lancamentoRepository,
                               RabbitTemplate rabbitTemplate) {
        this.cicloRepository = cicloRepository;
        this.lancamentoRepository = lancamentoRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    // avisa a api de transferencias. se o rabbit estiver fora fica avisado = false e tenta depois
    @Scheduled(fixedDelayString = "${compensa.aviso.intervalo}")
    @Transactional
    public void avisarPendentes() {
        for (Ciclo ciclo : cicloRepository.buscarNaoAvisados()) {
            if (!enviar(ciclo)) {
                return;
            }
            ciclo.marcarComoAvisado();
        }
    }

    private boolean enviar(Ciclo ciclo) {
        CicloFechado evento = new CicloFechado(ciclo.getId(), lancamentoRepository.buscarIdsDoCiclo(ciclo.getId()));
        CorrelationData confirmacao = new CorrelationData(ciclo.getId().toString());

        try {
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROTA_CICLO_FECHADO, evento, confirmacao);
            return foiEntregue(confirmacao);
        } catch (InterruptedException erro) {
            Thread.currentThread().interrupt();
            return false;
        } catch (Exception erro) {
            log.warn("Não consegui avisar do ciclo {}, vou tentar de novo: {}", ciclo.getId(), erro.getMessage());
            return false;
        }
    }

    private boolean foiEntregue(CorrelationData confirmacao) throws Exception {
        boolean recebido = confirmacao.getFuture()
                .get(ESPERA_CONFIRMACAO_SEGUNDOS, TimeUnit.SECONDS)
                .isAck();
        return recebido && confirmacao.getReturned() == null;
    }
}
