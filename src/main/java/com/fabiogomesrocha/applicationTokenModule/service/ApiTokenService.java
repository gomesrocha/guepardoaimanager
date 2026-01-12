package com.fabiogomesrocha.applicationTokenModule.service;

import com.fabiogomesrocha.applicationTokenModule.ApiClient;
import com.fabiogomesrocha.applicationTokenModule.ApiToken;
import com.fabiogomesrocha.applicationTokenModule.crypto.Base64Url;
import com.fabiogomesrocha.applicationTokenModule.crypto.Sha256;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.security.SecureRandom;
import java.time.Instant;

@ApplicationScoped
public class ApiTokenService {

    private static final SecureRandom RNG = new SecureRandom();

    @Transactional
    public ApiClient createClient(String name, long ownerUserId, long tenantId) {
        ApiClient c = new ApiClient();
        c.name = name;
        c.ownerUserId = ownerUserId;
        c.tenantId = tenantId;
        c.active = true;
        c.persist();
        return c;
    }

    @Transactional
    public String createToken(long tenantId, long ownerUserId, long clientId, String scopesCsv, Instant expiresAt) {
        ApiClient client = ApiClient.findByIdAndTenant(clientId, tenantId);
        if (client == null || !client.active) throw new IllegalArgumentException("Client inválido/inativo");
        if (!client.ownerUserId.equals(ownerUserId)) throw new SecurityException("Não é owner do client");

        String raw = generateSecret();
        String hash = Sha256.hex(raw);

        ApiToken t = new ApiToken();
        t.tenantId = tenantId;
        t.clientId = clientId;
        t.tokenHash = hash;
        t.scopes = normalizeScopes(scopesCsv);
        t.expiresAt = expiresAt;
        t.persist();

        return raw;
    }

    @Transactional
    public void revokeToken(long tenantId, long ownerUserId, long clientId, long tokenId) {
        ApiClient client = ApiClient.findByIdAndTenant(clientId, tenantId);
        if (client == null) throw new IllegalArgumentException("Client não encontrado");
        if (!client.ownerUserId.equals(ownerUserId)) throw new SecurityException("Não é owner do client");

        ApiToken t = ApiToken.findById(tokenId);
        if (t == null || !t.tenantId.equals(tenantId) || !t.clientId.equals(clientId)) {
            throw new IllegalArgumentException("Token não encontrado");
        }

        t.revokedAt = Instant.now();
    }

    @Transactional
    public String rotateToken(long tenantId, long ownerUserId, long clientId, long tokenId, String scopesCsv, Instant expiresAt) {
        // revoga o antigo e cria um novo
        revokeToken(tenantId, ownerUserId, clientId, tokenId);
        return createToken(tenantId, ownerUserId, clientId, scopesCsv, expiresAt);
    }

    private String normalizeScopes(String scopesCsv) {
        if (scopesCsv == null || scopesCsv.isBlank()) return "default";
        return scopesCsv.trim();
    }

    private String generateSecret() {
        byte[] bytes = new byte[32];
        RNG.nextBytes(bytes);
        return "sk_" + Base64Url.encode(bytes);
    }
}
