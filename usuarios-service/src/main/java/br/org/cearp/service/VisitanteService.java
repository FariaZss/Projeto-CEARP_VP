package br.org.cearp.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import br.org.cearp.dto.AcessoDTO;
import br.org.cearp.dto.AcessoRequest;
import br.org.cearp.dto.VisitanteDTO;
import br.org.cearp.dto.VisitanteRequest;
import br.org.cearp.entity.RegistroAcesso;
import br.org.cearp.entity.SolicitacaoAlmoco;
import br.org.cearp.entity.Visitante;
import br.org.cearp.enums.StatusVisitante;
import br.org.cearp.enums.TipoAcesso;
import br.org.cearp.exception.ApiException;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

/** Regras de catadores e visitantes: cadastro, portaria e pedido de almoço. */
@ApplicationScoped
public class VisitanteService {

    @Transactional
    public VisitanteDTO cadastrar(VisitanteRequest req) {
        String documento = req.cpfRg().trim();
        Visitante.buscarPorDocumento(documento).ifPresent(v -> {
            throw ApiException.conflito("Já existe visitante com o documento " + documento);
        });
        Visitante v = new Visitante();
        v.nome = req.nome().trim();
        v.cpfRg = documento;
        v.tipo = req.tipo();
        v.status = StatusVisitante.ATIVO;
        v.dataCadastro = LocalDate.now();
        v.persist();
        return VisitanteDTO.de(v);
    }

    @Transactional
    public VisitanteDTO alterarStatus(Long id, StatusVisitante status) {
        Visitante v = buscar(id);
        v.status = status;
        return VisitanteDTO.de(v);
    }

    @Transactional
    public AcessoDTO registrarAcesso(AcessoRequest req) {
        Visitante v = buscar(req.visitanteId());
        if (req.tipoAcesso() == TipoAcesso.ENTRADA && !v.isAtivo()) {
            throw ApiException.conflito("Entrada não permitida: visitante está " + v.status);
        }
        RegistroAcesso r = new RegistroAcesso();
        r.visitante = v;
        r.tipoAcesso = req.tipoAcesso();
        r.dataHora = LocalDateTime.now();
        r.persist();
        return AcessoDTO.de(r);
    }

    public VisitanteDTO info(Long id) {
        return VisitanteDTO.de(buscar(id));
    }

    public List<VisitanteDTO> listarTodos() {
        return Visitante.<Visitante>listAll(Sort.by("nome")).stream().map(VisitanteDTO::de).toList();
    }

    public List<AcessoDTO> listarAcessosPorDia(LocalDate dia) {
        return RegistroAcesso.listarPorDia(dia).stream().map(AcessoDTO::de).toList();
    }

    /** Grava o pedido de almoço do dia (ainda não sincronizado com o almoco-service). */
    @Transactional
    public SolicitacaoAlmoco registrarSolicitacaoAlmoco(Long visitanteId) {
        Visitante v = buscar(visitanteId);
        if (!v.isAtivo()) {
            throw ApiException.conflito("Almoço não permitido: visitante está " + v.status);
        }
        LocalDate hoje = LocalDate.now();
        if (SolicitacaoAlmoco.existe(visitanteId, hoje)) {
            throw ApiException.conflito("Visitante " + visitanteId + " já pediu almoço hoje");
        }
        SolicitacaoAlmoco s = new SolicitacaoAlmoco();
        s.visitante = v;
        s.data = hoje;
        s.sincronizado = false;
        s.persist();
        return s;
    }

    @Transactional
    public void marcarSincronizada(Long solicitacaoId) {
        SolicitacaoAlmoco.<SolicitacaoAlmoco>findByIdOptional(solicitacaoId)
                .ifPresent(s -> s.sincronizado = true);
    }

    @Transactional
    public List<PendenciaAlmoco> listarPendencias(int limite) {
        return SolicitacaoAlmoco.pendentes(limite).stream()
                .map(s -> new PendenciaAlmoco(s.id, s.visitante.id, s.data))
                .toList();
    }

    /** Dados mínimos de um pedido pendente, para reenviar fora da transação. */
    public record PendenciaAlmoco(Long solicitacaoId, Long visitanteId, LocalDate data) {
    }

    private Visitante buscar(Long id) {
        return Visitante.<Visitante>findByIdOptional(id)
                .orElseThrow(() -> ApiException.naoEncontrado("Visitante " + id + " não encontrado"));
    }
}
