package br.com.maduviana.compensa.transferencias.transferencia;

import br.com.maduviana.compensa.transferencias.cooperativa.CooperativaRepository;
import br.com.maduviana.compensa.transferencias.mensageria.EventoSaidaService;
import br.com.maduviana.compensa.transferencias.mensageria.TransferenciaCriada;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransferenciaServiceTest {

    @Mock
    private TransferenciaRepository repository;
    @Mock
    private CooperativaRepository cooperativaRepository;
    @Mock
    private EventoSaidaService eventoSaidaService;
    @InjectMocks
    private TransferenciaService service;

    @Test
    void deveSalvarComoPendenteERegistrarOEvento() {
        when(cooperativaRepository.existsById(any())).thenReturn(true);
        when(repository.save(any())).thenAnswer(chamada -> chamada.getArgument(0));

        Transferencia salva = service.criar(nova("0101", "0202"));

        assertThat(salva.getStatus()).isEqualTo(StatusTransferencia.PENDENTE);
        verify(eventoSaidaService).registrar(TransferenciaCriada.de(salva));
    }

    @Test
    void naoDeveAceitarCooperativaQueNaoExiste() {
        when(cooperativaRepository.existsById("9999")).thenReturn(false);

        assertThatThrownBy(() -> service.criar(nova("9999", "0202")))
                .isInstanceOf(TransferenciaInvalidaException.class)
                .hasMessageContaining("9999");
        verifyNoInteractions(repository, eventoSaidaService);
    }

    @Test
    void naoDeveAceitarOrigemIgualAoDestino() {
        when(cooperativaRepository.existsById("0101")).thenReturn(true);

        assertThatThrownBy(() -> service.criar(nova("0101", "0101")))
                .isInstanceOf(TransferenciaInvalidaException.class);
        verifyNoInteractions(repository, eventoSaidaService);
    }

    private NovaTransferencia nova(String origem, String destino) {
        return new NovaTransferencia(origem, destino, new BigDecimal("150.00"));
    }
}
