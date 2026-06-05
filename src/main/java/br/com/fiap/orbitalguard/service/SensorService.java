package br.com.fiap.orbitalguard.service;

import br.com.fiap.orbitalguard.dto.SensorRequest;
import br.com.fiap.orbitalguard.exception.ResourceNotFoundException;
import br.com.fiap.orbitalguard.model.Coordenada;
import br.com.fiap.orbitalguard.model.Regiao;
import br.com.fiap.orbitalguard.model.SensorIot;
import br.com.fiap.orbitalguard.repository.RegiaoRepository;
import br.com.fiap.orbitalguard.repository.SensorIotRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class SensorService {

    private final SensorIotRepository sensorRepository;
    private final RegiaoRepository regiaoRepository;

    public SensorService(SensorIotRepository sensorRepository, RegiaoRepository regiaoRepository) {
        this.sensorRepository = sensorRepository;
        this.regiaoRepository = regiaoRepository;
    }

    @Cacheable(value = "sensores", key = "T(java.util.Objects).hash(#modelo, #regiaoId, #ativo, #pageable.pageNumber, #pageable.pageSize, #pageable.sort.toString())")
    @Transactional(readOnly = true)
    public Page<SensorIot> listar(String modelo, UUID regiaoId, Boolean ativo, Pageable pageable) {
        return sensorRepository.search(modelo, regiaoId, ativo, pageable);
    }

    @Cacheable(value = "sensores", key = "#id")
    @Transactional(readOnly = true)
    public SensorIot buscarPorId(UUID id) {
        return sensorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sensor", id));
    }

    @CacheEvict(value = "sensores", allEntries = true)
    public SensorIot criar(SensorRequest req) {
        Regiao regiao = regiaoRepository.findById(req.regiaoId())
                .orElseThrow(() -> new ResourceNotFoundException("Região", req.regiaoId()));
        SensorIot s = new SensorIot(req.modelo(), req.localizacao(),
                new Coordenada(req.latitude(), req.longitude()), regiao);
        return sensorRepository.save(s);
    }

    @CacheEvict(value = "sensores", allEntries = true)
    public SensorIot atualizar(UUID id, SensorRequest req) {
        SensorIot s = buscarPorId(id);
        s.setModelo(req.modelo());
        s.setLocalizacao(req.localizacao());
        s.setCoordenada(new Coordenada(req.latitude(), req.longitude()));
        if (!s.getRegiao().getId().equals(req.regiaoId())) {
            Regiao nova = regiaoRepository.findById(req.regiaoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Região", req.regiaoId()));
            s.setRegiao(nova);
        }
        return sensorRepository.save(s);
    }

    @CacheEvict(value = "sensores", allEntries = true)
    public void remover(UUID id) {
        SensorIot s = buscarPorId(id);
        sensorRepository.delete(s);
    }
}
