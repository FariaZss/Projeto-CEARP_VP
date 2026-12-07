package br.org.cearp.service;

import java.util.List;

import org.jboss.logging.Logger;

import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/** Reenvia ao almoco-service, a cada minuto, os pedidos que ficaram pendentes. */
@ApplicationScoped
public class SincronizacaoAlmocoJob {

    private static final Logger LOG = Logger.getLogger(SincronizacaoAlmocoJob.class);
    private static final int LOTE = 100;

    @Inject
    VisitanteService visitanteService;

    @Inject
    AlmocoGateway almocoGateway;

    @Inject
    EnviosAlmocoEmAndamento enviosEmAndamento;

    @Scheduled(every = "{cearp.almoco.reenvio:1m}", delayed = "30s",
            concurrentExecution = Scheduled.ConcurrentExecution.SKIP)
    void reenviarPendentes() {
        List<VisitanteService.PendenciaAlmoco> pendentes = visitanteService.listarPendencias(LOTE);
        if (pendentes.isEmpty()) {
            return;
        }
        int enviados = 0;
        for (VisitanteService.PendenciaAlmoco p : pendentes) {
            if (!enviosEmAndamento.reservar(p.solicitacaoId())) {
                continue; // o pedido normal está enviando este agora
            }
            try {
                if (!almocoGateway.notificar(p.visitanteId(), p.data())) {
                    break; // Almoço continua fora: tenta de novo no próximo ciclo
                }
                visitanteService.marcarSincronizada(p.solicitacaoId());
                enviados++;
            } finally {
                enviosEmAndamento.liberar(p.solicitacaoId());
            }
        }
        LOG.infof("Reenvio de almoços: %d de %d pendências sincronizadas", enviados, pendentes.size());
    }
}
