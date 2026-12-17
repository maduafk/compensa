package br.com.maduviana.compensa.compensacao.ciclo;

import br.com.maduviana.compensa.compensacao.lancamento.Lancamento;
import br.com.maduviana.compensa.compensacao.lancamento.LancamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CicloService {

    private final CicloRepository repository;
    private final LancamentoRepository lancamentoRepository;
    private final CalculadoraDeSaldos calculadora;

    public CicloService(CicloRepository repository,
                        LancamentoRepository lancamentoRepository,
                        CalculadoraDeSaldos calculadora) {
        this.repository = repository;
        this.lancamentoRepository = lancamentoRepository;
        this.calculadora = calculadora;
    }

    // pega tudo que está em aberto, calcula os saldos e fecha o ciclo
    @Transactional
    public CicloResposta fechar() {
        List<Lancamento> emAberto = lancamentoRepository.buscarEmAbertoComTrava();
        if (emAberto.isEmpty()) {
            throw new NadaParaCompensarException();
        }

        // saveAndFlush porque o lançamento aponta pro ciclo, então ele tem que existir antes
        Ciclo ciclo = repository.saveAndFlush(new Ciclo(calculadora.calcular(emAberto)));
        emAberto.forEach(lancamento -> lancamento.incluirNoCiclo(ciclo.getId()));
        return CicloResposta.de(ciclo);
    }

    @Transactional(readOnly = true)
    public Optional<CicloResposta> buscarUltimo() {
        return repository.findFirstByOrderByFechadoEmDesc().map(CicloResposta::de);
    }

    @Transactional(readOnly = true)
    public long contarEmAberto() {
        return lancamentoRepository.countByCicloIdIsNull();
    }
}
