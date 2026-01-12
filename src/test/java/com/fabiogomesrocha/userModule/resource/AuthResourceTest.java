package com.fabiogomesrocha.userModule.resource;

import com.fabiogomesrocha.userModule.dto.LoginRequest;
import com.fabiogomesrocha.userModule.dto.RegisterRequest;
import com.fabiogomesrocha.userModule.entity.AppUser;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
public class AuthResourceTest {

    @BeforeEach
    @Transactional
    void setup() {
        AppUser.deleteAll();
    }

    @Test
    public void testRegisterAndLogin() {
        RegisterRequest registerReq = new RegisterRequest(
                "testuser",
                "password123",
                1L // tenantId
        );

        // Register
        given()
                .contentType(ContentType.JSON)
                .body(registerReq)
                .when()
                .post("/auth/register")
                .then()
                .statusCode(201);

        // Login
        LoginRequest loginReq = new LoginRequest(
                "testuser",
                "password123"
        );

        given()
                .contentType(ContentType.JSON)
                .body(loginReq)
                .when()
                .post("/auth/login")
                .then()
                .statusCode(200)
                .body("accessToken", notNullValue());
    }

    @Test
    public void testLoginInvalidPassword() {
        RegisterRequest registerReq = new RegisterRequest(
                "testuser2",
                "password123",
                1L
        );

        given()
                .contentType(ContentType.JSON)
                .body(registerReq)
                .when()
                .post("/auth/register")
                .then()
                .statusCode(201);

        LoginRequest loginReq = new LoginRequest(
                "testuser2",
                "wrongpassword"
        );

        given()
                .contentType(ContentType.JSON)
                .body(loginReq)
                .when()
                .post("/auth/login")
                .then()
                .statusCode(401);
    }
}
