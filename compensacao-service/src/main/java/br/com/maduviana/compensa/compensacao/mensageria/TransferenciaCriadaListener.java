package br.com.maduviana.compensa.compensacao.mensageria;

import br.com.maduviana.compensa.compensacao.lancamento.LancamentoService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class TransferenciaCriadaListener {

    private final LancamentoService service;

    public TransferenciaCriadaListener(LancamentoService service) {
        this.service = service;
    }

    @RabbitListener(queues = RabbitConfig.FILA_TRANSFERENCIA_CRIADA)
    public void receber(TransferenciaCriada evento) {
        service.registrar(evento);
    }
}
