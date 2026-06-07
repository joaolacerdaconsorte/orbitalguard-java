package br.com.fiap.orbitalguard.controller;

import br.com.fiap.orbitalguard.dto.DadoClimaticoRequest;
import br.com.fiap.orbitalguard.dto.DadoClimaticoResponse;
import br.com.fiap.orbitalguard.model.DadoClimatico;
import br.com.fiap.orbitalguard.service.DadoClimaticoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping(value = "/api/dados-climaticos", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Dados Climáticos", description = "Leituras de temperatura, umidade e pressão capturadas pelos sensores")
public class DadoClimaticoController {

    private final DadoClimaticoService dadoService;

    public DadoClimaticoController(DadoClimaticoService dadoService) {
        this.dadoService = dadoService;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma leitura climática por ID")
    @ApiResponse(responseCode = "404", description = "Leitura não encontrada")
    public ResponseEntity<DadoClimaticoResponse> buscar(@PathVariable UUID id) {
        return ResponseEntity.ok(addLinks(DadoClimaticoResponse.from(dadoService.buscarPorId(id))));
    }

    @PostMapping
    @Operation(summary = "Registra uma nova leitura climática de um sensor")
    @ApiResponse(responseCode = "201", description = "Leitura registrada")
    public ResponseEntity<DadoClimaticoResponse> criar(@Valid @RequestBody DadoClimaticoRequest req) {
        DadoClimatico d = dadoService.criar(req);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(d.getId()).toUri();
        return ResponseEntity.created(location).body(addLinks(DadoClimaticoResponse.from(d)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove uma leitura climática")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> remover(@PathVariable UUID id) {
        dadoService.remover(id);
        return ResponseEntity.noContent().build();
    }

    private DadoClimaticoResponse addLinks(DadoClimaticoResponse d) {
        d.add(linkTo(methodOn(DadoClimaticoController.class).buscar(d.getId())).withSelfRel());
        if (d.getSensorId() != null) {
            d.add(linkTo(methodOn(SensorController.class).buscar(d.getSensorId())).withRel("sensor"));
        }
        return d;
    }
}
