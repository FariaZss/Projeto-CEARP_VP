package br.org.cearp.health;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.HealthCheckResponseBuilder;

import br.org.cearp.entity.SolicitacaoAlmoco;
import io.smallrye.health.api.HealthGroup;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

/**
 * Informa se o almoco-service responde e quantos almoços estão pendentes.
 * Fica no grupo /q/health/group/dependencias (e não no readiness) de propósito:
 * o Usuários continua atendendo mesmo com o Almoço fora.
 */
@HealthGroup("dependencias")
@ApplicationScoped
public class AlmocoDependenciaCheck implements HealthCheck {

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(1)).build();

    @ConfigProperty(name = "quarkus.rest-client.almoco-api.url")
    String almocoUrl;

    @Override
    @Transactional
    public HealthCheckResponse call() {
        HealthCheckResponseBuilder b = HealthCheckResponse.named("almoco-service")
                .withData("url", almocoUrl)
                .withData("almocosPendentes", SolicitacaoAlmoco.contarPendentes());
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(almocoUrl + "/q/health/live"))
                    .timeout(Duration.ofSeconds(1)).GET().build();
            int status = http.send(req, HttpResponse.BodyHandlers.discarding()).statusCode();
            return b.status(status == 200).build();
        } catch (Exception e) {
            return b.down().withData("erro", e.getClass().getSimpleName()).build();
        }
    }
}
