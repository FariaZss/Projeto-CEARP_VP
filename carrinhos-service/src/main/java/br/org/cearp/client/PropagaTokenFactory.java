package br.org.cearp.client;

import org.eclipse.microprofile.rest.client.ext.ClientHeadersFactory;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;

/** Copia o cabeçalho Authorization (JWT do operador) para a chamada ao usuarios-service. */
@ApplicationScoped
public class PropagaTokenFactory implements ClientHeadersFactory {

    @Override
    public MultivaluedMap<String, String> update(MultivaluedMap<String, String> incomingHeaders,
            MultivaluedMap<String, String> clientOutgoingHeaders) {
        MultivaluedMap<String, String> headers = new MultivaluedHashMap<>();
        if (incomingHeaders != null) {
            String token = incomingHeaders.getFirst(HttpHeaders.AUTHORIZATION);
            if (token != null) {
                headers.putSingle(HttpHeaders.AUTHORIZATION, token);
            }
        }
        return headers;
    }
}
