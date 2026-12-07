package br.org.cearp.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Resposta de GET /visitantes/info/{id} do usuarios-service. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record VisitanteDTO(Long id, String nome, String cpfRg, String tipo, String status, LocalDate dataCadastro) {

    public boolean isCatadorAtivo() {
        return "CATADOR".equals(tipo) && "ATIVO".equals(status);
    }
}
