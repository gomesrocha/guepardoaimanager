package com.fabiogomesrocha.appManagerScan.resource;

import com.fabiogomesrocha.appManagerScan.entity.Prompt;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.time.Instant;
import java.util.List;

@Path("/prompts")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class PromptResource {

    @GET
    public List<Prompt> list() {
        return Prompt.listAll();
    }

    @GET
    @Path("/{id}")
    public Prompt get(@PathParam("id") Long id) {
        Prompt entity = Prompt.findById(id);
        if (entity == null) throw new NotFoundException("Prompt não encontrado: " + id);
        return entity;
    }

    // opcional: listar só ativos
    @GET
    @Path("/ativos")
    public List<Prompt> listAtivos() {
        return Prompt.list("ativo", true);
    }

    @POST
    @Transactional
    public Response create(@Valid Prompt req) {
        Instant now = Instant.now();
        req.dataCriacao = now;
        req.dataAtualizacao = now;

        req.persist();
        return Response.status(Response.Status.CREATED).entity(req).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Prompt update(@PathParam("id") Long id, @Valid Prompt req) {
        Prompt entity = Prompt.findById(id);
        if (entity == null) throw new NotFoundException("Prompt não encontrado: " + id);

        entity.nome = req.nome;
        entity.tipoDocumento = req.tipoDocumento;

        entity.promptText = req.promptText;
        entity.promptSystem = req.promptSystem;

        entity.providerPreferido = req.providerPreferido;
        entity.temperatura = req.temperatura;
        entity.maxTokens = req.maxTokens;

        entity.versao = req.versao;
        entity.descricao = req.descricao;
        entity.ativo = req.ativo;

        entity.criadoPor = req.criadoPor; // se isso for auditável, pode controlar no backend
        entity.dataAtualizacao = Instant.now();

        return entity;
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("id") Long id) {
        boolean deleted = Prompt.deleteById(id);
        if (!deleted) throw new NotFoundException("Prompt não encontrado: " + id);
        return Response.noContent().build();
    }
}
