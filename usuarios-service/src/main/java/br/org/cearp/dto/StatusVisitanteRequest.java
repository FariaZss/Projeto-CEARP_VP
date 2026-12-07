package br.org.cearp.dto;

import br.org.cearp.enums.StatusVisitante;
import jakarta.validation.constraints.NotNull;

public record StatusVisitanteRequest(@NotNull StatusVisitante status) {
}
