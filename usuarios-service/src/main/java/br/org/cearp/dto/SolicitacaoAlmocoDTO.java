package br.org.cearp.dto;

import java.time.LocalDate;

/**
 * Resposta do pedido de almoço. sincronizado=false significa que o almoco-service
 * estava fora do ar: o pedido ficou salvo e será reenviado automaticamente.
 */
public record SolicitacaoAlmocoDTO(Long id, Long visitanteId, LocalDate data, boolean sincronizado,
        String mensagem) {
}
