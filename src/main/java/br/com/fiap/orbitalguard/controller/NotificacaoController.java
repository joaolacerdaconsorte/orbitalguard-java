package br.com.fiap.orbitalguard.controller;

import br.com.fiap.orbitalguard.dto.NotificacaoRequest;
import br.com.fiap.orbitalguard.dto.NotificacaoResponse;
import br.com.fiap.orbitalguard.model.Notificacao;
import br.com.fiap.orbitalguard.service.NotificacaoService;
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
@RequestMapping(value = "/api/notificacoes", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Notificações", description = "Notificações de alertas enviadas aos usuários")
public class NotificacaoController {

    private final NotificacaoService notificacaoService;

    public NotificacaoController(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    @GetMapping
    @Operation(summary = "Lista notificações com paginação e filtros (usuário, enviada)")
    public ResponseEntity<Page<NotificacaoResponse>> listar(
            @RequestParam(required = false) UUID usuarioId,
            @RequestParam(required = false) Boolean enviada,
            @PageableDefault(size = 20, sort = "dataEnvio") Pageable pageable) {
        Page<NotificacaoResponse> page = notificacaoService.listar(usuarioId, enviada, pageable)
                .map(n -> addLinks(NotificacaoResponse.from(n)));
        return ResponseEntity.ok(page);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma notificação por ID")
    @ApiResponse(responseCode = "404", description = "Notificação não encontrada")
    public ResponseEntity<NotificacaoResponse> buscar(@PathVariable UUID id) {
        return ResponseEntity.ok(addLinks(NotificacaoResponse.from(notificacaoService.buscarPorId(id))));
    }

    @PostMapping
    @Operation(summary = "Cria uma notificação vinculada a um usuário e um alerta")
    @ApiResponse(responseCode = "201", description = "Notificação criada")
    public ResponseEntity<NotificacaoResponse> criar(@Valid @RequestBody NotificacaoRequest req) {
        Notificacao n = notificacaoService.criar(req);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(n.getId()).toUri();
        return ResponseEntity.created(location).body(addLinks(NotificacaoResponse.from(n)));
    }

    @PatchMapping("/{id}/marcar-enviada")
    @Operation(summary = "Marca a notificação como enviada (registra a data de envio)")
    public ResponseEntity<NotificacaoResponse> marcarEnviada(@PathVariable UUID id) {
        return ResponseEntity.ok(addLinks(NotificacaoResponse.from(notificacaoService.marcarEnviada(id))));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove uma notificação")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> remover(@PathVariable UUID id) {
        notificacaoService.remover(id);
        return ResponseEntity.noContent().build();
    }

    private NotificacaoResponse addLinks(NotificacaoResponse n) {
        n.add(linkTo(methodOn(NotificacaoController.class).buscar(n.getId())).withSelfRel());
        n.add(linkTo(methodOn(NotificacaoController.class).listar(null, null, null)).withRel("notificacoes"));
        if (Boolean.FALSE.equals(n.getEnviada())) {
            n.add(linkTo(methodOn(NotificacaoController.class).marcarEnviada(n.getId())).withRel("marcar-enviada"));
        }
        if (n.getAlertaId() != null) {
            n.add(linkTo(methodOn(AlertaController.class).buscar(n.getAlertaId())).withRel("alerta"));
        }
        return n;
    }
}
