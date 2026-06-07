package br.com.fiap.orbitalguard.controller;

import br.com.fiap.orbitalguard.dto.RegiaoResponse;
import br.com.fiap.orbitalguard.dto.UsuarioRequest;
import br.com.fiap.orbitalguard.dto.UsuarioResponse;
import br.com.fiap.orbitalguard.model.PerfilUsuario;
import br.com.fiap.orbitalguard.model.Usuario;
import br.com.fiap.orbitalguard.service.UsuarioService;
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
import java.util.List;
import java.util.UUID;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping(value = "/api/usuarios", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Usuários", description = "Gestão de usuários e regiões monitoradas (associação N:N)")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    @Operation(summary = "Lista usuários com paginação e filtros (nome, perfil)")
    public ResponseEntity<Page<UsuarioResponse>> listar(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) PerfilUsuario perfil,
            @PageableDefault(size = 20, sort = "username") Pageable pageable) {
        Page<UsuarioResponse> page = usuarioService.listar(nome, perfil, pageable)
                .map(u -> addLinks(UsuarioResponse.from(u)));
        return ResponseEntity.ok(page);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um usuário por ID")
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    public ResponseEntity<UsuarioResponse> buscar(@PathVariable UUID id) {
        return ResponseEntity.ok(addLinks(UsuarioResponse.from(usuarioService.buscarPorId(id))));
    }

    @PostMapping
    @Operation(summary = "Cadastra um novo usuário")
    @ApiResponse(responseCode = "201", description = "Usuário criado")
    public ResponseEntity<UsuarioResponse> criar(@Valid @RequestBody UsuarioRequest req) {
        Usuario u = usuarioService.criar(req);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(u.getId()).toUri();
        return ResponseEntity.created(location).body(addLinks(UsuarioResponse.from(u)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um usuário")
    public ResponseEntity<UsuarioResponse> atualizar(@PathVariable UUID id, @Valid @RequestBody UsuarioRequest req) {
        return ResponseEntity.ok(addLinks(UsuarioResponse.from(usuarioService.atualizar(id, req))));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um usuário")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> remover(@PathVariable UUID id) {
        usuarioService.remover(id);
        return ResponseEntity.noContent().build();
    }

    // --- Associação N:N: regiões monitoradas pelo usuário ---

    @GetMapping("/{id}/monitoramentos")
    @Operation(summary = "Lista as regiões monitoradas pelo usuário")
    public ResponseEntity<List<RegiaoResponse>> regioesMonitoradas(@PathVariable UUID id) {
        List<RegiaoResponse> regioes = usuarioService.regioesMonitoradas(id).stream()
                .map(m -> RegiaoResponse.from(m.getRegiao()))
                .toList();
        return ResponseEntity.ok(regioes);
    }

    @PostMapping("/{id}/monitoramentos/{regiaoId}")
    @Operation(summary = "Passa a monitorar uma região (cria a associação N:N)")
    @ApiResponse(responseCode = "201", description = "Monitoramento criado")
    public ResponseEntity<RegiaoResponse> monitorar(@PathVariable UUID id, @PathVariable UUID regiaoId) {
        var monitoramento = usuarioService.monitorarRegiao(id, regiaoId);
        return ResponseEntity.status(201).body(RegiaoResponse.from(monitoramento.getRegiao()));
    }

    @DeleteMapping("/{id}/monitoramentos/{regiaoId}")
    @Operation(summary = "Deixa de monitorar uma região")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> deixarDeMonitorar(@PathVariable UUID id, @PathVariable UUID regiaoId) {
        usuarioService.deixarDeMonitorar(id, regiaoId);
        return ResponseEntity.noContent().build();
    }

    private UsuarioResponse addLinks(UsuarioResponse u) {
        u.add(linkTo(methodOn(UsuarioController.class).buscar(u.getId())).withSelfRel());
        u.add(linkTo(methodOn(UsuarioController.class).listar(null, null, null)).withRel("usuarios"));
        u.add(linkTo(methodOn(UsuarioController.class).regioesMonitoradas(u.getId())).withRel("monitoramentos"));
        return u;
    }
}
