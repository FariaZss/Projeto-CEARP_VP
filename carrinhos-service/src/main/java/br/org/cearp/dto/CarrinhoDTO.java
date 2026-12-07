package br.org.cearp.dto;

import br.org.cearp.entity.Carrinho;
import br.org.cearp.enums.SaudeCarrinho;
import br.org.cearp.enums.StatusCarrinho;

public record CarrinhoDTO(Long id, String codigoIdentificacao, StatusCarrinho status, SaudeCarrinho saude,
        String observacao) {

    public static CarrinhoDTO de(Carrinho c) {
        return new CarrinhoDTO(c.id, c.codigoIdentificacao, c.status, c.saude, c.observacao);
    }
}
