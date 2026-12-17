package br.com.maduviana.compensa.transferencias.mensageria;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@Component
public class PublicadorDeEventos {

    private static final Logger log = LoggerFactory.getLogger(PublicadorDeEventos.class);
    private static final int ESPERA_CONFIRMACAO_SEGUNDOS = 5;

    private final EventoSaidaRepository repository;
    private final RabbitTemplate rabbitTemplate;

    public PublicadorDeEventos(EventoSaidaRepository repository, RabbitTemplate rabbitTemplate) {
        this.repository = repository;
        this.rabbitTemplate = rabbitTemplate;
    }

    // se der erro para no primeiro e tenta de novo na proxima rodada, pra não perder a ordem
    @Scheduled(fixedDelayString = "${compensa.saida.intervalo}")
    @Transactional
    public void publicarPendentes() {
        for (EventoSaida evento : repository.buscarPendentes()) {
            if (!enviar(evento)) {
                return;
            }
            evento.marcarComoPublicado();
        }
    }

    private boolean enviar(EventoSaida evento) {
        Message mensagem = MessageBuilder
                .withBody(evento.getConteudo().getBytes(StandardCharsets.UTF_8))
                .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                .setMessageId(evento.getId().toString())
                .build();
        CorrelationData confirmacao = new CorrelationData(evento.getId().toString());

        try {
            rabbitTemplate.send(RabbitConfig.EXCHANGE, evento.getRota(), mensagem, confirmacao);
            return foiEntregue(confirmacao);
        } catch (InterruptedException erro) {
            Thread.currentThread().interrupt();
            return false;
        } catch (Exception erro) {
            log.warn("Evento {} não foi enviado, vou tentar de novo: {}", evento.getId(), erro.getMessage());
            return false;
        }
    }

    // ack = chegou no rabbit. returned preenchido = chegou mas não tinha fila pra receber
    private boolean foiEntregue(CorrelationData confirmacao) throws Exception {
        boolean recebido = confirmacao.getFuture()
                .get(ESPERA_CONFIRMACAO_SEGUNDOS, TimeUnit.SECONDS)
                .isAck();
        return recebido && confirmacao.getReturned() == null;
    }
}
