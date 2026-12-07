package br.org.cearp.service;

import java.time.LocalDateTime;

import br.org.cearp.dto.EmprestimoDTO;
import br.org.cearp.entity.Carrinho;
import br.org.cearp.entity.Emprestimo;
import br.org.cearp.enums.StatusCarrinho;
import br.org.cearp.enums.StatusEmprestimo;
import br.org.cearp.exception.ApiException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

/** Parte transacional do empréstimo (separada para a transação ficar curta). */
@ApplicationScoped
public class EmprestimoRepositorio {

    @Transactional
    public EmprestimoDTO gravarEmprestimo(Long carrinhoId, Long visitanteId) {
        Carrinho c = Carrinho.buscarParaAtualizar(carrinhoId)
                .orElseThrow(() -> ApiException.naoEncontrado("Carrinho " + carrinhoId + " não encontrado"));
        if (c.status != StatusCarrinho.DISPONIVEL) {
            throw ApiException.conflito("Carrinho " + c.codigoIdentificacao + " não está disponível (" + c.status + ")");
        }
        if (Emprestimo.visitanteTemEmprestimoAtivo(visitanteId)) {
            throw ApiException.conflito("Catador " + visitanteId + " já tem um carrinho emprestado");
        }
        Emprestimo e = new Emprestimo();
        e.carrinho = c;
        e.visitanteId = visitanteId;
        e.dataRetirada = LocalDateTime.now();
        e.status = StatusEmprestimo.ATIVO;
        e.persist();
        c.status = StatusCarrinho.EMPRESTADO;
        return EmprestimoDTO.de(e);
    }
}
