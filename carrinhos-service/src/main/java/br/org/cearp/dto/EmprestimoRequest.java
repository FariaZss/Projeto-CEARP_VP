package br.org.cearp.dto;

import jakarta.validation.constraints.NotNull;

public record EmprestimoRequest(@NotNull Long carrinhoId, @NotNull Long visitanteId) {
}
