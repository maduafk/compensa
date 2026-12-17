package br.com.maduviana.compensa.compensacao.ciclo;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.math.BigDecimal;

@Entity
public class Saldo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String cooperativa;
    private BigDecimal aPagar = BigDecimal.ZERO;
    private BigDecimal aReceber = BigDecimal.ZERO;

    protected Saldo() {
    }

    public Saldo(String cooperativa) {
        this.cooperativa = cooperativa;
    }

    void somarAPagar(BigDecimal valor) {
        aPagar = aPagar.add(valor);
    }

    void somarAReceber(BigDecimal valor) {
        aReceber = aReceber.add(valor);
    }

    // positivo = recebe, negativo = paga
    public BigDecimal getLiquido() {
        return aReceber.subtract(aPagar);
    }

    public String getCooperativa() {
        return cooperativa;
    }

    public BigDecimal getAPagar() {
        return aPagar;
    }

    public BigDecimal getAReceber() {
        return aReceber;
    }
}
