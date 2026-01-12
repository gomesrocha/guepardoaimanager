package com.fabiogomesrocha.apiGuepardoHDS.resource;

import com.fabiogomesrocha.apiGuepardoHDS.dto.HdsClientSyncRequest;
import com.fabiogomesrocha.appManagerScan.entity.Cliente;
import jakarta.annotation.security.RolesAllowed;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.time.Instant;
import java.util.UUID;

@Path("/hds")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "API Guepardo HDS", description = "Integração para cadastro de clientes e atualização de créditos")
public class HdsResource {

    @POST
    @Path("/sync")
    @Transactional
    //@RolesAllowed({"ADMIN", "SYSTEM"}) // Adjust roles as needed, assuming this is an internal/system API
    @Operation(summary = "Sincronizar Cliente", description = "Cadastra ou atualiza um cliente e adiciona créditos.")
    public Response syncClient(@Valid HdsClientSyncRequest req) {
        Cliente cliente = Cliente.find("email", req.email()).firstResult();
        boolean isNew = false;

        if (cliente == null) {
            cliente = new Cliente();
            cliente.email = req.email();
            cliente.dataCriacao = Instant.now();
            cliente.creditosDisponiveis = 0;
            cliente.creditosTotaisComprados = 0;
            cliente.creditosUtilizados = 0;
            cliente.status = "ACTIVE"; // Default status
            // Generate a random API Key for new clients
            cliente.apiKey = UUID.randomUUID().toString();
            isNew = true;
        }

        // Update fields
        cliente.nome = req.nome();
        if (req.empresa() != null) cliente.empresa = req.empresa();
        if (req.telefone() != null) cliente.telefone = req.telefone();

        // Update credits
        if (req.creditos() != null && req.creditos() > 0) {
            cliente.creditosDisponiveis += req.creditos();
            cliente.creditosTotaisComprados += req.creditos();
        }

        cliente.dataAtualizacao = Instant.now();

        cliente.persist();

        return Response.status(isNew ? Response.Status.CREATED : Response.Status.OK).entity(cliente).build();
    }
}
