package com.relatosdepapel.testing.smoke;

import com.relatosdepapel.testing.support.TestConfig;
import io.restassured.RestAssured;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;

@Tag("smoke")
@DisplayName("Pruebas de Humo - Disponibilidad de Servicios")
public class SmokeTest {

    @Test
    @DisplayName("Validar disponibilidad del API Gateway")
    public void testGatewayAvailability() {
        RestAssured.given()
                .baseUri(TestConfig.getGatewayUrl())
                .when()
                .get("/actuator/health")
                .then()
                .statusCode(anyOf(is(200), is(404))); // Si responde 200 o 404, el servidor HTTP del gateway está levantado
    }

    @Test
    @DisplayName("Validar disponibilidad de Eureka Server")
    public void testEurekaAvailability() {
        RestAssured.given()
                .baseUri(TestConfig.getEurekaUrl())
                .when()
                .get("/")
                .then()
                .statusCode(200);
    }

    @Test
    @DisplayName("Validar disponibilidad de Catalogue Service (Directo)")
    public void testCatalogueDirectAvailability() {
        RestAssured.given()
                .baseUri(TestConfig.getCatalogueUrl())
                .when()
                .get("/api/v1/books")
                .then()
                .statusCode(200);
    }

    @Test
    @DisplayName("Validar disponibilidad de Orders Service (Directo)")
    public void testOrdersDirectAvailability() {
        RestAssured.given()
                .baseUri(TestConfig.getOrdersUrl())
                .when()
                .get("/api/v1/orders")
                .then()
                .statusCode(200);
    }

    @Test
    @DisplayName("Validar enrutamiento del Catalogue a través del Gateway")
    public void testCatalogueGatewayAvailability() {
        RestAssured.given()
                .baseUri(TestConfig.getGatewayUrl() + TestConfig.getCataloguePath())
                .when()
                .get("/api/v1/books")
                .then()
                .statusCode(200);
    }

    @Test
    @DisplayName("Validar enrutamiento del Orders a través del Gateway")
    public void testOrdersGatewayAvailability() {
        RestAssured.given()
                .baseUri(TestConfig.getGatewayUrl() + TestConfig.getOrdersPath())
                .when()
                .get("/api/v1/orders")
                .then()
                .statusCode(200);
    }
}
