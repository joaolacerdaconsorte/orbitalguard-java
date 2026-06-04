package br.com.fiap.orbitalguard.repository;

import br.com.fiap.orbitalguard.model.Bioma;
import br.com.fiap.orbitalguard.model.Regiao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface RegiaoRepository extends JpaRepository<Regiao, UUID> {

    @Query("""
            SELECT r FROM Regiao r
            WHERE (:nome IS NULL OR LOWER(r.nome) LIKE LOWER(CONCAT('%', :nome, '%')))
              AND (:estado IS NULL OR r.estado = :estado)
              AND (:bioma IS NULL OR r.bioma = :bioma)
            """)
    Page<Regiao> search(@Param("nome") String nome,
                        @Param("estado") String estado,
                        @Param("bioma") Bioma bioma,
                        Pageable pageable);
}
