package br.com.fiap.orbitalguard.repository;

import br.com.fiap.orbitalguard.model.MonitoramentoRegiao;
import br.com.fiap.orbitalguard.model.MonitoramentoRegiaoId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MonitoramentoRegiaoRepository extends JpaRepository<MonitoramentoRegiao, MonitoramentoRegiaoId> {

    List<MonitoramentoRegiao> findByUsuarioId(UUID usuarioId);

    List<MonitoramentoRegiao> findByRegiaoId(UUID regiaoId);
}
