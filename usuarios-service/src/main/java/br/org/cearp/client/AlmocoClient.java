package br.org.cearp.client;

import org.eclipse.microprofile.rest.client.annotation.RegisterClientHeaders;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import br.org.cearp.dto.RegistroAlmocoRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.MediaType;

/** MicroProfile REST Client para o almoco-service (URL em quarkus.rest-client.almoco-api.url). */
@RegisterRestClient(configKey = "almoco-api")
@RegisterClientHeaders(PropagaTokenFactory.class)
@Path("/almoco")
public interface AlmocoClient {

    @PUT
    @Path("/atualiza_visitantes")
    @Consumes(MediaType.APPLICATION_JSON)
    void atualizarVisitantes(RegistroAlmocoRequest registro);
}
