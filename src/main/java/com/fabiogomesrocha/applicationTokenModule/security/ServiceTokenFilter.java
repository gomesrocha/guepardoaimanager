package com.fabiogomesrocha.applicationTokenModule.security;


import com.fabiogomesrocha.applicationTokenModule.ApiClient;
import com.fabiogomesrocha.applicationTokenModule.ApiToken;
import com.fabiogomesrocha.applicationTokenModule.crypto.Sha256;
import jakarta.annotation.Priority;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import java.time.Instant;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Provider
@Priority(Priorities.AUTHENTICATION)
public class ServiceTokenFilter implements ContainerRequestFilter {

    @Override
    @Transactional
    public void filter(ContainerRequestContext ctx) {
        String path = ctx.getUriInfo().getPath();
        if (!path.startsWith("api/")) return;

        try {
            Long tenantId = parseTenant(ctx);
            String raw = extractBearer(ctx);

            String hash = Sha256.hex(raw);
            ApiToken token = ApiToken.findActiveByHash(hash);
            if (token == null) { unauthorized(ctx, "Invalid token"); return; }

            if (!tenantId.equals(token.tenantId)) { unauthorized(ctx, "Wrong tenant"); return; }

            if (token.expiresAt != null && token.expiresAt.isBefore(Instant.now())) {
                unauthorized(ctx, "Expired token"); return;
            }

            ApiClient client = ApiClient.findById(token.clientId);
            if (client == null || !client.active) { unauthorized(ctx, "Client inactive"); return; }
            if (!tenantId.equals(client.tenantId)) { unauthorized(ctx, "Client wrong tenant"); return; }

            token.lastUsedAt = Instant.now();

            Set<String> scopes = parseScopes(token.scopes);
            ServiceAuthContext.set(new ServiceAuthContext.ServicePrincipal(tenantId, token.clientId, scopes));

        } finally {
            // Importante: limpar no fim do request? Em JAX-RS, o ideal é um ResponseFilter também.
            // Para simplificar: vamos limpar no final do resource via finally, ou adicionar ResponseFilter.
        }
    }

    private Long parseTenant(ContainerRequestContext ctx) {
        String h = ctx.getHeaderString("X-Tenant-Id");
        if (h == null || h.isBlank()) throw new IllegalArgumentException("Missing X-Tenant-Id");
        return Long.parseLong(h.trim());
    }

    private String extractBearer(ContainerRequestContext ctx) {
        String auth = ctx.getHeaderString("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) throw new IllegalArgumentException("Missing Bearer");
        return auth.substring("Bearer ".length()).trim();
    }

    private Set<String> parseScopes(String csv) {
        if (csv == null || csv.isBlank()) return Set.of();
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .collect(Collectors.toSet());
    }

    private void unauthorized(ContainerRequestContext ctx, String msg) {
        ServiceAuthContext.clear();
        ctx.abortWith(Response.status(Response.Status.UNAUTHORIZED).entity(msg).build());
    }
}