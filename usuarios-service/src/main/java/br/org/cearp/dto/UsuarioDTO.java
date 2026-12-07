package br.org.cearp.dto;

import br.org.cearp.entity.Usuario;
import br.org.cearp.enums.Perfil;

/** Usuário sem a senha. */
public record UsuarioDTO(Long id, String nome, String email, Perfil perfil, boolean ativo) {

    public static UsuarioDTO de(Usuario u) {
        return new UsuarioDTO(u.id, u.nome, u.email, u.perfil, u.ativo);
    }
}
