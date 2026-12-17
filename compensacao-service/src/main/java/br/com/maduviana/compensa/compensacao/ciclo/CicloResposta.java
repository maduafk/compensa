package br.com.maduviana.compensa.compensacao.ciclo;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CicloResposta(UUID id, Instant fechadoEm, BigDecimal totalBruto, List<SaldoResposta> saldos) {

    public record SaldoResposta(String cooperativa, BigDecimal pagar, BigDecimal receber, BigDecimal liquido) {
    }

    public static CicloResposta de(Ciclo ciclo) {
        List<SaldoResposta> saldos = ciclo.getSaldos().stream()
                .map(saldo -> new SaldoResposta(saldo.getCooperativa(), saldo.getAPagar(),
                        saldo.getAReceber(), saldo.getLiquido()))
                .toList();
        return new CicloResposta(ciclo.getId(), ciclo.getFechadoEm(), ciclo.getTotalBruto(), saldos);
    }
}
