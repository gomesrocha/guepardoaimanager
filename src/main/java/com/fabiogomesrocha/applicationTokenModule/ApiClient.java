package com.fabiogomesrocha.applicationTokenModule;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "api_client",
        indexes = @Index(name="idx_api_client_tenant", columnList="tenantId"))

public class ApiClient extends PanacheEntity {

    @Column(nullable=false)
    public Long tenantId;

    @Column(nullable = false, length = 160)
    public String name;

    // quem criou (um usuário humano)
    @Column(nullable = false)
    public Long ownerUserId;

    @Column(nullable = false)
    public boolean active = true;

    @Column(nullable = false)
    public Instant createdAt = Instant.now();

    public static ApiClient findByIdAndTenant(long id, long tenantId) {
        return find("id = ?1 and tenantId = ?2", id, tenantId).firstResult();
    }
}
