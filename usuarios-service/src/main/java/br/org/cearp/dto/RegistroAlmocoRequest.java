package br.org.cearp.dto;

import java.time.LocalDate;

/** Corpo enviado ao almoco-service em PUT /almoco/atualiza_visitantes. */
public record RegistroAlmocoRequest(Long visitanteId, LocalDate data, int quantidade) {
}
