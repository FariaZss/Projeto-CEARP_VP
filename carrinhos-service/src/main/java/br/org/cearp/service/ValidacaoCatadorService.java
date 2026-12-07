package br.org.cearp.service;

import java.time.temporal.ChronoUnit;

import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

import br.org.cearp.client.UsuarioClient;
import br.org.cearp.dto.VisitanteDTO;
import br.org.cearp.exception.ApiException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;

/**
 * Consulta o catador no usuarios-service, protegida pelo SmallRye Fault Tolerance.
 *
 * Falha FECHADA: se o Usuários estiver fora, o fallback responde 503 e o
 * empréstimo não é gravado (não se empresta sem validar quem leva o carrinho).
 * Respostas 4xx (ex.: 404 visitante inexistente) viram ApiException, que não
 * dispara retry, não abre o circuito e não cai no fallback.
 * Valores ajustáveis sem recompilar, por exemplo:
 * br.org.cearp.service.ValidacaoCatadorService/buscarVisitante/Timeout/value=1000
 */
@ApplicationScoped
public class ValidacaoCatadorService {

    private static final Logger LOG = Logger.getLogger(ValidacaoCatadorService.class);

    @Inject
    @RestClient
    UsuarioClient usuarioClient;

    @Timeout(value = 2000, unit = ChronoUnit.MILLIS)
    @Retry(maxRetries = 2, delay = 300, delayUnit = ChronoUnit.MILLIS, abortOn = ApiException.class)
    @CircuitBreaker(requestVolumeThreshold = 4, failureRatio = 0.5, delay = 10, delayUnit = ChronoUnit.SECONDS,
            successThreshold = 2, skipOn = ApiException.class)
    @Fallback(fallbackMethod = "buscarVisitanteFallback", skipOn = ApiException.class)
    public VisitanteDTO buscarVisitante(Long visitanteId) {
        try {
            return usuarioClient.buscarVisitante(visitanteId);
        } catch (WebApplicationException e) {
            int status = e.getResponse() != null ? e.getResponse().getStatus() : 500;
            if (status == 404) {
                throw ApiException.naoEncontrado("Visitante " + visitanteId + " não encontrado no serviço de Usuários");
            }
            if (status == 401 || status == 403) {
                throw new ApiException(status, "Token sem permissão para consultar o serviço de Usuários");
            }
            if (status >= 400 && status < 500) {
                throw new ApiException(status, "Serviço de Usuários recusou a consulta (HTTP " + status + ")");
            }
            throw e; // 5xx: conta como falha (retry + circuit breaker)
        }
    }

    public VisitanteDTO buscarVisitanteFallback(Long visitanteId) {
        LOG.warnf("usuarios-service indisponível: empréstimo para o visitante %d negado", visitanteId);
        throw ApiException.indisponivel("Validação do catador indisponível, tente em instantes");
    }
}
