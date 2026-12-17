package br.com.maduviana.compensa.transferencias.transferencia;

public class TransferenciaInvalidaException extends RuntimeException {

    public TransferenciaInvalidaException(String mensagem) {
        super(mensagem);
    }
}
