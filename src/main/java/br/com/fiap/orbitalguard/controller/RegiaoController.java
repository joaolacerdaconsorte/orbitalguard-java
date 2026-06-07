package br.com.fiap.orbitalguard.controller;

import br.com.fiap.orbitalguard.dto.AlertaResponse;
import br.com.fiap.orbitalguard.dto.RegiaoRequest;
import br.com.fiap.orbitalguard.dto.RegiaoResponse;
import br.com.fiap.orbitalguard.model.Bioma;
import br.com.fiap.orbitalguard.model.Regiao;
import br.com.fiap.orbitalguard.service.AlertaService;
import br.com.fiap.orbitalguard.service.RegiaoService;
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
@RequestMapping(value = "/api/regioes", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Regiões", description = "Gestão das regiões monitoradas e seus alertas")
public class RegiaoController {

    private final RegiaoService regiaoService;
    private final AlertaService alertaService;

    public RegiaoController(RegiaoService regiaoService, AlertaService alertaService) {
        this.regiaoService = regiaoService;
        this.alertaService = alertaService;
    }

    @GetMapping
    @Operation(summary = "Lista regiões com paginação, ordenação e filtros (nome, estado, bioma)")
    public ResponseEntity<Page<RegiaoResponse>> listar(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) Bioma bioma,
            @PageableDefault(size = 20, sort = "nome") Pageable pageable) {
        Page<RegiaoResponse> page = regiaoService.listar(nome, estado, bioma, pageable)
                .map(r -> addLinks(RegiaoResponse.from(r)));
        return ResponseEntity.ok(page);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma região por ID")
    @ApiResponse(responseCode = "404", description = "Região não encontrada")
    public ResponseEntity<RegiaoResponse> buscar(@PathVariable UUID id) {
        return ResponseEntity.ok(addLinks(RegiaoResponse.from(regiaoService.buscarPorId(id))));
    }

    @PostMapping
    @Operation(summary = "Cria uma nova região")
    @ApiResponse(responseCode = "201", description = "Região criada")
    public ResponseEntity<RegiaoResponse> criar(@Valid @RequestBody RegiaoRequest req) {
        Regiao r = regiaoService.criar(req);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(r.getId()).toUri();
        return ResponseEntity.created(location).body(addLinks(RegiaoResponse.from(r)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma região")
    public ResponseEntity<RegiaoResponse> atualizar(@PathVariable UUID id, @Valid @RequestBody RegiaoRequest req) {
        return ResponseEntity.ok(addLinks(RegiaoResponse.from(regiaoService.atualizar(id, req))));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove uma região")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> remover(@PathVariable UUID id) {
        regiaoService.remover(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/alertas")
    @Operation(summary = "Lista os alertas de uma região")
    public ResponseEntity<Page<AlertaResponse>> alertasDaRegiao(
            @PathVariable UUID id,
            @PageableDefault(size = 20, sort = "dataHora") Pageable pageable) {
        regiaoService.buscarPorId(id); // valida existência
        Page<AlertaResponse> page = alertaService.listar(null, null, id, null, pageable)
                .map(AlertaResponse::from);
        return ResponseEntity.ok(page);
    }

    private RegiaoResponse addLinks(RegiaoResponse r) {
        r.add(linkTo(methodOn(RegiaoController.class).buscar(r.getId())).withSelfRel());
        r.add(linkTo(methodOn(RegiaoController.class).listar(null, null, null, null)).withRel("regioes"));
        r.add(linkTo(methodOn(RegiaoController.class).alertasDaRegiao(r.getId(), null)).withRel("alertas"));
        return r;
    }
}
