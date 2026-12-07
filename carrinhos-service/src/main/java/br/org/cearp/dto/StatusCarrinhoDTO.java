package br.org.cearp.dto;

import br.org.cearp.enums.StatusCarrinho;

public record StatusCarrinhoDTO(Long id, String codigoIdentificacao, StatusCarrinho status) {
}
