package com.fabiogomesrocha.userModule.service;


import com.fabiogomesrocha.userModule.entity.AppUser;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.jwt.JsonWebToken;

@ApplicationScoped
public class CurrentUserService {

    @Inject
    JsonWebToken jwt;

    public AppUser requireUser() {
        String username = jwt.getSubject();
        if (username == null || username.isBlank()) {
            throw new SecurityException("JWT sem subject");
        }
        AppUser user = AppUser.findByUsername(username);
        if (user == null || !user.active) {
            throw new SecurityException("Usuário inválido/inativo");
        }
        return user;
    }
}
