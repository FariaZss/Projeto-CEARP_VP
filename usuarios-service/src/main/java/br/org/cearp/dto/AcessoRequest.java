package br.org.cearp.dto;

import br.org.cearp.enums.TipoAcesso;
import jakarta.validation.constraints.NotNull;

public record AcessoRequest(@NotNull Long visitanteId, @NotNull TipoAcesso tipoAcesso) {
}
