package com.fabiogomesrocha.applicationTokenModule;


import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(
        name = "api_token",
        indexes = {
                @Index(name="idx_api_token_hash", columnList="tokenHash"),
                @Index(name="idx_api_token_tenant", columnList="tenantId")
        }
)
public class ApiToken extends PanacheEntity {

    @Column(nullable=false)
    public Long tenantId;

    @Column(nullable = false)
    public Long clientId;

    // SHA-256 hex do token (NUNCA salve o token puro)
    @Column(nullable = false, length = 64)
    public String tokenHash;

    // ex: "read:reports,write:alerts"
    @Column(nullable = false, length = 500)
    public String scopes;

    public Instant expiresAt;     // opcional
    public Instant revokedAt;     // null = ativo
    public Instant lastUsedAt;    // auditoria

    @Column(nullable = false)
    public Instant createdAt = Instant.now();

    public static ApiToken findActiveByHash(String hash) {
        return find("tokenHash = ?1 and revokedAt is null", hash).firstResult();
    }
}
