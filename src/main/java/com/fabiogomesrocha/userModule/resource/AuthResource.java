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

@Path("/auth")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class AuthResource {
    private final AuthService authService;

    public AuthResource(AuthService authService) {
        this.authService = authService;
    }

    @POST
    @Path("/register")
    public Response register(@Valid RegisterRequest req) {
        authService.register(req);
        return Response.status(Response.Status.CREATED).build();
    }

    @POST
    @Path("/login")
    public Response login(LoginRequest req) {
        try {
            TokenResponse token = authService.login(req);
            return Response.ok(token).build();
        } catch (SecurityException e) {
            return Response.status(Response.Status.UNAUTHORIZED).entity(e.getMessage()).build();
        }
    }
}
