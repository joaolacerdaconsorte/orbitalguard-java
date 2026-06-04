package br.com.fiap.orbitalguard.repository;

import br.com.fiap.orbitalguard.model.Notificacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface NotificacaoRepository extends JpaRepository<Notificacao, UUID> {

    @Query("""
            SELECT n FROM Notificacao n
            WHERE (:usuarioId IS NULL OR n.usuario.id = :usuarioId)
              AND (:enviada IS NULL OR n.enviada = :enviada)
            """)
    Page<Notificacao> search(@Param("usuarioId") UUID usuarioId,
                             @Param("enviada") Boolean enviada,
                             Pageable pageable);
}
