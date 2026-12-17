package br.com.maduviana.compensa.transferencias.transferencia;

import br.com.maduviana.compensa.transferencias.cooperativa.CooperativaRepository;
import br.com.maduviana.compensa.transferencias.mensageria.EventoSaidaService;
import br.com.maduviana.compensa.transferencias.mensageria.TransferenciaCriada;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.UUID;

@Service
public class TransferenciaService {

    private final TransferenciaRepository repository;
    private final CooperativaRepository cooperativaRepository;
    private final EventoSaidaService eventoSaidaService;

    public TransferenciaService(TransferenciaRepository repository,
                                CooperativaRepository cooperativaRepository,
                                EventoSaidaService eventoSaidaService) {
        this.repository = repository;
        this.cooperativaRepository = cooperativaRepository;
        this.eventoSaidaService = eventoSaidaService;
    }

    // salva a transferencia e o evento na mesma transação, assim um não existe sem o outro
    @Transactional
    public Transferencia criar(NovaTransferencia nova) {
        validarCooperativa(nova.origem());
        validarCooperativa(nova.destino());

        Transferencia transferencia = repository.save(
                new Transferencia(nova.origem(), nova.destino(), nova.valor()));
        eventoSaidaService.registrar(TransferenciaCriada.de(transferencia));
        return transferencia;
    }

    @Transactional(readOnly = true)
    public Page<Transferencia> listar(Pageable pagina) {
        return repository.findAll(pagina);
    }

    @Transactional
    public void marcarComoCompensadas(Collection<UUID> ids) {
        repository.atualizarStatus(ids, StatusTransferencia.COMPENSADA);
    }

    private void validarCooperativa(String codigo) {
        if (!cooperativaRepository.existsById(codigo)) {
            throw new TransferenciaInvalidaException("Cooperativa " + codigo + " não existe");
        }
    }
}
