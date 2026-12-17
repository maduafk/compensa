package br.com.maduviana.compensa.transferencias.mensageria;

import br.com.maduviana.compensa.transferencias.transferencia.TransferenciaService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class CicloFechadoListener {

    private final TransferenciaService service;

    public CicloFechadoListener(TransferenciaService service) {
        this.service = service;
    }

    // se a mensagem chegar repetida não tem problema, o status continua o mesmo
    @RabbitListener(queues = RabbitConfig.FILA_CICLO_FECHADO)
    public void receber(CicloFechado evento) {
        service.marcarComoCompensadas(evento.transferencias());
    }
}
