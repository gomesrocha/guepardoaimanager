package com.fabiogomesrocha.userModule.service;


import com.fabiogomesrocha.userModule.dto.LoginRequest;
import com.fabiogomesrocha.userModule.dto.RegisterRequest;
import com.fabiogomesrocha.userModule.dto.TokenResponse;
import com.fabiogomesrocha.userModule.entity.AppUser;
import io.quarkus.elytron.security.common.BcryptUtil;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.time.Duration;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@ApplicationScoped
public class AuthService {

    private static final Duration TOKEN_TTL = Duration.ofHours(8);
    private static final String ISSUER = "localhost";

    @Transactional
    public void register(RegisterRequest req) {

        if (AppUser.findByUsername(req.username()) != null)
            throw new IllegalStateException("usuário já existe");

        AppUser u = new AppUser();
        u.username = req.username().trim();
        u.passwordHash = BcryptUtil.bcryptHash(req.password());
        u.roles = "USER";
        u.active = true;
        u.tenantId = req.tenantId();   // ⭐ AQUI ESTÁ O PONTO-CHAVE
        u.persist();
    }


    public TokenResponse login(LoginRequest req) {
        AppUser user = AppUser.findByUsername(req.username());
        if (user == null || !user.active) {
            throw new SecurityException("Usuário/senha inválidos");
        }

        if (!BcryptUtil.matches(req.password(), user.passwordHash)) {
            throw new SecurityException("Usuário/senha inválidos");
        }

        Set<String> roles = parseRoles(user.roles);

        long expiresIn = TOKEN_TTL.toSeconds();
        String token = Jwt.issuer(ISSUER)
                .subject(user.username)
                .groups(roles)
                .expiresIn(expiresIn)
                .sign();

        return new TokenResponse(token, expiresIn);
    }

    private Set<String> parseRoles(String rolesCsv) {
        if (rolesCsv == null || rolesCsv.isBlank()) return Set.of();
        return Arrays.stream(rolesCsv.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .collect(Collectors.toSet());
    }
}
