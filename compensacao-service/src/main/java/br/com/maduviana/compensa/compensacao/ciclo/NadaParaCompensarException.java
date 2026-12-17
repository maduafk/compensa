package br.com.maduviana.compensa.compensacao.ciclo;

public class NadaParaCompensarException extends RuntimeException {

    public NadaParaCompensarException() {
        super("Não tem nenhuma transferência esperando compensação");
    }
}
