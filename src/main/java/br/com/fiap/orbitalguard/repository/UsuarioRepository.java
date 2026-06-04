package br.com.fiap.orbitalguard.repository;

import br.com.fiap.orbitalguard.model.PerfilUsuario;
import br.com.fiap.orbitalguard.model.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

    Optional<Usuario> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    @Query("""
            SELECT u FROM Usuario u
            WHERE (:nome IS NULL OR LOWER(u.nome) LIKE LOWER(CONCAT('%', :nome, '%')))
              AND (:perfil IS NULL OR u.perfil = :perfil)
            """)
    Page<Usuario> search(@Param("nome") String nome,
                         @Param("perfil") PerfilUsuario perfil,
                         Pageable pageable);
}
