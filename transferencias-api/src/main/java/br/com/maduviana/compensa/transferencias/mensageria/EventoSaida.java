package br.com.maduviana.compensa.transferencias.mensageria;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.time.Instant;
import java.util.UUID;

@Entity
public class EventoSaida {

    @Id
    private UUID id;
    private String rota;
    private String conteudo;
    private Instant criadoEm;
    private Instant publicadoEm;

    protected EventoSaida() {
    }

    public EventoSaida(String rota, String conteudo) {
        this.id = UUID.randomUUID();
        this.rota = rota;
        this.conteudo = conteudo;
        this.criadoEm = Instant.now();
    }

    public void marcarComoPublicado() {
        this.publicadoEm = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getRota() {
        return rota;
    }

    public String getConteudo() {
        return conteudo;
    }

    public boolean isPublicado() {
        return publicadoEm != null;
    }
}
