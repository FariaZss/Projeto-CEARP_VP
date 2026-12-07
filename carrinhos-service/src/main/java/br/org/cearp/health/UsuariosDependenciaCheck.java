package br.org.cearp.health;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;

import io.smallrye.health.api.HealthGroup;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Informa se o usuarios-service responde. Fica no grupo
 * /q/health/group/dependencias (e não no readiness): o Carrinhos continua
 * atendendo consultas e devoluções mesmo com o Usuários fora.
 */
@HealthGroup("dependencias")
@ApplicationScoped
public class UsuariosDependenciaCheck implements HealthCheck {

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(1)).build();

    @ConfigProperty(name = "quarkus.rest-client.usuarios-api.url")
    String usuariosUrl;

    @Override
    public HealthCheckResponse call() {
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(usuariosUrl + "/q/health/live"))
                    .timeout(Duration.ofSeconds(1)).GET().build();
            int status = http.send(req, HttpResponse.BodyHandlers.discarding()).statusCode();
            return HealthCheckResponse.named("usuarios-service").withData("url", usuariosUrl)
                    .status(status == 200).build();
        } catch (Exception e) {
            return HealthCheckResponse.named("usuarios-service").withData("url", usuariosUrl)
                    .withData("erro", e.getClass().getSimpleName()).down().build();
        }
    }
}
