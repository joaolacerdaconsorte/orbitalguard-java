package br.com.fiap.orbitalguard.service;

import br.com.fiap.orbitalguard.dto.RegiaoRequest;
import br.com.fiap.orbitalguard.exception.ResourceNotFoundException;
import br.com.fiap.orbitalguard.model.Bioma;
import br.com.fiap.orbitalguard.model.Coordenada;
import br.com.fiap.orbitalguard.model.Regiao;
import br.com.fiap.orbitalguard.repository.RegiaoRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class RegiaoService {

    private final RegiaoRepository regiaoRepository;

    public RegiaoService(RegiaoRepository regiaoRepository) {
        this.regiaoRepository = regiaoRepository;
    }

    @Cacheable(value = "regioes", key = "T(java.util.Objects).hash(#nome, #estado, #bioma, #pageable.pageNumber, #pageable.pageSize, #pageable.sort.toString())")
    @Transactional(readOnly = true)
    public Page<Regiao> listar(String nome, String estado, Bioma bioma, Pageable pageable) {
        return regiaoRepository.search(nome, estado, bioma, pageable);
    }

    @Cacheable(value = "regioes", key = "#id")
    @Transactional(readOnly = true)
    public Regiao buscarPorId(UUID id) {
        return regiaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Região", id));
    }

    @CacheEvict(value = "regioes", allEntries = true)
    public Regiao criar(RegiaoRequest req) {
        Regiao r = new Regiao(
                req.nome(),
                req.estado().toUpperCase(),
                req.bioma(),
                req.areaKm2(),
                new Coordenada(req.latitude(), req.longitude())
        );
        return regiaoRepository.save(r);
    }

    @CacheEvict(value = "regioes", allEntries = true)
    public Regiao atualizar(UUID id, RegiaoRequest req) {
        Regiao r = buscarPorId(id);
        r.setNome(req.nome());
        r.setEstado(req.estado().toUpperCase());
        r.setBioma(req.bioma());
        r.setAreaKm2(req.areaKm2());
        r.setCoordenada(new Coordenada(req.latitude(), req.longitude()));
        return regiaoRepository.save(r);
    }

    @CacheEvict(value = "regioes", allEntries = true)
    public void remover(UUID id) {
        Regiao r = buscarPorId(id);
        regiaoRepository.delete(r);
    }
}
