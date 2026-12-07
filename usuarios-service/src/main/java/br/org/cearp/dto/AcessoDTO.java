package br.org.cearp.dto;

import java.time.LocalDateTime;

import br.org.cearp.entity.RegistroAcesso;
import br.org.cearp.enums.TipoAcesso;

public record AcessoDTO(Long id, Long visitanteId, String nomeVisitante, LocalDateTime dataHora,
        TipoAcesso tipoAcesso) {

    public static AcessoDTO de(RegistroAcesso r) {
        return new AcessoDTO(r.id, r.visitante.id, r.visitante.nome, r.dataHora, r.tipoAcesso);
    }
}
