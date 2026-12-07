package br.org.cearp.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Cria ou atualiza o cardápio de uma data (hoje se a data não vier). */
public record CardapioRequest(
        LocalDate data,
        @NotBlank @Size(max = 500) String descricao,
        @Min(0) int refeicoesPlanejadas) {
}
