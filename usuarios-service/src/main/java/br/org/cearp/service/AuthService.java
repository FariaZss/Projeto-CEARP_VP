package br.org.cearp.service;

import br.org.cearp.dto.LoginRequest;
import br.org.cearp.dto.LoginResponse;
import br.org.cearp.entity.Usuario;
import br.org.cearp.exception.ApiException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class AuthService {

    @Inject
    SenhaService senhaService;

    @Inject
    TokenService tokenService;

    @Transactional
    public LoginResponse login(LoginRequest req) {
        Usuario usuario = Usuario.buscarPorEmail(req.email())
                .filter(u -> u.ativo)
                .filter(u -> senhaService.confere(req.senha(), u.senha))
                .orElseThrow(() -> new ApiException(401, "Email ou senha inválidos"));
        TokenService.TokenEmitido t = tokenService.gerarParaUsuario(usuario);
        return new LoginResponse(t.token(), "Bearer", t.expiraEm(), usuario.nome, usuario.perfil);
    }
}
