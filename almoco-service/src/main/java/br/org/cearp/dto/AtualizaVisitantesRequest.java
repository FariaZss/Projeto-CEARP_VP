package br.org.cearp.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * Corpo de PUT /almoco/atualiza_visitantes. Com visitanteId é idempotente (um
 * almoço por visitante por dia); sem visitanteId é contagem avulsa.
 */
public record AtualizaVisitantesRequest(
        Long visitanteId,
        LocalDate data,
        @Min(1) @Max(500) Integer quantidade) {
}
