package br.com.maduviana.compensa.transferencias.transferencia;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.UUID;

public interface TransferenciaRepository extends JpaRepository<Transferencia, UUID> {

    // um update só pra todas, em vez de buscar e salvar uma por uma
    @Modifying
    @Query("update Transferencia t set t.status = :status where t.id in :ids")
    int atualizarStatus(Collection<UUID> ids, StatusTransferencia status);
}
