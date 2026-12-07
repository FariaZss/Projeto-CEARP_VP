package br.org.cearp.controller;

import java.time.LocalDate;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import br.org.cearp.dto.AtualizaVisitantesDTO;
import br.org.cearp.dto.AtualizaVisitantesRequest;
import br.org.cearp.dto.CardapioDTO;
import br.org.cearp.dto.CardapioRequest;
import br.org.cearp.dto.QuantidadeDiaDTO;
import br.org.cearp.service.AlmocoService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/almoco")
@Tag(name = "Cozinha Solidária")
@SecurityRequirement(name = "jwt")
@RolesAllowed({ "OPERADOR", "ADMIN" })
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class AlmocoController {

    @Inject
    AlmocoService almocoService;

    @GET
    @Path("/cardapio")
    @Operation(summary = "Cardápio do dia (hoje se a data não for informada)")
    public CardapioDTO cardapio(@QueryParam("data") LocalDate data) {
        return almocoService.cardapio(hojeSeNulo(data));
    }

    @POST
    @Path("/cardapio")
    @RolesAllowed("ADMIN")
    @Operation(summary = "Cria ou atualiza o cardápio do dia")
    public CardapioDTO salvarCardapio(@Valid @NotNull CardapioRequest req) {
        return almocoService.salvarCardapio(req);
    }

    @GET
    @Path("/qtdPorDia")
    @Operation(summary = "Total servido e planejado na data")
    public QuantidadeDiaDTO quantidadePorDia(@QueryParam("data") LocalDate data) {
        return almocoService.quantidadePorDia(hojeSeNulo(data));
    }

    @PUT
    @Path("/atualiza_visitantes")
    @RolesAllowed({ "OPERADOR", "ADMIN", "SERVICO" })
    @Operation(summary = "Soma refeições servidas (chamado pelo usuarios-service; idempotente por visitante e dia)")
    public Response atualizarVisitantes(@Valid @NotNull AtualizaVisitantesRequest req) {
        AtualizaVisitantesDTO dto;
        try {
            dto = almocoService.registrar(req);
        } catch (RuntimeException e) {
            // Duas chamadas simultâneas para o mesmo visitante: a chave única do banco barrou a
            // segunda. Não é erro, o almoço já está contado; devolve o registro existente.
            if (req.visitanteId() == null || !AlmocoService.isDuplicidade(e)) {
                throw e;
            }
            dto = almocoService.registroExistente(req);
        }
        return Response.status(dto.novo() ? Response.Status.CREATED : Response.Status.OK).entity(dto).build();
    }

    private static LocalDate hojeSeNulo(LocalDate data) {
        return data != null ? data : LocalDate.now();
    }
}
