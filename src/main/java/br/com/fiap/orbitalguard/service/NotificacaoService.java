package br.com.fiap.orbitalguard.service;

import br.com.fiap.orbitalguard.dto.NotificacaoRequest;
import br.com.fiap.orbitalguard.exception.ResourceNotFoundException;
import br.com.fiap.orbitalguard.model.Alerta;
import br.com.fiap.orbitalguard.model.Notificacao;
import br.com.fiap.orbitalguard.model.Usuario;
import br.com.fiap.orbitalguard.repository.AlertaRepository;
import br.com.fiap.orbitalguard.repository.NotificacaoRepository;
import br.com.fiap.orbitalguard.repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Transactional
public class NotificacaoService {

    private final NotificacaoRepository notificacaoRepository;
    private final UsuarioRepository usuarioRepository;
    private final AlertaRepository alertaRepository;

    public NotificacaoService(NotificacaoRepository notificacaoRepository,
                              UsuarioRepository usuarioRepository,
                              AlertaRepository alertaRepository) {
        this.notificacaoRepository = notificacaoRepository;
        this.usuarioRepository = usuarioRepository;
        this.alertaRepository = alertaRepository;
    }

    @Transactional(readOnly = true)
    public Page<Notificacao> listar(UUID usuarioId, Boolean enviada, Pageable pageable) {
        return notificacaoRepository.search(usuarioId, enviada, pageable);
    }

    @Transactional(readOnly = true)
    public Notificacao buscarPorId(UUID id) {
        return notificacaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notificação", id));
    }

    public Notificacao criar(NotificacaoRequest req) {
        Usuario usuario = usuarioRepository.findById(req.usuarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", req.usuarioId()));
        Alerta alerta = alertaRepository.findById(req.alertaId())
                .orElseThrow(() -> new ResourceNotFoundException("Alerta", req.alertaId()));
        Notificacao n = new Notificacao(req.mensagem(), req.canal(), usuario, alerta);
        return notificacaoRepository.save(n);
    }

    public Notificacao marcarEnviada(UUID id) {
        Notificacao n = buscarPorId(id);
        n.setEnviada(true);
        n.setDataEnvio(LocalDateTime.now());
        return notificacaoRepository.save(n);
    }

    public void remover(UUID id) {
        Notificacao n = buscarPorId(id);
        notificacaoRepository.delete(n);
    }
}
