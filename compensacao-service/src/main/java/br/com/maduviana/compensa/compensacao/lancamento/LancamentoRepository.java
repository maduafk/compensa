package br.com.maduviana.compensa.compensacao.lancamento;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface LancamentoRepository extends JpaRepository<Lancamento, UUID> {

    // trava as linhas pra dois fechamentos ao mesmo tempo não somarem o mesmo lançamento
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from Lancamento l where l.cicloId is null order by l.id")
    List<Lancamento> buscarEmAbertoComTrava();

    @Query("select l.id from Lancamento l where l.cicloId = :cicloId")
    List<UUID> buscarIdsDoCiclo(UUID cicloId);

    long countByCicloIdIsNull();
}
