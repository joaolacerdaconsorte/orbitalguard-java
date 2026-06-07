package br.com.fiap.orbitalguard.controller;

import br.com.fiap.orbitalguard.dto.SateliteRequest;
import br.com.fiap.orbitalguard.dto.SateliteResponse;
import br.com.fiap.orbitalguard.model.Agencia;
import br.com.fiap.orbitalguard.model.Satelite;
import br.com.fiap.orbitalguard.service.SateliteService;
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
@RequestMapping(value = "/api/satelites", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Satélites", description = "Cadastro de satélites fornecedores de dados orbitais")
public class SateliteController {

    private final SateliteService sateliteService;

    public SateliteController(SateliteService sateliteService) {
        this.sateliteService = sateliteService;
    }

    @GetMapping
    @Operation(summary = "Lista satélites com paginação, ordenação e filtros (nome, agência, ativo)")
    public ResponseEntity<Page<SateliteResponse>> listar(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) Agencia agencia,
            @RequestParam(required = false) Boolean ativo,
            @PageableDefault(size = 20, sort = "nome") Pageable pageable) {
        Page<SateliteResponse> page = sateliteService.listar(nome, agencia, ativo, pageable)
                .map(s -> addLinks(SateliteResponse.from(s)));
        return ResponseEntity.ok(page);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um satélite por ID")
    @ApiResponse(responseCode = "404", description = "Satélite não encontrado")
    public ResponseEntity<SateliteResponse> buscar(@PathVariable UUID id) {
        return ResponseEntity.ok(addLinks(SateliteResponse.from(sateliteService.buscarPorId(id))));
    }

    @PostMapping
    @Operation(summary = "Cadastra um novo satélite")
    @ApiResponse(responseCode = "201", description = "Satélite criado")
    public ResponseEntity<SateliteResponse> criar(@Valid @RequestBody SateliteRequest req) {
        Satelite s = sateliteService.criar(req);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(s.getId()).toUri();
        return ResponseEntity.created(location).body(addLinks(SateliteResponse.from(s)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um satélite")
    public ResponseEntity<SateliteResponse> atualizar(@PathVariable UUID id, @Valid @RequestBody SateliteRequest req) {
        return ResponseEntity.ok(addLinks(SateliteResponse.from(sateliteService.atualizar(id, req))));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um satélite")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> remover(@PathVariable UUID id) {
        sateliteService.remover(id);
        return ResponseEntity.noContent().build();
    }

    private SateliteResponse addLinks(SateliteResponse s) {
        s.add(linkTo(methodOn(SateliteController.class).buscar(s.getId())).withSelfRel());
        s.add(linkTo(methodOn(SateliteController.class).listar(null, null, null, null)).withRel("satelites"));
        return s;
    }
}
