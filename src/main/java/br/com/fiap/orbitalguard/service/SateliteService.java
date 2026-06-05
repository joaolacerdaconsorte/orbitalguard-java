package br.com.fiap.orbitalguard.service;

import br.com.fiap.orbitalguard.dto.SateliteRequest;
import br.com.fiap.orbitalguard.exception.BusinessException;
import br.com.fiap.orbitalguard.exception.ResourceNotFoundException;
import br.com.fiap.orbitalguard.model.Agencia;
import br.com.fiap.orbitalguard.model.Satelite;
import br.com.fiap.orbitalguard.repository.SateliteRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class SateliteService {

    private final SateliteRepository sateliteRepository;

    public SateliteService(SateliteRepository sateliteRepository) {
        this.sateliteRepository = sateliteRepository;
    }

    @Cacheable(value = "satelites", key = "T(java.util.Objects).hash(#nome, #agencia, #ativo, #pageable.pageNumber, #pageable.pageSize, #pageable.sort.toString())")
    @Transactional(readOnly = true)
    public Page<Satelite> listar(String nome, Agencia agencia, Boolean ativo, Pageable pageable) {
        return sateliteRepository.search(nome, agencia, ativo, pageable);
    }

    @Cacheable(value = "satelites", key = "#id")
    @Transactional(readOnly = true)
    public Satelite buscarPorId(UUID id) {
        return sateliteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Satélite", id));
    }

    @CacheEvict(value = "satelites", allEntries = true)
    public Satelite criar(SateliteRequest req) {
        if (sateliteRepository.existsByNome(req.nome())) {
            throw new BusinessException("Já existe um satélite com o nome: " + req.nome());
        }
        Satelite s = new Satelite(req.nome(), req.agencia(), req.orbita(), req.altitudeKm(), req.dataLancamento());
        return sateliteRepository.save(s);
    }

    @CacheEvict(value = "satelites", allEntries = true)
    public Satelite atualizar(UUID id, SateliteRequest req) {
        Satelite s = buscarPorId(id);
        s.setNome(req.nome());
        s.setAgencia(req.agencia());
        s.setOrbita(req.orbita());
        s.setAltitudeKm(req.altitudeKm());
        s.setDataLancamento(req.dataLancamento());
        return sateliteRepository.save(s);
    }

    @CacheEvict(value = "satelites", allEntries = true)
    public void remover(UUID id) {
        Satelite s = buscarPorId(id);
        sateliteRepository.delete(s);
    }
}
