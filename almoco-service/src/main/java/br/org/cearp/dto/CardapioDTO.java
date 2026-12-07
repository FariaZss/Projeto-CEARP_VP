package br.org.cearp.dto;

import java.time.LocalDate;

import br.org.cearp.entity.Cardapio;

public record CardapioDTO(Long id, LocalDate data, String descricao, int refeicoesPlanejadas) {

    public static CardapioDTO de(Cardapio c) {
        return new CardapioDTO(c.id, c.data, c.descricao, c.refeicoesPlanejadas);
    }
}
