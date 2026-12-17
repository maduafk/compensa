package br.com.maduviana.compensa.compensacao.lancamento;

import br.com.maduviana.compensa.compensacao.mensageria.TransferenciaCriada;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LancamentoServiceTest {

    @Mock
    private LancamentoRepository repository;
    @InjectMocks
    private LancamentoService service;

    @Test
    void deveSalvarQuandoEAPrimeiraVez() {
        service.registrar(evento("25.00"));

        verify(repository).save(any(Lancamento.class));
    }

    @Test
    void deveIgnorarMensagemRepetida() {
        TransferenciaCriada evento = evento("25.00");
        when(repository.existsById(evento.id())).thenReturn(true);

        service.registrar(evento);

        verify(repository, never()).save(any());
    }

    @Test
    void naoDeveSalvarValorZerado() {
        assertThatThrownBy(() -> service.registrar(evento("0.00")))
                .isInstanceOf(IllegalArgumentException.class);
        verify(repository, never()).save(any());
    }

    private TransferenciaCriada evento(String valor) {
        return new TransferenciaCriada(UUID.randomUUID(), "0101", "0202", new BigDecimal(valor));
    }
}
