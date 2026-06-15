package com.relatosdepapel.testing.contract;

import com.relatosdepapel.testing.support.BookTestDto;
import com.relatosdepapel.testing.support.OrderItemTestDto;
import com.relatosdepapel.testing.support.OrderTestDto;
import com.relatosdepapel.testing.support.TestConfig;
import com.atlassian.oai.validator.restassured.OpenApiValidationFilter;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.util.Collections;

import static org.hamcrest.Matchers.notNullValue;

@Tag("contract")
@DisplayName("Validación de Contratos - OpenAPI Spec Compliance")
public class OpenApiValidationTest {

    private static OpenApiValidationFilter catalogueFilter;
    private static OpenApiValidationFilter ordersFilter;

    @BeforeAll
    public static void setupFilters() {
        catalogueFilter = new OpenApiValidationFilter("payloads/catalogue-openapi.yaml");
        ordersFilter = new OpenApiValidationFilter("payloads/orders-openapi.yaml");
    }

    @Test
    @DisplayName("Validar contrato OpenAPI para GET /api/v1/books")
    public void validateCatalogueGetBooksContract() {
        RestAssured.given()
                .baseUri(TestConfig.getCatalogueUrl())
                .filter(catalogueFilter)
                .contentType(ContentType.JSON)
                .when()
                .get("/api/v1/books")
                .then()
                .statusCode(200);
    }

    @Test
    @DisplayName("Validar contrato OpenAPI para POST /api/v1/books")
    public void validateCataloguePostBookContract() {
        BookTestDto payload = BookTestDto.builder()
                .title("Cazadores de microservicios")
                .author("QA Architect")
                .publicationDate("2026-06-15")
                .isbn("ISBN-CONTRACT-" + System.currentTimeMillis())
                .category("Tecnología")
                .visibility(true)
                .unitPrice(new BigDecimal("19.99"))
                .stock(10)
                .rating(4.5)
                .build();

        BookTestDto created = RestAssured.given()
                .baseUri(TestConfig.getCatalogueUrl())
                .filter(catalogueFilter)
                .contentType(ContentType.JSON)
                .body(payload)
                .when()
                .post("/api/v1/books")
                .then()
                .statusCode(200)
                .extract()
                .as(BookTestDto.class);

        // Limpieza de datos sin el filtro para evitar interferencias
        RestAssured.given()
                .baseUri(TestConfig.getCatalogueUrl())
                .contentType(ContentType.JSON)
                .pathParam("id", created.getId())
                .when()
                .delete("/api/v1/books/{id}")
                .then()
                .statusCode(204);
    }

    @Test
    @DisplayName("Validar contrato OpenAPI para GET /api/v1/orders")
    public void validateOrdersGetContract() {
        RestAssured.given()
                .baseUri(TestConfig.getOrdersUrl())
                .filter(ordersFilter)
                .contentType(ContentType.JSON)
                .when()
                .get("/api/v1/orders")
                .then()
                .statusCode(200);
    }

    @Test
    @DisplayName("Validar contrato OpenAPI para POST /api/v1/orders")
    public void validateOrdersPostContract() {
        // Primero creamos temporalmente un libro en catálogo (sin filtro) para obtener un ID real
        BookTestDto bookPayload = BookTestDto.builder()
                .title("Libro para contrato de orden")
                .author("QA Writer")
                .publicationDate("2026-06-15")
                .isbn("ISBN-CONTRACT-O-" + System.currentTimeMillis())
                .category("Contratos")
                .visibility(true)
                .unitPrice(new BigDecimal("9.99"))
                .stock(15)
                .rating(4.0)
                .build();

        BookTestDto createdBook = RestAssured.given()
                .baseUri(TestConfig.getCatalogueUrl())
                .contentType(ContentType.JSON)
                .body(bookPayload)
                .when()
                .post("/api/v1/books")
                .then()
                .statusCode(200)
                .extract()
                .as(BookTestDto.class);

        // Crear una orden válida usando el filtro OpenAPI para validar request y response schemas
        OrderItemTestDto orderItem = OrderItemTestDto.builder()
                .bookId(createdBook.getId())
                .quantity(1)
                .build();

        OrderTestDto orderPayload = OrderTestDto.builder()
                .userId(9999L)
                .items(Collections.singletonList(orderItem))
                .build();

        RestAssured.given()
                .baseUri(TestConfig.getOrdersUrl())
                .filter(ordersFilter)
                .contentType(ContentType.JSON)
                .body(orderPayload)
                .when()
                .post("/api/v1/orders")
                .then()
                .statusCode(201)
                .body("success", notNullValue())
                .body("message", notNullValue())
                .body("data", notNullValue());

        // Limpieza de datos
        RestAssured.given()
                .baseUri(TestConfig.getCatalogueUrl())
                .contentType(ContentType.JSON)
                .pathParam("id", createdBook.getId())
                .when()
                .delete("/api/v1/books/{id}")
                .then()
                .statusCode(204);
    }
}
