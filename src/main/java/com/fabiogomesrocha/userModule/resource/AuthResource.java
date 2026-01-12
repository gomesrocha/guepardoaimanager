package com.fabiogomesrocha.userModule.resource;


import com.fabiogomesrocha.userModule.dto.LoginRequest;
import com.fabiogomesrocha.userModule.dto.RegisterRequest;
import com.fabiogomesrocha.userModule.dto.TokenResponse;
import com.fabiogomesrocha.userModule.service.AuthService;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/auth")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Autenticação", description = "Operações de registro e login de usuários")
public class AuthResource {
    private final AuthService authService;

    public AuthResource(AuthService authService) {
        this.authService = authService;
    }

    @POST
    @Path("/register")
    @Operation(summary = "Registrar Usuário", description = "Registra um novo usuário no sistema.")
    public Response register(@Valid RegisterRequest req) {
        authService.register(req);
        return Response.status(Response.Status.CREATED).build();
    }

    @POST
    @Path("/login")
    @Operation(summary = "Login", description = "Autentica um usuário e retorna um token JWT.")
    public Response login(LoginRequest req) {
        try {
            TokenResponse token = authService.login(req);
            return Response.ok(token).build();
        } catch (SecurityException e) {
            return Response.status(Response.Status.UNAUTHORIZED).entity(e.getMessage()).build();
        }
    }
}
