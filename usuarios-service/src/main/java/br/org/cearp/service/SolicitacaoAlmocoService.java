package br.org.cearp.service;

import br.org.cearp.dto.SolicitacaoAlmocoDTO;
import br.org.cearp.entity.SolicitacaoAlmoco;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * Orquestra o pedido de almoço: grava no banco local (transação curta), avisa o
 * almoco-service fora da transação e marca como sincronizado se deu certo.
 */
@ApplicationScoped
public class SolicitacaoAlmocoService {

    @Inject
    VisitanteService visitanteService;

    @Inject
    AlmocoGateway almocoGateway;

    @Inject
    EnviosAlmocoEmAndamento enviosEmAndamento;

    public SolicitacaoAlmocoDTO solicitar(Long visitanteId) {
        SolicitacaoAlmoco s = visitanteService.registrarSolicitacaoAlmoco(visitanteId);
        if (!enviosEmAndamento.reservar(s.id)) {
            // o reenvio agendado pegou este pedido no mesmo instante e vai enviá-lo
            return new SolicitacaoAlmocoDTO(s.id, visitanteId, s.data, false,
                    "Almoço registrado. A contagem será atualizada em instantes.");
        }
        boolean enviado;
        try {
            enviado = almocoGateway.notificar(visitanteId, s.data);
            if (enviado) {
                visitanteService.marcarSincronizada(s.id);
            }
        } finally {
            enviosEmAndamento.liberar(s.id);
        }
        if (enviado) {
            return new SolicitacaoAlmocoDTO(s.id, visitanteId, s.data, true, "Almoço registrado");
        }
        return new SolicitacaoAlmocoDTO(s.id, visitanteId, s.data, false,
                "Almoço registrado. O serviço de Almoço está fora do ar; a contagem será atualizada automaticamente.");
    }
}
