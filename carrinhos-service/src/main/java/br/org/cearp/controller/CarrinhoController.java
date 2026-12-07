package br.org.cearp.controller;

import java.util.List;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import br.org.cearp.dto.AtualizaStatusRequest;
import br.org.cearp.dto.CarrinhoDTO;
import br.org.cearp.dto.CarrinhoDetalheDTO;
import br.org.cearp.dto.CarrinhoRequest;
import br.org.cearp.dto.EmprestimoRequest;
import br.org.cearp.dto.StatusCarrinhoDTO;
import br.org.cearp.enums.StatusCarrinho;
import br.org.cearp.service.CarrinhoService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/carrinhos")
@Tag(name = "Carrinhos")
@SecurityRequirement(name = "jwt")
@RolesAllowed({ "OPERADOR", "ADMIN" })
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class CarrinhoController {

    @Inject
    CarrinhoService carrinhoService;

    @POST
    @Path("/cadastro")
    @RolesAllowed("ADMIN")
    @Operation(summary = "Cadastra carrinho (entra como DISPONIVEL)")
    public Response cadastrar(@Valid @NotNull CarrinhoRequest req) {
        return Response.status(Response.Status.CREATED).entity(carrinhoService.cadastrar(req)).build();
    }

    @PUT
    @Path("/atualiza/{id}")
    @RolesAllowed("ADMIN")
    @Operation(summary = "Atualiza código, saúde e observação")
    public CarrinhoDTO atualizar(@PathParam("id") Long id, @Valid @NotNull CarrinhoRequest req) {
        return carrinhoService.atualizar(id, req);
    }

    @GET
    @Path("/status/{id}")
    @Operation(summary = "Status atual do carrinho")
    public StatusCarrinhoDTO status(@PathParam("id") Long id) {
        return carrinhoService.status(id);
    }

    @GET
    @Path("/listarPorID/{id}")
    @Operation(summary = "Detalhes do carrinho, com o empréstimo ativo se houver")
    public CarrinhoDetalheDTO listarPorId(@PathParam("id") Long id) {
        return carrinhoService.detalhar(id);
    }

    @GET
    @Path("/listarTodos")
    @Operation(summary = "Lista carrinhos, com filtro opcional por status")
    public List<CarrinhoDTO> listarTodos(@QueryParam("status") StatusCarrinho status) {
        return carrinhoService.listar(status);
    }

    @POST
    @Path("/empresta_carrinho")
    @Operation(summary = "Empresta o carrinho depois de validar o catador no usuarios-service",
            description = "503 quando o usuarios-service está fora do ar (o empréstimo não é gravado)")
    public Response emprestar(@Valid @NotNull EmprestimoRequest req) {
        return Response.status(Response.Status.CREATED).entity(carrinhoService.emprestar(req)).build();
    }

    @PATCH
    @Path("/atualiza_status/{id}")
    @Operation(summary = "Devolução (DISPONIVEL) ou manutenção (MANUTENCAO); fecha o empréstimo ativo")
    public CarrinhoDTO atualizarStatus(@PathParam("id") Long id, @Valid @NotNull AtualizaStatusRequest req) {
        return carrinhoService.atualizarStatus(id, req);
    }
}
