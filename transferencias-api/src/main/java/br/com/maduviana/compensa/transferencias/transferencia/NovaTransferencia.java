package br.com.maduviana.compensa.transferencias.transferencia;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record NovaTransferencia(
        @NotBlank String origem,
        @NotBlank String destino,
        @NotNull @Positive @Digits(integer = 13, fraction = 2) BigDecimal valor) {
}
