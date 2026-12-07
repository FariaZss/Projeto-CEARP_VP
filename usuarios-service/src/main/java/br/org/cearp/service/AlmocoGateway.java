package br.org.cearp.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

import br.org.cearp.client.AlmocoClient;
import br.org.cearp.dto.RegistroAlmocoRequest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * Chamada ao almoco-service protegida pelo SmallRye Fault Tolerance.
 *
 * Falha ABERTA: se o Almoço estiver fora, o fallback devolve false e o pedido
 * continua salvo como pendente (ninguém fica sem almoço por causa do sistema).
 * Os valores podem ser trocados sem recompilar, por exemplo:
 * br.org.cearp.service.AlmocoGateway/notificar/Timeout/value=1000
 */
@ApplicationScoped
public class AlmocoGateway {

    private static final Logger LOG = Logger.getLogger(AlmocoGateway.class);

    @Inject
    @RestClient
    AlmocoClient almocoClient;

    @Timeout(value = 2000, unit = ChronoUnit.MILLIS)
    @Retry(maxRetries = 2, delay = 300, delayUnit = ChronoUnit.MILLIS)
    @CircuitBreaker(requestVolumeThreshold = 4, failureRatio = 0.5, delay = 10, delayUnit = ChronoUnit.SECONDS,
            successThreshold = 2)
    @Fallback(fallbackMethod = "notificarFallback")
    public boolean notificar(Long visitanteId, LocalDate data) {
        almocoClient.atualizarVisitantes(new RegistroAlmocoRequest(visitanteId, data, 1));
        return true;
    }

    public boolean notificarFallback(Long visitanteId, LocalDate data) {
        LOG.warnf("almoco-service indisponível: almoço do visitante %d em %s ficou pendente", visitanteId, data);
        return false;
    }
}
