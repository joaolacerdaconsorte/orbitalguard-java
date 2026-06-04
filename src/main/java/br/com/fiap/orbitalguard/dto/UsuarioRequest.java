package br.com.fiap.orbitalguard.dto;

import br.com.fiap.orbitalguard.model.PerfilUsuario;
import br.com.fiap.orbitalguard.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(

        @NotBlank(message = "Username é obrigatório")
        @Size(min = 3, max = 50)
        String username,

        @NotBlank(message = "Password é obrigatório")
        @Size(min = 6, max = 100)
        String password,

        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 150)
        String nome,

        @NotBlank(message = "Email é obrigatório")
        @Email(message = "Email inválido")
        @Size(max = 200)
        String email,

        @NotNull(message = "Perfil é obrigatório")
        PerfilUsuario perfil,

        @NotNull(message = "Role é obrigatória")
        Role role
) {
}
