package br.com.fiap.orbitalguard.service;

import br.com.fiap.orbitalguard.dto.AlertaRequest;
import br.com.fiap.orbitalguard.exception.BusinessException;
import br.com.fiap.orbitalguard.exception.ResourceNotFoundException;
import br.com.fiap.orbitalguard.model.Alerta;
import br.com.fiap.orbitalguard.model.AlertaClimatico;
import br.com.fiap.orbitalguard.model.AlertaDesastre;
import br.com.fiap.orbitalguard.model.Coordenada;
import br.com.fiap.orbitalguard.model.NivelAlerta;
import br.com.fiap.orbitalguard.model.Regiao;
import br.com.fiap.orbitalguard.model.Satelite;
import br.com.fiap.orbitalguard.model.TipoAlerta;
import br.com.fiap.orbitalguard.repository.AlertaRepository;
import br.com.fiap.orbitalguard.repository.RegiaoRepository;
import br.com.fiap.orbitalguard.repository.SateliteRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Transactional
public class AlertaService {

    private final AlertaRepository alertaRepository;
    private final RegiaoRepository regiaoRepository;
    private final SateliteRepository sateliteRepository;

    public AlertaService(AlertaRepository alertaRepository,
                         RegiaoRepository regiaoRepository,
                         SateliteRepository sateliteRepository) {
        this.alertaRepository = alertaRepository;
        this.regiaoRepository = regiaoRepository;
        this.sateliteRepository = sateliteRepository;
    }

    @Cacheable(value = "alertas", key = "T(java.util.Objects).hash(#tipo, #nivel, #regiaoId, #ativo, #pageable.pageNumber, #pageable.pageSize, #pageable.sort.toString())")
    @Transactional(readOnly = true)
    public Page<Alerta> listar(TipoAlerta tipo, NivelAlerta nivel, UUID regiaoId, Boolean ativo, Pageable pageable) {
        return alertaRepository.search(tipo, nivel, regiaoId, ativo, pageable);
    }

    @Cacheable(value = "alertas", key = "#id")
    @Transactional(readOnly = true)
    public Alerta buscarPorId(UUID id) {
        return alertaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alerta", id));
    }

    @CacheEvict(value = "alertas", allEntries = true)
    public Alerta criar(AlertaRequest req) {
        Regiao regiao = regiaoRepository.findById(req.regiaoId())
                .orElseThrow(() -> new ResourceNotFoundException("Região", req.regiaoId()));

        Satelite satelite = null;
        if (req.sateliteId() != null) {
            satelite = sateliteRepository.findById(req.sateliteId())
                    .orElseThrow(() -> new ResourceNotFoundException("Satélite", req.sateliteId()));
        }

        LocalDateTime quando = req.dataHora() != null ? req.dataHora() : LocalDateTime.now();
        Coordenada coord = new Coordenada(req.latitude(), req.longitude());

        Alerta alerta = switch (req.categoria()) {
            case "CLIMATICO" -> new AlertaClimatico(req.tipo(), req.nivel(), req.descricao(), quando,
                    coord, regiao, satelite, req.temperaturaC(), req.umidadePerc());
            case "DESASTRE" -> new AlertaDesastre(req.tipo(), req.nivel(), req.descricao(), quando,
                    coord, regiao, satelite, req.areaAfetadaKm2(), req.populacaoEstimada());
            default -> throw new BusinessException("Categoria inválida: " + req.categoria());
        };

        Alerta salvo = alertaRepository.save(alerta);
        atualizarRiscoRegiao(regiao);
        return salvo;
    }

    @CacheEvict(value = "alertas", allEntries = true)
    public Alerta atualizar(UUID id, AlertaRequest req) {
        Alerta a = buscarPorId(id);
        a.setTipo(req.tipo());
        a.setNivel(req.nivel());
        a.setDescricao(req.descricao());
        if (req.dataHora() != null) {
            a.setDataHora(req.dataHora());
        }
        a.setCoordenada(new Coordenada(req.latitude(), req.longitude()));

        if (!a.getRegiao().getId().equals(req.regiaoId())) {
            Regiao nova = regiaoRepository.findById(req.regiaoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Região", req.regiaoId()));
            a.setRegiao(nova);
        }
        if (req.sateliteId() != null) {
            Satelite s = sateliteRepository.findById(req.sateliteId())
                    .orElseThrow(() -> new ResourceNotFoundException("Satélite", req.sateliteId()));
            a.setSatelite(s);
        }

        if (a instanceof AlertaClimatico c) {
            c.setTemperaturaC(req.temperaturaC());
            c.setUmidadePerc(req.umidadePerc());
        } else if (a instanceof AlertaDesastre d) {
            d.setAreaAfetadaKm2(req.areaAfetadaKm2());
            d.setPopulacaoEstimada(req.populacaoEstimada());
        }

        Alerta salvo = alertaRepository.save(a);
        atualizarRiscoRegiao(a.getRegiao());
        return salvo;
    }

    @CacheEvict(value = "alertas", allEntries = true)
    public Alerta desativar(UUID id) {
        Alerta a = buscarPorId(id);
        a.setAtivo(false);
        Alerta salvo = alertaRepository.save(a);
        atualizarRiscoRegiao(a.getRegiao());
        return salvo;
    }

    @CacheEvict(value = "alertas", allEntries = true)
    public void remover(UUID id) {
        Alerta a = buscarPorId(id);
        Regiao regiao = a.getRegiao();
        alertaRepository.delete(a);
        atualizarRiscoRegiao(regiao);
    }

    /**
     * Regra de negócio (espelha o trigger do banco): recalcula o nível de risco da
     * região com base na quantidade de alertas CRÍTICOS ativos.
     */
    private void atualizarRiscoRegiao(Regiao regiao) {
        long criticos = alertaRepository.countByRegiaoIdAndNivelAndAtivoTrue(regiao.getId(), NivelAlerta.CRITICO);
        if (criticos >= 3) {
            regiao.setRiscoNivel(NivelAlerta.CRITICO);
        } else if (criticos >= 1) {
            regiao.setRiscoNivel(NivelAlerta.ALTO);
        } else {
            regiao.setRiscoNivel(NivelAlerta.BAIXO);
        }
        regiaoRepository.save(regiao);
    }
}
