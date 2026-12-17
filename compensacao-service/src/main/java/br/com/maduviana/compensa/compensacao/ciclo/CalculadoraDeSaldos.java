package br.com.maduviana.compensa.compensacao.ciclo;

import br.com.maduviana.compensa.compensacao.lancamento.Lancamento;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Compensação multilateral: em vez de pagar transferência por transferência,
 * soma tudo que cada cooperativa deve e tem a receber. No fim cada uma
 * acerta só a diferença.
 */
@Component
public class CalculadoraDeSaldos {

    public List<Saldo> calcular(Collection<Lancamento> lancamentos) {
        Map<String, Saldo> saldos = new TreeMap<>();

        for (Lancamento lancamento : lancamentos) {
            saldos.computeIfAbsent(lancamento.getOrigem(), Saldo::new).somarAPagar(lancamento.getValor());
            saldos.computeIfAbsent(lancamento.getDestino(), Saldo::new).somarAReceber(lancamento.getValor());
        }
        return new ArrayList<>(saldos.values());
    }
}
