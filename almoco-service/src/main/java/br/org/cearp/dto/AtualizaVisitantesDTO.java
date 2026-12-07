package br.org.cearp.dto;

import java.time.LocalDate;

/** novo=false quando o mesmo visitante já estava registrado no dia (reenvio repetido). */
public record AtualizaVisitantesDTO(Long registroId, LocalDate data, boolean novo, long totalServido) {
}
