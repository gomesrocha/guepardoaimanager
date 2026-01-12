package com.fabiogomesrocha.appManagerScan.resource;

import com.fabiogomesrocha.appManagerScan.dto.CreditoUpdateRequest;
import com.fabiogomesrocha.appManagerScan.entity.Cliente;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.eclipse.microprofile.openapi.annotations.Operation;

import java.time.Instant;
import java.util.List;

@Tag(name = "Clientes", description = "Operações de cadastro e consulta de clientes")
@Path("/clientes")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ClienteResource {

    @Inject
    JsonWebToken jwt;

    @GET
    @Operation(summary = "Listar todos os clientes", description = "Retorna uma lista de todos os clientes cadastrados.")
    public List<Cliente> list() {
        return Cliente.listAll();
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Buscar cliente por ID", description = "Retorna um cliente específico pelo seu ID.")
    @RolesAllowed({"USER", "ADMIN"})
    public Cliente get(@PathParam("id") Long id) {
        Cliente entity = Cliente.findById(id);
        if (entity == null) throw new NotFoundException("Cliente não encontrado: " + id);
        return entity;
    }

    // opcional: busca simples por email
    @GET
    @Path("/by-email/{email}")
    @Operation(summary = "Buscar cliente por Email", description = "Retorna um cliente específico pelo seu email.")
    @RolesAllowed({"USER", "ADMIN"})
    public Cliente getByEmail(@PathParam("email") String email) {
        Cliente entity = Cliente.find("email", email).firstResult();
        if (entity == null) throw new NotFoundException("Cliente não encontrado para email: " + email);
        return entity;
    }

    @POST
    @Transactional
    @Operation(summary = "Criar novo cliente", description = "Cria um novo cliente no sistema.")
    @RolesAllowed({"ADMIN"})
    public Response create(@Valid Cliente req) {
        // campos controlados pelo backend
        Instant now = Instant.now();
        req.dataCriacao = now;
        req.dataAtualizacao = now;
        if (req.ultimoUso == null) req.ultimoUso = null;

        req.persist();
        return Response.status(Response.Status.CREATED).entity(req).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    @Operation(summary = "Atualizar cliente", description = "Atualiza os dados de um cliente existente.")
    @RolesAllowed({"ADMIN"})
    public Cliente update(@PathParam("id") Long id, @Valid Cliente req) {
        Cliente entity = Cliente.findById(id);
        if (entity == null) throw new NotFoundException("Cliente não encontrado: " + id);

        entity.nome = req.nome;
        entity.email = req.email;
        entity.empresa = req.empresa;
        entity.telefone = req.telefone;

        entity.creditosDisponiveis = req.creditosDisponiveis;
        entity.creditosTotaisComprados = req.creditosTotaisComprados;
        entity.creditosUtilizados = req.creditosUtilizados;

        entity.status = req.status;
        entity.apiKey = req.apiKey;

        entity.ultimoUso = req.ultimoUso;
        entity.dataAtualizacao = Instant.now();

        return entity;
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    @Operation(summary = "Deletar cliente", description = "Remove um cliente do sistema.")
    @RolesAllowed({"ADMIN"})
    public Response delete(@PathParam("id") Long id) {
        boolean deleted = Cliente.deleteById(id);
        if (!deleted) throw new NotFoundException("Cliente não encontrado: " + id);
        return Response.noContent().build();
    }

    @PATCH
    @Path("/{id}/creditos")
    @Transactional
    @Operation(summary = "Adicionar créditos", description = "Adiciona créditos a um cliente existente.")
    @RolesAllowed({"ADMIN"})
    public Cliente addCreditos(@PathParam("id") Long id, @Valid CreditoUpdateRequest req) {
        Cliente entity = Cliente.findById(id);
        if (entity == null) throw new NotFoundException("Cliente não encontrado: " + id);

        // Atualiza nome (se você quer permitir)
        entity.nome = req.nome();

        // Soma créditos (sem apagar)
        int add = req.creditosAdicionar();
        int atual = (entity.creditosDisponiveis == null) ? 0 : entity.creditosDisponiveis;

        entity.creditosDisponiveis = atual + add;

        // Se faz sentido no seu domínio: também refletir no total comprado
        int totalAtual = (entity.creditosTotaisComprados == null) ? 0 : entity.creditosTotaisComprados;
        entity.creditosTotaisComprados = totalAtual + add;

        entity.dataAtualizacao = Instant.now();

        return entity;
    }
}
