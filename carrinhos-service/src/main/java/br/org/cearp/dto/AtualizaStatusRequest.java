package br.org.cearp.dto;

import br.org.cearp.enums.SaudeCarrinho;
import br.org.cearp.enums.StatusCarrinho;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Devolução (DISPONIVEL) ou envio para manutenção (MANUTENCAO). Saúde e observação são opcionais. */
public record AtualizaStatusRequest(
        @NotNull StatusCarrinho status,
        SaudeCarrinho saude,
        @Size(max = 255) String observacao) {
}
