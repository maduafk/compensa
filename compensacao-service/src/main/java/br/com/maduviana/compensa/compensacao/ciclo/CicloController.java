package br.com.maduviana.compensa.compensacao.ciclo;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ciclos")
public class CicloController {

    private final CicloService service;

    public CicloController(CicloService service) {
        this.service = service;
    }

    public record EmAberto(long quantidade) {
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CicloResposta fechar() {
        return service.fechar();
    }

    // 204 quando ainda não fechou nenhum ciclo
    @GetMapping("/ultimo")
    public ResponseEntity<CicloResposta> ultimo() {
        return service.buscarUltimo()
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/em-aberto")
    public EmAberto emAberto() {
        return new EmAberto(service.contarEmAberto());
    }

    @ExceptionHandler
    public ProblemDetail tratar(NadaParaCompensarException erro) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, erro.getMessage());
    }
}
