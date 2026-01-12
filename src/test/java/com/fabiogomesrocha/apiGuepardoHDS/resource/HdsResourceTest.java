package com.fabiogomesrocha.apiGuepardoHDS.resource;

import com.fabiogomesrocha.apiGuepardoHDS.dto.HdsClientSyncRequest;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
public class HdsResourceTest {

    @Test
    public void testSyncNewClient() {
        HdsClientSyncRequest request = new HdsClientSyncRequest(
                "Novo Cliente",
                "novo@cliente.com",
                "Empresa Teste",
                "123456789",
                100
        );

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/hds/sync")
                .then()
                .statusCode(201)
                .body("email", equalTo("novo@cliente.com"))
                .body("nome", equalTo("Novo Cliente"))
                .body("creditosDisponiveis", equalTo(100))
                .body("creditosTotaisComprados", equalTo(100));
    }

    @Test
    public void testSyncExistingClientAddCredits() {
        // First create a client
        HdsClientSyncRequest request1 = new HdsClientSyncRequest(
                "Cliente Existente",
                "existente@cliente.com",
                "Empresa X",
                "987654321",
                50
        );

        given()
                .contentType(ContentType.JSON)
                .body(request1)
                .when()
                .post("/hds/sync")
                .then()
                .statusCode(201);

        // Now update it and add more credits
        HdsClientSyncRequest request2 = new HdsClientSyncRequest(
                "Cliente Existente Atualizado",
                "existente@cliente.com",
                "Empresa X Updated",
                "987654321",
                50
        );

        given()
                .contentType(ContentType.JSON)
                .body(request2)
                .when()
                .post("/hds/sync")
                .then()
                .statusCode(200)
                .body("email", equalTo("existente@cliente.com"))
                .body("nome", equalTo("Cliente Existente Atualizado")) // Name updated
                .body("empresa", equalTo("Empresa X Updated")) // Company updated
                .body("creditosDisponiveis", equalTo(100)) // 50 + 50
                .body("creditosTotaisComprados", equalTo(100));
    }
}
