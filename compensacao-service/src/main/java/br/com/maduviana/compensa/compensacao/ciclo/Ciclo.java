package br.com.maduviana.compensa.compensacao.ciclo;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Entity
public class Ciclo {

    @Id
    private UUID id;
    private Instant fechadoEm;
    private BigDecimal totalBruto;
    private boolean avisado;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "ciclo_id", nullable = false)
    @OrderBy("cooperativa")
    private List<Saldo> saldos;

    protected Ciclo() {
    }

    public Ciclo(List<Saldo> saldos) {
        this.id = UUID.randomUUID();
        this.fechadoEm = Instant.now();
        this.saldos = saldos;
        // cada real pago por uma é recebido por outra, então basta somar um dos lados
        this.totalBruto = saldos.stream().map(Saldo::getAPagar).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void marcarComoAvisado() {
        this.avisado = true;
    }

    public UUID getId() {
        return id;
    }

    public Instant getFechadoEm() {
        return fechadoEm;
    }

    public BigDecimal getTotalBruto() {
        return totalBruto;
    }

    public boolean isAvisado() {
        return avisado;
    }

    public List<Saldo> getSaldos() {
        return saldos;
    }
}
