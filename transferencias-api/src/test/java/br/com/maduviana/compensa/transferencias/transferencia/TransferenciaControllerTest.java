package br.com.maduviana.compensa.transferencias.transferencia;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransferenciaController.class)
class TransferenciaControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private TransferenciaService service;

    @Test
    void deveDevolver201QuandoCria() throws Exception {
        when(service.criar(any())).thenReturn(new Transferencia("0101", "0202", new BigDecimal("10.50")));

        mockMvc.perform(post("/api/transferencias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"origem": "0101", "destino": "0202", "valor": 10.50}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDENTE"));
    }

    @Test
    void deveDevolver400QuandoOValorENegativo() throws Exception {
        mockMvc.perform(post("/api/transferencias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"origem": "0101", "destino": "0202", "valor": -1}
                                """))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }
}
