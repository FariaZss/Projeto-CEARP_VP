package br.org.cearp.dto;

import java.time.LocalDate;

import br.org.cearp.entity.Visitante;
import br.org.cearp.enums.StatusVisitante;
import br.org.cearp.enums.TipoVisitante;

public record VisitanteDTO(Long id, String nome, String cpfRg, TipoVisitante tipo,
        StatusVisitante status, LocalDate dataCadastro) {

    public static VisitanteDTO de(Visitante v) {
        return new VisitanteDTO(v.id, v.nome, v.cpfRg, v.tipo, v.status, v.dataCadastro);
    }
}
