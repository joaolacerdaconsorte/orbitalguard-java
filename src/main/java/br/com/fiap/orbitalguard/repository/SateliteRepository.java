package br.com.fiap.orbitalguard.repository;

import br.com.fiap.orbitalguard.model.Agencia;
import br.com.fiap.orbitalguard.model.Satelite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface SateliteRepository extends JpaRepository<Satelite, UUID> {

    boolean existsByNome(String nome);

    @Query("""
            SELECT s FROM Satelite s
            WHERE (:nome IS NULL OR LOWER(s.nome) LIKE LOWER(CONCAT('%', :nome, '%')))
              AND (:agencia IS NULL OR s.agencia = :agencia)
              AND (:ativo IS NULL OR s.ativo = :ativo)
            """)
    Page<Satelite> search(@Param("nome") String nome,
                          @Param("agencia") Agencia agencia,
                          @Param("ativo") Boolean ativo,
                          Pageable pageable);
}
