package br.com.fiap.orbitalguard.service;

import br.com.fiap.orbitalguard.dto.DadoClimaticoRequest;
import br.com.fiap.orbitalguard.exception.ResourceNotFoundException;
import br.com.fiap.orbitalguard.model.DadoClimatico;
import br.com.fiap.orbitalguard.model.SensorIot;
import br.com.fiap.orbitalguard.repository.DadoClimaticoRepository;
import br.com.fiap.orbitalguard.repository.SensorIotRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Transactional
public class DadoClimaticoService {

    private final DadoClimaticoRepository dadoRepository;
    private final SensorIotRepository sensorRepository;

    public DadoClimaticoService(DadoClimaticoRepository dadoRepository, SensorIotRepository sensorRepository) {
        this.dadoRepository = dadoRepository;
        this.sensorRepository = sensorRepository;
    }

    @Transactional(readOnly = true)
    public Page<DadoClimatico> listarPorSensor(UUID sensorId, Pageable pageable) {
        if (!sensorRepository.existsById(sensorId)) {
            throw new ResourceNotFoundException("Sensor", sensorId);
        }
        return dadoRepository.findBySensorId(sensorId, pageable);
    }

    @Transactional(readOnly = true)
    public DadoClimatico buscarPorId(UUID id) {
        return dadoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dado climático", id));
    }

    public DadoClimatico criar(DadoClimaticoRequest req) {
        SensorIot sensor = sensorRepository.findById(req.sensorId())
                .orElseThrow(() -> new ResourceNotFoundException("Sensor", req.sensorId()));
        LocalDateTime quando = req.dataHora() != null ? req.dataHora() : LocalDateTime.now();
        DadoClimatico d = new DadoClimatico(
                req.temperatura(), req.umidade(), req.pressao(), req.velocidadeVento(), quando, sensor);
        return dadoRepository.save(d);
    }

    public void remover(UUID id) {
        DadoClimatico d = buscarPorId(id);
        dadoRepository.delete(d);
    }
}
