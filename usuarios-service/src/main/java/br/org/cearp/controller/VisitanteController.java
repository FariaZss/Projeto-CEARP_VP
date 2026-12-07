package br.org.cearp.controller;

import java.time.LocalDate;
import java.util.List;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import br.org.cearp.dto.AcessoDTO;
import br.org.cearp.dto.AcessoRequest;
import br.org.cearp.dto.SolicitacaoAlmocoDTO;
import br.org.cearp.dto.SolicitacaoAlmocoRequest;
import br.org.cearp.dto.StatusVisitanteRequest;
import br.org.cearp.dto.VisitanteDTO;
import br.org.cearp.dto.VisitanteRequest;
import br.org.cearp.service.SolicitacaoAlmocoService;
import br.org.cearp.service.VisitanteService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/visitantes")
@Tag(name = "Visitantes e catadores")
@SecurityRequirement(name = "jwt")
@RolesAllowed({ "OPERADOR", "ADMIN" })
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class VisitanteController {

    @Inject
    VisitanteService visitanteService;

    @Inject
    SolicitacaoAlmocoService solicitacaoAlmocoService;

    @POST
    @Path("/cadastro")
    @Operation(summary = "Cadastra visitante da comunidade ou catador")
    public Response cadastrar(@Valid @NotNull VisitanteRequest req) {
        return Response.status(Response.Status.CREATED).entity(visitanteService.cadastrar(req)).build();
    }

    @POST
    @Path("/acesso")
    @Operation(summary = "Registra ENTRADA ou SAIDA na portaria")
    public Response registrarAcesso(@Valid @NotNull AcessoRequest req) {
        return Response.status(Response.Status.CREATED).entity(visitanteService.registrarAcesso(req)).build();
    }

    @GET
    @Path("/info/{id}")
    @RolesAllowed({ "OPERADOR", "ADMIN", "SERVICO" })
    @Operation(summary = "Dados completos do visitante (usado pelo carrinhos-service)")
    public VisitanteDTO info(@PathParam("id") Long id) {
        return visitanteService.info(id);
    }

    @POST
    @Path("/almoco")
    @Operation(summary = "Registra o pedido de almoço e avisa o almoco-service",
            description = "201 quando o Almoço confirmou; 202 quando o Almoço estava fora e o pedido ficou pendente")
    public Response solicitarAlmoco(@Valid @NotNull SolicitacaoAlmocoRequest req) {
        SolicitacaoAlmocoDTO dto = solicitacaoAlmocoService.solicitar(req.visitanteId());
        Response.Status status = dto.sincronizado() ? Response.Status.CREATED : Response.Status.ACCEPTED;
        return Response.status(status).entity(dto).build();
    }

    @GET
    @Path("/listarTodos")
    @Operation(summary = "Lista todos os visitantes")
    public List<VisitanteDTO> listarTodos() {
        return visitanteService.listarTodos();
    }

    @GET
    @Path("/listarPorDia")
    @Operation(summary = "Acessos (entradas e saídas) de uma data; hoje se não informada")
    public List<AcessoDTO> listarPorDia(@QueryParam("data") LocalDate data) {
        return visitanteService.listarAcessosPorDia(data != null ? data : LocalDate.now());
    }

    @PATCH
    @Path("/status/{id}")
    @RolesAllowed("ADMIN")
    @Operation(summary = "Ativa, inativa ou bloqueia um visitante (extra, fora do PDF)")
    public VisitanteDTO alterarStatus(@PathParam("id") Long id, @Valid @NotNull StatusVisitanteRequest req) {
        return visitanteService.alterarStatus(id, req.status());
    }
}
