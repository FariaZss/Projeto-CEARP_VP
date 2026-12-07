package br.org.cearp.client;

import org.eclipse.microprofile.rest.client.annotation.RegisterClientHeaders;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import br.org.cearp.dto.VisitanteDTO;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/** MicroProfile REST Client para o usuarios-service (URL em quarkus.rest-client.usuarios-api.url). */
@RegisterRestClient(configKey = "usuarios-api")
@RegisterClientHeaders(PropagaTokenFactory.class)
@Path("/visitantes")
public interface UsuarioClient {

    @GET
    @Path("/info/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    VisitanteDTO buscarVisitante(@PathParam("id") Long id);
}
