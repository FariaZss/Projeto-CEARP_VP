package br.org.cearp.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Set;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import br.org.cearp.entity.Usuario;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;

/** Emite os JWT assinados com a chave privada RSA (privateKey.pem). */
@ApplicationScoped
public class TokenService {

    /** Papel usado só nas chamadas entre serviços feitas sem um usuário logado (reenvio agendado). */
    public static final String PAPEL_SERVICO = "SERVICO";

    @ConfigProperty(name = "mp.jwt.verify.issuer")
    String issuer;

    @ConfigProperty(name = "cearp.jwt.duracao", defaultValue = "PT8H")
    Duration duracao;

    public record TokenEmitido(String token, Instant expiraEm) {
    }

    public TokenEmitido gerarParaUsuario(Usuario usuario) {
        Instant expira = Instant.now().plus(duracao);
        String token = Jwt.issuer(issuer)
                .upn(usuario.email)
                .subject(String.valueOf(usuario.id))
                .claim("nome", usuario.nome)
                .groups(Set.of(usuario.perfil.name()))
                .expiresAt(expira.getEpochSecond())
                .sign();
        return new TokenEmitido(token, expira);
    }

    public String gerarParaServico() {
        return Jwt.issuer(issuer)
                .upn("usuarios-service")
                .groups(Set.of(PAPEL_SERVICO))
                .expiresIn(Duration.ofMinutes(5))
                .sign();
    }
}
