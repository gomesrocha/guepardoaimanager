package com.fabiogomesrocha.appManagerScan.resource;

import com.fabiogomesrocha.appManagerScan.dto.CreditoUpdateRequest;
import com.fabiogomesrocha.appManagerScan.entity.Cliente;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.http.ContentType;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
public class ClienteResourceTest {

    private Long clienteId;

    @BeforeEach
    @Transactional
    void setup() {
        // Clean up and create a fresh client for testing
        Cliente.deleteAll();

        Cliente cliente = new Cliente();
        cliente.nome = "Test Client";
        cliente.email = "test@client.com";
        cliente.creditosDisponiveis = 100;
        cliente.creditosTotaisComprados = 100;
        cliente.creditosUtilizados = 0;
        cliente.status = "ACTIVE";
        cliente.dataCriacao = Instant.now();
        cliente.dataAtualizacao = Instant.now();
        cliente.apiKey = UUID.randomUUID().toString();
        cliente.persist();

        clienteId = cliente.id;
    }

    @Test
    @TestSecurity(user = "admin", roles = {"ADMIN"})
    public void testGetCliente() {
        given()
                .when()
                .get("/clientes/" + clienteId)
                .then()
                .statusCode(200)
                .body("email", equalTo("test@client.com"));
    }

    @Test
    @TestSecurity(user = "admin", roles = {"ADMIN"})
    public void testListClientes() {
        given()
                .when()
                .get("/clientes")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(1));
    }

    @Test
    @TestSecurity(user = "user", roles = {"USER"}) // USER role should also be able to get by ID
    public void testGetClienteAsUser() {
        given()
                .when()
                .get("/clientes/" + clienteId)
                .then()
                .statusCode(200);
    }

    @Test
    @TestSecurity(user = "admin", roles = {"ADMIN"})
    public void testCreateCliente() {
        Cliente newCliente = new Cliente();
        newCliente.nome = "New Client";
        newCliente.email = "new@client.com";
        newCliente.creditosDisponiveis = 50;
        newCliente.creditosTotaisComprados = 50;
        newCliente.creditosUtilizados = 0;
        newCliente.status = "ACTIVE";
        newCliente.apiKey = "some-key";
        // dates are required by @NotNull validation on Entity, even if overwritten by backend
        newCliente.dataCriacao = Instant.now();
        newCliente.dataAtualizacao = Instant.now();

        given()
                .contentType(ContentType.JSON)
                .body(newCliente)
                .when()
                .post("/clientes")
                .then()
                .statusCode(201)
                .body("email", equalTo("new@client.com"));
    }

    @Test
    @TestSecurity(user = "admin", roles = {"ADMIN"})
    public void testAddCreditos() {
        CreditoUpdateRequest req = new CreditoUpdateRequest("Updated Name", 50);

        given()
                .contentType(ContentType.JSON)
                .body(req)
                .when()
                .patch("/clientes/" + clienteId + "/creditos")
                .then()
                .statusCode(200)
                .body("creditosDisponiveis", equalTo(150)) // 100 + 50
                .body("nome", equalTo("Updated Name"));
    }
}
