package br.com.maduviana.compensa.compensacao.mensageria;

import java.math.BigDecimal;
import java.util.UUID;

public record TransferenciaCriada(UUID id, String origem, String destino, BigDecimal valor) {
}
