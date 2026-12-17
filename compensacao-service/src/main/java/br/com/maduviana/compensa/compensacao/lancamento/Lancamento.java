package br.com.maduviana.compensa.compensacao.lancamento;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
public class Lancamento {

    @Id
    private UUID id;
    private String origem;
    private String destino;
    private BigDecimal valor;
    private UUID cicloId;

    protected Lancamento() {
    }

    public Lancamento(UUID id, String origem, String destino, BigDecimal valor) {
        if (valor.signum() <= 0 || origem.equals(destino)) {
            throw new IllegalArgumentException("Lançamento inválido: " + id);
        }
        this.id = id;
        this.origem = origem;
        this.destino = destino;
        this.valor = valor;
    }

    public void incluirNoCiclo(UUID cicloId) {
        this.cicloId = cicloId;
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

    public UUID getCicloId() {
        return cicloId;
    }
}
