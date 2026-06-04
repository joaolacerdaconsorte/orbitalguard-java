package br.com.fiap.orbitalguard.repository;

import br.com.fiap.orbitalguard.model.SensorIot;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface SensorIotRepository extends JpaRepository<SensorIot, UUID> {

    Page<SensorIot> findByRegiaoId(UUID regiaoId, Pageable pageable);

    @Query("""
            SELECT s FROM SensorIot s
            WHERE (:modelo IS NULL OR LOWER(s.modelo) LIKE LOWER(CONCAT('%', :modelo, '%')))
              AND (:regiaoId IS NULL OR s.regiao.id = :regiaoId)
              AND (:ativo IS NULL OR s.ativo = :ativo)
            """)
    Page<SensorIot> search(@Param("modelo") String modelo,
                           @Param("regiaoId") UUID regiaoId,
                           @Param("ativo") Boolean ativo,
                           Pageable pageable);
}
