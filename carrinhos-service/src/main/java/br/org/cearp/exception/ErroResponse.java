package br.org.cearp.exception;

/** Formato único de erro devolvido por todos os serviços. */
public record ErroResponse(int codigo, String mensagem) {
}
