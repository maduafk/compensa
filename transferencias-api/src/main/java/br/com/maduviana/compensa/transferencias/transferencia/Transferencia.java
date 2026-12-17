package br.com.maduviana.compensa.transferencias.transferencia;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
public class Transferencia {

    @Id
    private UUID id;
    private String origem;
    private String destino;
    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    private StatusTransferencia status;

    private Instant criadaEm;

    protected Transferencia() {
    }

    public Transferencia(String origem, String destino, BigDecimal valor) {
        if (origem.equals(destino)) {
            throw new TransferenciaInvalidaException("Origem e destino precisam ser diferentes");
        }
        this.id = UUID.randomUUID();
        this.origem = origem;
        this.destino = destino;
        this.valor = valor;
        this.status = StatusTransferencia.PENDENTE;
        this.criadaEm = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getOrigem() {
        return origem;
    }

    public String getDestino() {
        return destino;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public StatusTransferencia getStatus() {
        return status;
    }

    public Instant getCriadaEm() {
        return criadaEm;
    }
}
