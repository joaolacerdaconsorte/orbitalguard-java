package br.com.fiap.orbitalguard.service;

import br.com.fiap.orbitalguard.dto.UsuarioRequest;
import br.com.fiap.orbitalguard.exception.BusinessException;
import br.com.fiap.orbitalguard.exception.ResourceNotFoundException;
import br.com.fiap.orbitalguard.model.MonitoramentoRegiao;
import br.com.fiap.orbitalguard.model.PerfilUsuario;
import br.com.fiap.orbitalguard.model.Regiao;
import br.com.fiap.orbitalguard.model.Usuario;
import br.com.fiap.orbitalguard.repository.MonitoramentoRegiaoRepository;
import br.com.fiap.orbitalguard.repository.RegiaoRepository;
import br.com.fiap.orbitalguard.repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RegiaoRepository regiaoRepository;
    private final MonitoramentoRegiaoRepository monitoramentoRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          RegiaoRepository regiaoRepository,
                          MonitoramentoRegiaoRepository monitoramentoRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.regiaoRepository = regiaoRepository;
        this.monitoramentoRepository = monitoramentoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public Page<Usuario> listar(String nome, PerfilUsuario perfil, Pageable pageable) {
        return usuarioRepository.search(nome, perfil, pageable);
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorId(UUID id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", id));
    }

    public Usuario criar(UsuarioRequest req) {
        if (usuarioRepository.existsByUsername(req.username())) {
            throw new BusinessException("Username já cadastrado: " + req.username());
        }
        if (usuarioRepository.existsByEmail(req.email())) {
            throw new BusinessException("Email já cadastrado: " + req.email());
        }
        Usuario u = new Usuario(
                req.username(),
                passwordEncoder.encode(req.password()),
                req.role(),
                req.nome(),
                req.email(),
                req.perfil()
        );
        return usuarioRepository.save(u);
    }

    public Usuario atualizar(UUID id, UsuarioRequest req) {
        Usuario u = buscarPorId(id);
        u.setNome(req.nome());
        u.setEmail(req.email());
        u.setPerfil(req.perfil());
        u.setRole(req.role());
        if (req.password() != null && !req.password().isBlank()) {
            u.setPasswordHash(passwordEncoder.encode(req.password()));
        }
        return usuarioRepository.save(u);
    }

    public void remover(UUID id) {
        Usuario u = buscarPorId(id);
        usuarioRepository.delete(u);
    }

    // --- Associação N:N (usuário monitora regiões) ---

    public MonitoramentoRegiao monitorarRegiao(UUID usuarioId, UUID regiaoId) {
        Usuario u = buscarPorId(usuarioId);
        Regiao r = regiaoRepository.findById(regiaoId)
                .orElseThrow(() -> new ResourceNotFoundException("Região", regiaoId));
        return monitoramentoRepository.save(new MonitoramentoRegiao(u, r));
    }

    @Transactional(readOnly = true)
    public List<MonitoramentoRegiao> regioesMonitoradas(UUID usuarioId) {
        buscarPorId(usuarioId);
        return monitoramentoRepository.findByUsuarioId(usuarioId);
    }

    public void deixarDeMonitorar(UUID usuarioId, UUID regiaoId) {
        MonitoramentoRegiao mr = monitoramentoRepository.findByUsuarioId(usuarioId).stream()
                .filter(m -> m.getRegiao().getId().equals(regiaoId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Monitoramento (usuário %s / região %s)".formatted(usuarioId, regiaoId), regiaoId));
        monitoramentoRepository.delete(mr);
    }
}
