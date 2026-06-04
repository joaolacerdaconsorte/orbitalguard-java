package br.com.fiap.orbitalguard.repository;

import br.com.fiap.orbitalguard.model.Alerta;
import br.com.fiap.orbitalguard.model.NivelAlerta;
import br.com.fiap.orbitalguard.model.TipoAlerta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AlertaRepository extends JpaRepository<Alerta, UUID> {

    Page<Alerta> findByRegiaoId(UUID regiaoId, Pageable pageable);

    List<Alerta> findByRegiaoIdAndNivelAndAtivoTrue(UUID regiaoId, NivelAlerta nivel);

    long countByRegiaoIdAndNivelAndAtivoTrue(UUID regiaoId, NivelAlerta nivel);

    @Query("""
            SELECT a FROM Alerta a
            WHERE (:tipo IS NULL OR a.tipo = :tipo)
              AND (:nivel IS NULL OR a.nivel = :nivel)
              AND (:regiaoId IS NULL OR a.regiao.id = :regiaoId)
              AND (:ativo IS NULL OR a.ativo = :ativo)
            """)
    Page<Alerta> search(@Param("tipo") TipoAlerta tipo,
                        @Param("nivel") NivelAlerta nivel,
                        @Param("regiaoId") UUID regiaoId,
                        @Param("ativo") Boolean ativo,
                        Pageable pageable);
}
