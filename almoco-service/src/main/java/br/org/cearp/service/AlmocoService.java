package br.org.cearp.service;

import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import br.org.cearp.dto.AtualizaVisitantesDTO;
import br.org.cearp.dto.AtualizaVisitantesRequest;
import br.org.cearp.dto.CardapioDTO;
import br.org.cearp.dto.CardapioRequest;
import br.org.cearp.dto.QuantidadeDiaDTO;
import br.org.cearp.entity.Cardapio;
import br.org.cearp.entity.RegistroAlmoco;
import br.org.cearp.exception.ApiException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

/** Regras da Cozinha Solidária: cardápio do dia e contagem de refeições. */
@ApplicationScoped
public class AlmocoService {

    public CardapioDTO cardapio(LocalDate data) {
        return Cardapio.doDia(data).map(CardapioDTO::de)
                .orElseThrow(() -> ApiException.naoEncontrado("Não há cardápio cadastrado para " + data));
    }

    /** Cria o cardápio da data ou atualiza o existente (upsert). */
    @Transactional
    public CardapioDTO salvarCardapio(CardapioRequest req) {
        LocalDate data = req.data() != null ? req.data() : LocalDate.now();
        Cardapio c = Cardapio.doDia(data).orElseGet(() -> {
            Cardapio novo = new Cardapio();
            novo.data = data;
            return novo;
        });
        c.descricao = req.descricao().trim();
        c.refeicoesPlanejadas = req.refeicoesPlanejadas();
        if (c.id == null) {
            c.persist();
        }
        return CardapioDTO.de(c);
    }

    @Transactional
    public QuantidadeDiaDTO quantidadePorDia(LocalDate data) {
        long servidas = RegistroAlmoco.totalServido(data);
        Optional<Cardapio> cardapio = Cardapio.doDia(data);
        Integer planejadas = cardapio.map(c -> c.refeicoesPlanejadas).orElse(null);
        Integer restantes = planejadas == null ? null : (int) Math.max(0, planejadas - servidas);
        return new QuantidadeDiaDTO(data, servidas, planejadas, restantes);
    }

    /** Registro já gravado para o visitante no dia (usado quando a chave única barra um duplicado). */
    @Transactional
    public AtualizaVisitantesDTO registroExistente(AtualizaVisitantesRequest req) {
        LocalDate data = req.data() != null ? req.data() : LocalDate.now();
        RegistroAlmoco r = RegistroAlmoco.doVisitanteNoDia(req.visitanteId(), data)
                .orElseThrow(() -> ApiException.conflito("Almoço do visitante " + req.visitanteId()
                        + " em " + data + " está sendo registrado, tente de novo"));
        return new AtualizaVisitantesDTO(r.id, data, false, RegistroAlmoco.totalServido(data));
    }

    /** true se a exceção (ou alguma causa dela) é violação de chave única do MySQL. */
    public static boolean isDuplicidade(Throwable e) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (t instanceof SQLIntegrityConstraintViolationException) {
                return true;
            }
            if (t.getCause() == t) {
                break;
            }
        }
        return false;
    }

    /**
     * Soma refeições servidas. Chamado pelo usuarios-service a cada pedido de almoço
     * (e pelo reenvio de pendências). É idempotente por visitante e dia, então um
     * retry do Fault Tolerance nunca conta o mesmo almoço duas vezes.
     */
    @Transactional
    public AtualizaVisitantesDTO registrar(AtualizaVisitantesRequest req) {
        LocalDate data = req.data() != null ? req.data() : LocalDate.now();
        int quantidade = req.quantidade() != null ? req.quantidade() : 1;
        if (req.visitanteId() != null) {
            if (quantidade != 1) {
                throw ApiException.requisicaoInvalida("quantidade: com visitanteId a quantidade é sempre 1");
            }
            Optional<RegistroAlmoco> existente = RegistroAlmoco.doVisitanteNoDia(req.visitanteId(), data);
            if (existente.isPresent()) {
                return new AtualizaVisitantesDTO(existente.get().id, data, false, RegistroAlmoco.totalServido(data));
            }
        }
        RegistroAlmoco r = new RegistroAlmoco();
        r.visitanteId = req.visitanteId();
        r.quantidadeServida = quantidade;
        r.dataHora = data.equals(LocalDate.now()) ? LocalDateTime.now() : data.atTime(12, 0);
        r.cardapio = Cardapio.doDia(data).orElse(null);
        r.persistAndFlush();
        return new AtualizaVisitantesDTO(r.id, data, true, RegistroAlmoco.totalServido(data));
    }
}
