package com.fabiogomesrocha.userModule.entity;


import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;

@Entity
@Table(name = "app_user",
        uniqueConstraints = @UniqueConstraint(name="uk_user_username", columnNames="username"))
public class AppUser extends PanacheEntity {
    @Column(nullable = false, length = 120)
    public String username;

    @Column(nullable = false)
    public Long tenantId;

    @Column(nullable = false, length = 255)
    public String passwordHash;

    // Roles em texto "ADMIN,USER" (simples e eficiente pra começar)
    @Column(nullable = false, length = 500)
    public String roles;

    @Column(nullable = false)
    public boolean active = true;

    @Column(nullable = false)
    public Instant createdAt = Instant.now();

    public static AppUser findByUsername(String username) {
        return find("username", username).firstResult();
    }
}
