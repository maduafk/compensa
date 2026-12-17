package br.com.maduviana.compensa.transferencias.transferencia;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
public class TratadorDeErros {

    @ExceptionHandler
    public ProblemDetail tratar(TransferenciaInvalidaException erro) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, erro.getMessage());
    }

    // junta os campos com erro numa mensagem só, pra tela conseguir mostrar
    @ExceptionHandler
    public ProblemDetail tratar(MethodArgumentNotValidException erro) {
        String campos = erro.getBindingResult().getFieldErrors().stream()
                .map(campo -> campo.getField() + ": " + campo.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, campos);
    }
}
