package br.com.maduviana.compensa.transferencias.mensageria;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

@Service
public class EventoSaidaService {

    private final EventoSaidaRepository repository;
    private final ObjectMapper objectMapper;

    public EventoSaidaService(EventoSaidaRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    // aqui só grava no banco, quem manda pro rabbit é o PublicadorDeEventos
    public void registrar(TransferenciaCriada evento) {
        repository.save(new EventoSaida(RabbitConfig.ROTA_TRANSFERENCIA_CRIADA, paraJson(evento)));
    }

    private String paraJson(Object evento) {
        try {
            return objectMapper.writeValueAsString(evento);
        } catch (JsonProcessingException erro) {
            throw new IllegalStateException("Não consegui converter o evento pra json", erro);
        }
    }
}
