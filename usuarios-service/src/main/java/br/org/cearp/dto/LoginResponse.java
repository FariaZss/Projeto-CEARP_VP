package br.org.cearp.dto;

import java.time.Instant;

import br.org.cearp.enums.Perfil;

public record LoginResponse(String token, String tipo, Instant expiraEm, String nome, Perfil perfil) {
}
