package br.com.fiap.orbitalguard.dto;

import br.com.fiap.orbitalguard.model.PerfilUsuario;
import br.com.fiap.orbitalguard.model.Role;
import br.com.fiap.orbitalguard.model.Usuario;
import org.springframework.hateoas.RepresentationModel;

import java.time.LocalDate;
import java.util.UUID;

public class UsuarioResponse extends RepresentationModel<UsuarioResponse> {

    private final UUID id;
    private final String username;
    private final String nome;
    private final String email;
    private final PerfilUsuario perfil;
    private final Role role;
    private final Boolean ativo;
    private final LocalDate dataCadastro;

    public UsuarioResponse(UUID id, String username, String nome, String email,
                           PerfilUsuario perfil, Role role, Boolean ativo, LocalDate dataCadastro) {
        this.id = id;
        this.username = username;
        this.nome = nome;
        this.email = email;
        this.perfil = perfil;
        this.role = role;
        this.ativo = ativo;
        this.dataCadastro = dataCadastro;
    }

    public static UsuarioResponse from(Usuario u) {
        return new UsuarioResponse(
                u.getId(),
                u.getUsername(),
                u.getNome(),
                u.getEmail(),
                u.getPerfil(),
                u.getRole(),
                u.getAtivo(),
                u.getDataCadastro()
        );
    }

    public UUID getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public PerfilUsuario getPerfil() {
        return perfil;
    }

    public Role getRole() {
        return role;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public LocalDate getDataCadastro() {
        return dataCadastro;
    }
}
