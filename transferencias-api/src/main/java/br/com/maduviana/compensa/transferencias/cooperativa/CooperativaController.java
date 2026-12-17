package br.com.maduviana.compensa.transferencias.cooperativa;

import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cooperativas")
public class CooperativaController {

    private final CooperativaRepository repository;

    public CooperativaController(CooperativaRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Cooperativa> listar() {
        return repository.findAll(Sort.by("codigo"));
    }
}
