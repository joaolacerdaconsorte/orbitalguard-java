package br.com.fiap.orbitalguard.repository;

import br.com.fiap.orbitalguard.model.DadoClimatico;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface DadoClimaticoRepository extends JpaRepository<DadoClimatico, UUID> {

    Page<DadoClimatico> findBySensorId(UUID sensorId, Pageable pageable);
}
