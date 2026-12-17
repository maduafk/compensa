package br.com.maduviana.compensa.compensacao.ciclo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CicloRepository extends JpaRepository<Ciclo, UUID> {

    Optional<Ciclo> findFirstByOrderByFechadoEmDesc();

    // mesma ideia do evento_saida da outra api
    @Query(value = """
            select * from ciclo
            where avisado = false
            order by fechado_em
            limit 10
            for update skip locked
            """, nativeQuery = true)
    List<Ciclo> buscarNaoAvisados();
}
