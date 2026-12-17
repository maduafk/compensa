package br.com.maduviana.compensa.transferencias.mensageria;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface EventoSaidaRepository extends JpaRepository<EventoSaida, UUID> {

    // skip locked: se subir 2 instancias da api, uma não pega o evento que a outra ja pegou
    @Query(value = """
            select * from evento_saida
            where publicado_em is null
            order by criado_em
            limit 50
            for update skip locked
            """, nativeQuery = true)
    List<EventoSaida> buscarPendentes();
}
