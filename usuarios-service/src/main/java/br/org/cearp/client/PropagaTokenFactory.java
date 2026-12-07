package br.org.cearp.client;

import org.eclipse.microprofile.rest.client.ext.ClientHeadersFactory;

import br.org.cearp.service.TokenService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;

/*
   Repassa o JWT de quem chamou para o almoco-service. Quando não há requisição
   de origem (reenvio agendado de pendências), usa um token curto de serviço.
*/
@ApplicationScoped
public class PropagaTokenFactory implements ClientHeadersFactory {

    @Inject
    TokenService tokenService;

    /*
       Chamado antes de cada requisição ao almoco-service para definir o
       header Authorization.
    */
    @Override
    public MultivaluedMap<String, String> update(MultivaluedMap<String, String> incomingHeaders,
            MultivaluedMap<String, String> clientOutgoingHeaders) {
        MultivaluedMap<String, String> headers = new MultivaluedHashMap<>();
        String recebido = incomingHeaders == null ? null : incomingHeaders.getFirst(HttpHeaders.AUTHORIZATION);
        if (recebido != null && !recebido.isBlank()) {
            /* Existe usuário na requisição original: repassa o token dele, para o
               almoco-service enxergar a mesma identidade. */
            headers.putSingle(HttpHeaders.AUTHORIZATION, recebido);
        } else {
            /* Sem requisição de origem (ex.: job agendado): o serviço se autentica
               com um token próprio de curta duração. */
            headers.putSingle(HttpHeaders.AUTHORIZATION, "Bearer " + tokenService.gerarParaServico());
        }
        return headers;
    }
}
