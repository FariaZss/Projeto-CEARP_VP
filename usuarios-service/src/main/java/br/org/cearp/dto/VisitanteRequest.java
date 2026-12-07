package br.org.cearp.dto;

import br.org.cearp.enums.TipoVisitante;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record VisitanteRequest(
        @NotBlank @Size(max = 120) String nome,
        @NotBlank @Size(max = 20) String cpfRg,
        @NotNull TipoVisitante tipo) {
}
