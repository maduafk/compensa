package br.com.maduviana.compensa.transferencias.cooperativa;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Cooperativa {

    @Id
    private String codigo;
    private String nome;

    protected Cooperativa() {
    }

    public Cooperativa(String codigo, String nome) {
        this.codigo = codigo;
        this.nome = nome;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }
}
