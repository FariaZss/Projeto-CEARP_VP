package br.org.cearp.dto;

import java.time.LocalDateTime;

import br.org.cearp.entity.Emprestimo;
import br.org.cearp.enums.StatusEmprestimo;

public record EmprestimoDTO(Long id, Long carrinhoId, Long visitanteId, LocalDateTime dataRetirada,
        LocalDateTime dataDevolucao, StatusEmprestimo status) {

    public static EmprestimoDTO de(Emprestimo e) {
        return new EmprestimoDTO(e.id, e.carrinho.id, e.visitanteId, e.dataRetirada, e.dataDevolucao, e.status);
    }
}
