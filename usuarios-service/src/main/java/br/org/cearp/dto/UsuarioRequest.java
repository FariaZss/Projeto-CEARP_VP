package br.org.cearp.dto;

import br.org.cearp.enums.Perfil;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Cadastro de usuário. Na atualização, senha em branco mantém a senha atual. */
public record UsuarioRequest(
        @NotBlank @Size(max = 120) String nome,
        @NotBlank @Email @Size(max = 160) String email,
        @Size(min = 6, max = 72) String senha,
        @NotNull Perfil perfil,
        Boolean ativo) {
}
