package br.org.cearp.dto;

import java.time.LocalDate;

/** Total servido e planejado numa data. planejadas é null quando não há cardápio cadastrado. */
public record QuantidadeDiaDTO(LocalDate data, long servidas, Integer planejadas, Integer restantes) {
}
