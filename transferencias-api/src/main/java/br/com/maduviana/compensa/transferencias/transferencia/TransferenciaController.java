package br.com.maduviana.compensa.transferencias.transferencia;

import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transferencias")
public class TransferenciaController {

    private final TransferenciaService service;

    public TransferenciaController(TransferenciaService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Transferencia criar(@Valid @RequestBody NovaTransferencia nova) {
        return service.criar(nova);
    }

    @GetMapping
    public PagedModel<Transferencia> listar(
            @PageableDefault(size = 10, sort = "criadaEm", direction = Sort.Direction.DESC) Pageable pagina) {
        return new PagedModel<>(service.listar(pagina));
    }
}
