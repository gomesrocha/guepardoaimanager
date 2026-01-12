package com.fabiogomesrocha.applicationTokenModule.resource;

import com.fabiogomesrocha.applicationTokenModule.ApiClient;
import com.fabiogomesrocha.applicationTokenModule.ApiToken;
import com.fabiogomesrocha.applicationTokenModule.dto.CreateClientRequest;
import com.fabiogomesrocha.applicationTokenModule.dto.CreateTokenRequest;
import com.fabiogomesrocha.applicationTokenModule.dto.CreateTokenResponse;
import com.fabiogomesrocha.applicationTokenModule.dto.TokenInfo;
import com.fabiogomesrocha.applicationTokenModule.service.ApiTokenService;
import com.fabiogomesrocha.userModule.service.CurrentUserService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;

@Path("/app/clients")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "API Clients", description = "Gerenciamento de clientes e tokens de API")
public class ApiClientResource {

    @Inject ApiTokenService service;
    @Inject CurrentUserService currentUser;

    @POST
    @RolesAllowed({"USER","ADMIN"})
    @Operation(summary = "Criar Cliente API", description = "Cria um novo cliente para acesso à API.")
    public Response createClient(CreateClientRequest req) {
        var user = currentUser.requireUser();
        ApiClient c = service.createClient(req.name(), user.id, user.tenantId);
        return Response.status(Response.Status.CREATED).entity(c).build();
    }

    @POST
    @Path("/{clientId}/tokens")
    @RolesAllowed({"USER","ADMIN"})
    @Operation(summary = "Criar Token de API", description = "Gera um novo token para um cliente específico.")
    public Response createToken(@PathParam("clientId") long clientId, CreateTokenRequest req) {
        var user = currentUser.requireUser();
        String raw = service.createToken(user.tenantId, user.id, clientId, req.scopes(), req.expiresAt());
        return Response.status(Response.Status.CREATED).entity(new CreateTokenResponse(raw)).build();
    }

    @GET
    @Path("/{clientId}/tokens")
    @RolesAllowed({"USER","ADMIN"})
    @Transactional
    @Operation(summary = "Listar Tokens", description = "Lista todos os tokens associados a um cliente.")
    public List<TokenInfo> listTokens(@PathParam("clientId") long clientId) {
        var user = currentUser.requireUser();

        ApiClient c = ApiClient.findByIdAndTenant(clientId, user.tenantId);
        if (c == null) throw new NotFoundException("Client não encontrado");
        if (!c.ownerUserId.equals(user.id)) throw new ForbiddenException("Não é owner do client");

        List<ApiToken> tokens = ApiToken.list("clientId = ?1 and tenantId = ?2 order by createdAt desc", clientId, user.tenantId);
        return tokens.stream().map(t -> new TokenInfo(t.id, t.scopes, t.expiresAt, t.revokedAt, t.lastUsedAt, t.createdAt)).toList();
    }

    @POST
    @Path("/{clientId}/tokens/{tokenId}/revoke")
    @RolesAllowed({"USER","ADMIN"})
    @Operation(summary = "Revogar Token", description = "Revoga (invalida) um token específico.")
    public Response revoke(@PathParam("clientId") long clientId, @PathParam("tokenId") long tokenId) {
        var user = currentUser.requireUser();
        service.revokeToken(user.tenantId, user.id, clientId, tokenId);
        return Response.noContent().build();
    }

    @POST
    @Path("/{clientId}/tokens/{tokenId}/rotate")
    @RolesAllowed({"USER","ADMIN"})
    @Operation(summary = "Rotacionar Token", description = "Revoga o token atual e gera um novo.")
    public Response rotate(@PathParam("clientId") long clientId, @PathParam("tokenId") long tokenId,
                           CreateTokenRequest req) {
        var user = currentUser.requireUser();
        String raw = service.rotateToken(user.tenantId, user.id, clientId, tokenId, req.scopes(), req.expiresAt());
        return Response.status(Response.Status.CREATED).entity(new CreateTokenResponse(raw)).build();
    }
}
