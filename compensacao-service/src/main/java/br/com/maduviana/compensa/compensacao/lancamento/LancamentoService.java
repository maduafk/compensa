package br.com.maduviana.compensa.compensacao.lancamento;

import br.com.maduviana.compensa.compensacao.mensageria.TransferenciaCriada;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LancamentoService {

    private static final Logger log = LoggerFactory.getLogger(LancamentoService.class);

    private final LancamentoRepository repository;

    public LancamentoService(LancamentoRepository repository) {
        this.repository = repository;
    }

    // o rabbit pode entregar a mesma mensagem mais de uma vez, então confere antes de salvar
    @Transactional
    public void registrar(TransferenciaCriada evento) {
        if (repository.existsById(evento.id())) {
            log.info("Transferência {} já tinha chegado, ignorando", evento.id());
            return;
        }
        repository.save(new Lancamento(evento.id(), evento.origem(), evento.destino(), evento.valor()));
    }
}
