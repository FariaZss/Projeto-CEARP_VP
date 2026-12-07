package br.org.cearp.dto;

import jakarta.validation.constraints.NotNull;

public record SolicitacaoAlmocoRequest(@NotNull Long visitanteId) {
}
