package br.com.fiap.orbitalguard.controller;

import br.com.fiap.orbitalguard.dto.DadoClimaticoResponse;
import br.com.fiap.orbitalguard.dto.SensorRequest;
import br.com.fiap.orbitalguard.dto.SensorResponse;
import br.com.fiap.orbitalguard.model.SensorIot;
import br.com.fiap.orbitalguard.service.DadoClimaticoService;
import br.com.fiap.orbitalguard.service.SensorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping(value = "/api/sensores", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Sensores IoT", description = "Sensores climáticos de borda (ESP32) e suas leituras")
public class SensorController {

    private final SensorService sensorService;
    private final DadoClimaticoService dadoService;

    public SensorController(SensorService sensorService, DadoClimaticoService dadoService) {
        this.sensorService = sensorService;
        this.dadoService = dadoService;
    }

    @GetMapping
    @Operation(summary = "Lista sensores com paginação e filtros (modelo, região, ativo)")
    public ResponseEntity<Page<SensorResponse>> listar(
            @RequestParam(required = false) String modelo,
            @RequestParam(required = false) UUID regiaoId,
            @RequestParam(required = false) Boolean ativo,
            @PageableDefault(size = 20, sort = "modelo") Pageable pageable) {
        Page<SensorResponse> page = sensorService.listar(modelo, regiaoId, ativo, pageable)
                .map(s -> addLinks(SensorResponse.from(s)));
        return ResponseEntity.ok(page);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um sensor por ID")
    @ApiResponse(responseCode = "404", description = "Sensor não encontrado")
    public ResponseEntity<SensorResponse> buscar(@PathVariable UUID id) {
        return ResponseEntity.ok(addLinks(SensorResponse.from(sensorService.buscarPorId(id))));
    }

    @PostMapping
    @Operation(summary = "Cadastra um novo sensor em uma região")
    @ApiResponse(responseCode = "201", description = "Sensor criado")
    public ResponseEntity<SensorResponse> criar(@Valid @RequestBody SensorRequest req) {
        SensorIot s = sensorService.criar(req);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(s.getId()).toUri();
        return ResponseEntity.created(location).body(addLinks(SensorResponse.from(s)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um sensor")
    public ResponseEntity<SensorResponse> atualizar(@PathVariable UUID id, @Valid @RequestBody SensorRequest req) {
        return ResponseEntity.ok(addLinks(SensorResponse.from(sensorService.atualizar(id, req))));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um sensor")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> remover(@PathVariable UUID id) {
        sensorService.remover(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/dados-climaticos")
    @Operation(summary = "Lista as leituras climáticas de um sensor")
    public ResponseEntity<Page<DadoClimaticoResponse>> dadosDoSensor(
            @PathVariable UUID id,
            @PageableDefault(size = 20, sort = "dataHora") Pageable pageable) {
        Page<DadoClimaticoResponse> page = dadoService.listarPorSensor(id, pageable)
                .map(DadoClimaticoResponse::from);
        return ResponseEntity.ok(page);
    }

    private SensorResponse addLinks(SensorResponse s) {
        s.add(linkTo(methodOn(SensorController.class).buscar(s.getId())).withSelfRel());
        s.add(linkTo(methodOn(SensorController.class).listar(null, null, null, null)).withRel("sensores"));
        s.add(linkTo(methodOn(SensorController.class).dadosDoSensor(s.getId(), null)).withRel("dados-climaticos"));
        if (s.getRegiaoId() != null) {
            s.add(linkTo(methodOn(RegiaoController.class).buscar(s.getRegiaoId())).withRel("regiao"));
        }
        return s;
    }
}
