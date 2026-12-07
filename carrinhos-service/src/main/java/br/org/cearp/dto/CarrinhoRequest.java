package br.org.cearp.dto;

import br.org.cearp.enums.SaudeCarrinho;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CarrinhoRequest(
        @NotBlank @Size(max = 30) String codigoIdentificacao,
        @NotNull SaudeCarrinho saude,
        @Size(max = 255) String observacao) {
}
