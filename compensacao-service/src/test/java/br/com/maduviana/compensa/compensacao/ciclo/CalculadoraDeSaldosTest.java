package br.com.maduviana.compensa.compensacao.ciclo;

import br.com.maduviana.compensa.compensacao.lancamento.Lancamento;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CalculadoraDeSaldosTest {

    private final CalculadoraDeSaldos calculadora = new CalculadoraDeSaldos();

    @Test
    void deveSobrarSoADiferencaEntreDuasCooperativas() {
        List<Saldo> saldos = calculadora.calcular(List.of(
                lancamento("0101", "0202", "100.00"),
                lancamento("0202", "0101", "30.00")));

        assertThat(liquidoDe(saldos, "0101")).isEqualByComparingTo("-70.00");
        assertThat(liquidoDe(saldos, "0202")).isEqualByComparingTo("70.00");
    }

    // se A deve pra B, B pra C e C pra A o mesmo valor, ninguém paga nada
    @Test
    void deveZerarQuandoAsDividasFormamUmCirculo() {
        List<Saldo> saldos = calculadora.calcular(List.of(
                lancamento("0101", "0202", "50.00"),
                lancamento("0202", "0303", "50.00"),
                lancamento("0303", "0101", "50.00")));

        assertThat(saldos).hasSize(3)
                .allSatisfy(saldo -> assertThat(saldo.getLiquido()).isEqualByComparingTo("0"));
    }

    @Test
    void aSomaDosLiquidosSempreTemQueDarZero() {
        List<Saldo> saldos = calculadora.calcular(List.of(
                lancamento("0101", "0202", "10.01"),
                lancamento("0303", "0202", "7.33"),
                lancamento("0202", "0404", "0.99")));

        BigDecimal soma = saldos.stream().map(Saldo::getLiquido).reduce(BigDecimal.ZERO, BigDecimal::add);
        assertThat(soma).isEqualByComparingTo("0");
    }

    private Lancamento lancamento(String origem, String destino, String valor) {
        return new Lancamento(UUID.randomUUID(), origem, destino, new BigDecimal(valor));
    }

    private BigDecimal liquidoDe(List<Saldo> saldos, String cooperativa) {
        return saldos.stream()
                .filter(saldo -> saldo.getCooperativa().equals(cooperativa))
                .findFirst().orElseThrow()
                .getLiquido();
    }
}
