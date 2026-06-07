package br.com.fiap.orbitalguard.controller;

import br.com.fiap.orbitalguard.dto.AlertaRequest;
import br.com.fiap.orbitalguard.dto.AlertaResponse;
import br.com.fiap.orbitalguard.model.Alerta;
import br.com.fiap.orbitalguard.model.NivelAlerta;
import br.com.fiap.orbitalguard.model.TipoAlerta;
import br.com.fiap.orbitalguard.service.AlertaService;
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
import org.springframework.web.bind.annotation.PatchMapping;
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
@RequestMapping(value = "/api/alertas", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Alertas", description = "Alertas climáticos e de desastre (modelagem com herança)")
public class AlertaController {

    private final AlertaService alertaService;

    public AlertaController(AlertaService alertaService) {
        this.alertaService = alertaService;
    }

    @GetMapping
    @Operation(summary = "Lista alertas com paginação e filtros (tipo, nível, região, ativo)")
    public ResponseEntity<Page<AlertaResponse>> listar(
            @RequestParam(required = false) TipoAlerta tipo,
            @RequestParam(required = false) NivelAlerta nivel,
            @RequestParam(required = false) UUID regiaoId,
            @RequestParam(required = false) Boolean ativo,
            @PageableDefault(size = 20, sort = "dataHora") Pageable pageable) {
        Page<AlertaResponse> page = alertaService.listar(tipo, nivel, regiaoId, ativo, pageable)
                .map(a -> addLinks(AlertaResponse.from(a)));
        return ResponseEntity.ok(page);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um alerta por ID")
    @ApiResponse(responseCode = "404", description = "Alerta não encontrado")
    public ResponseEntity<AlertaResponse> buscar(@PathVariable UUID id) {
        return ResponseEntity.ok(addLinks(AlertaResponse.from(alertaService.buscarPorId(id))));
    }

    @PostMapping
    @Operation(summary = "Cria um alerta (categoria CLIMATICO ou DESASTRE)")
    @ApiResponse(responseCode = "201", description = "Alerta criado")
    public ResponseEntity<AlertaResponse> criar(@Valid @RequestBody AlertaRequest req) {
        Alerta a = alertaService.criar(req);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(a.getId()).toUri();
        return ResponseEntity.created(location).body(addLinks(AlertaResponse.from(a)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um alerta")
    public ResponseEntity<AlertaResponse> atualizar(@PathVariable UUID id, @Valid @RequestBody AlertaRequest req) {
        return ResponseEntity.ok(addLinks(AlertaResponse.from(alertaService.atualizar(id, req))));
    }

    @PatchMapping("/{id}/desativar")
    @Operation(summary = "Desativa um alerta (encerra o evento e recalcula o risco da região)")
    public ResponseEntity<AlertaResponse> desativar(@PathVariable UUID id) {
        return ResponseEntity.ok(addLinks(AlertaResponse.from(alertaService.desativar(id))));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um alerta")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> remover(@PathVariable UUID id) {
        alertaService.remover(id);
        return ResponseEntity.noContent().build();
    }

    private AlertaResponse addLinks(AlertaResponse a) {
        a.add(linkTo(methodOn(AlertaController.class).buscar(a.getId())).withSelfRel());
        a.add(linkTo(methodOn(AlertaController.class).listar(null, null, null, null, null)).withRel("alertas"));
        if (Boolean.TRUE.equals(a.getAtivo())) {
            a.add(linkTo(methodOn(AlertaController.class).desativar(a.getId())).withRel("desativar"));
        }
        if (a.getRegiaoId() != null) {
            a.add(linkTo(methodOn(RegiaoController.class).buscar(a.getRegiaoId())).withRel("regiao"));
        }
        return a;
    }
}
