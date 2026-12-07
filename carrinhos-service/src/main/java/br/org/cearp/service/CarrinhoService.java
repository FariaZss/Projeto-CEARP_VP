package br.org.cearp.service;

import java.time.LocalDateTime;
import java.util.List;

import br.org.cearp.dto.AtualizaStatusRequest;
import br.org.cearp.dto.CarrinhoDTO;
import br.org.cearp.dto.CarrinhoDetalheDTO;
import br.org.cearp.dto.CarrinhoRequest;
import br.org.cearp.dto.EmprestimoDTO;
import br.org.cearp.dto.EmprestimoRequest;
import br.org.cearp.dto.StatusCarrinhoDTO;
import br.org.cearp.dto.VisitanteDTO;
import br.org.cearp.entity.Carrinho;
import br.org.cearp.entity.Emprestimo;
import br.org.cearp.enums.StatusCarrinho;
import br.org.cearp.enums.StatusEmprestimo;
import br.org.cearp.exception.ApiException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

/** Regras de carrinhos e empréstimos. */
@ApplicationScoped
public class CarrinhoService {

    @Inject
    ValidacaoCatadorService validacaoCatador;

    @Inject
    EmprestimoRepositorio emprestimoRepositorio;

    @Transactional
    public CarrinhoDTO cadastrar(CarrinhoRequest req) {
        String codigo = req.codigoIdentificacao().trim();
        Carrinho.buscarPorCodigo(codigo).ifPresent(c -> {
            throw ApiException.conflito("Já existe carrinho com o código " + codigo);
        });
        Carrinho c = new Carrinho();
        c.codigoIdentificacao = codigo;
        c.saude = req.saude();
        c.observacao = req.observacao();
        c.status = StatusCarrinho.DISPONIVEL;
        c.persist();
        return CarrinhoDTO.de(c);
    }

    @Transactional
    public CarrinhoDTO atualizar(Long id, CarrinhoRequest req) {
        Carrinho c = buscar(id);
        String codigo = req.codigoIdentificacao().trim();
        Carrinho.buscarPorCodigo(codigo).filter(outro -> !outro.id.equals(id)).ifPresent(outro -> {
            throw ApiException.conflito("Já existe carrinho com o código " + codigo);
        });
        c.codigoIdentificacao = codigo;
        c.saude = req.saude();
        c.observacao = req.observacao();
        return CarrinhoDTO.de(c);
    }

    public StatusCarrinhoDTO status(Long id) {
        Carrinho c = buscar(id);
        return new StatusCarrinhoDTO(c.id, c.codigoIdentificacao, c.status);
    }

    @Transactional
    public CarrinhoDetalheDTO detalhar(Long id) {
        Carrinho c = buscar(id);
        EmprestimoDTO ativo = Emprestimo.ativoDoCarrinho(id).map(EmprestimoDTO::de).orElse(null);
        return new CarrinhoDetalheDTO(CarrinhoDTO.de(c), ativo);
    }

    public List<CarrinhoDTO> listar(StatusCarrinho status) {
        return Carrinho.listar(status).stream().map(CarrinhoDTO::de).toList();
    }

    /**
     * Empresta um carrinho. A consulta ao usuarios-service acontece ANTES de abrir a
     * transação, para não segurar conexão do banco enquanto espera a rede.
     */
    public EmprestimoDTO emprestar(EmprestimoRequest req) {
        Carrinho carrinho = buscar(req.carrinhoId());
        if (carrinho.status != StatusCarrinho.DISPONIVEL) {
            throw ApiException.conflito("Carrinho " + carrinho.codigoIdentificacao + " não está disponível ("
                    + carrinho.status + ")");
        }
        VisitanteDTO visitante = validacaoCatador.buscarVisitante(req.visitanteId());
        if (!visitante.isCatadorAtivo()) {
            throw ApiException.conflito("Só catadores ativos podem pegar carrinho (visitante é "
                    + visitante.tipo() + ", status " + visitante.status() + ")");
        }
        return emprestimoRepositorio.gravarEmprestimo(req.carrinhoId(), req.visitanteId());
    }

    @Transactional
    public CarrinhoDTO atualizarStatus(Long id, AtualizaStatusRequest req) {
        if (req.status() == StatusCarrinho.EMPRESTADO) {
            throw ApiException.requisicaoInvalida("status: use POST /carrinhos/empresta_carrinho para emprestar");
        }
        Carrinho c = Carrinho.buscarParaAtualizar(id)
                .orElseThrow(() -> ApiException.naoEncontrado("Carrinho " + id + " não encontrado"));
        Emprestimo.ativoDoCarrinho(id).ifPresent(e -> {
            e.status = StatusEmprestimo.DEVOLVIDO;
            e.dataDevolucao = LocalDateTime.now();
        });
        c.status = req.status();
        if (req.saude() != null) {
            c.saude = req.saude();
        }
        if (req.observacao() != null) {
            c.observacao = req.observacao();
        }
        return CarrinhoDTO.de(c);
    }

    private Carrinho buscar(Long id) {
        return Carrinho.<Carrinho>findByIdOptional(id)
                .orElseThrow(() -> ApiException.naoEncontrado("Carrinho " + id + " não encontrado"));
    }
}
