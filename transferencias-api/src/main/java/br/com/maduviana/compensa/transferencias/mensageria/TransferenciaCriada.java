package br.com.maduviana.compensa.transferencias.mensageria;

import br.com.maduviana.compensa.transferencias.transferencia.Transferencia;

import java.math.BigDecimal;
import java.util.UUID;

public record TransferenciaCriada(UUID id, String origem, String destino, BigDecimal valor) {

    public static TransferenciaCriada de(Transferencia transferencia) {
        return new TransferenciaCriada(transferencia.getId(), transferencia.getOrigem(),
                transferencia.getDestino(), transferencia.getValor());
    }
}
