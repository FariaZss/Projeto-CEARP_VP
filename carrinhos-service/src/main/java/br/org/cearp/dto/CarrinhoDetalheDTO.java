package br.org.cearp.dto;

/** Carrinho com o empréstimo ativo, quando houver. */
public record CarrinhoDetalheDTO(CarrinhoDTO carrinho, EmprestimoDTO emprestimoAtivo) {
}
