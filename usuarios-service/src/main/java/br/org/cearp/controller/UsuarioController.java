package br.org.cearp.controller;

import java.util.List;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import br.org.cearp.dto.UsuarioDTO;
import br.org.cearp.dto.UsuarioRequest;
import br.org.cearp.service.UsuarioService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/usuarios")
@Tag(name = "Usuários do sistema")
@SecurityRequirement(name = "jwt")
@RolesAllowed("ADMIN")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class UsuarioController {

    @Inject
    UsuarioService usuarioService;

    @POST
    @Path("/cadastro")
    @Operation(summary = "Cadastra operador ou administrador")
    public Response cadastrar(@Valid @NotNull UsuarioRequest req) {
        return Response.status(Response.Status.CREATED).entity(usuarioService.cadastrar(req)).build();
    }

    @PUT
    @Path("/atualiza/{id}")
    @Operation(summary = "Atualiza usuário (senha em branco mantém a atual)")
    public UsuarioDTO atualizar(@PathParam("id") Long id, @Valid @NotNull UsuarioRequest req) {
        return usuarioService.atualizar(id, req);
    }

    @DELETE
    @Path("/remove/{id}")
    @Operation(summary = "Remove usuário")
    public Response remover(@PathParam("id") Long id) {
        usuarioService.remover(id);
        return Response.noContent().build();
    }

    @GET
    @Path("/listarTodos")
    @Operation(summary = "Lista usuários")
    public List<UsuarioDTO> listarTodos() {
        return usuarioService.listarTodos();
    }

    @GET
    @Path("/listarPorNome")
    @Operation(summary = "Busca usuários por parte do nome")
    public List<UsuarioDTO> listarPorNome(@QueryParam("nome") String nome) {
        return usuarioService.listarPorNome(nome);
    }
}
