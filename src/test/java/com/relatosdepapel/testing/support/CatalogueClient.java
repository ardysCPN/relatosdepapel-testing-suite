package com.relatosdepapel.testing.support;

import io.restassured.response.Response;
import java.util.Map;

public class CatalogueClient extends BaseApiClient {

    public CatalogueClient() {
        super(TestConfig.getCatalogueUrl());
    }

    public CatalogueClient(boolean useGateway) {
        super(useGateway ? TestConfig.getGatewayUrl() + TestConfig.getCataloguePath() : TestConfig.getCatalogueUrl());
    }

    public Response getBooks(Map<String, ?> queryParams) {
        var spec = getSpec();
        if (queryParams != null) {
            spec.queryParams(queryParams);
        }
        return spec.when().get("/api/v1/books");
    }

    public Response getBook(Long id) {
        return getSpec()
                .pathParam("bookId", id)
                .when()
                .get("/api/v1/books/{bookId}");
    }

    public Response createBook(Object payload) {
        return getSpec()
                .body(payload)
                .when()
                .post("/api/v1/books");
    }

    public Response modifyBook(Long id, Object payload) {
        return getSpec()
                .pathParam("bookId", id)
                .body(payload)
                .when()
                .put("/api/v1/books/{bookId}");
    }

    public Response deleteBook(Long id) {
        return getSpec()
                .pathParam("bookId", id)
                .when()
                .delete("/api/v1/books/{bookId}");
    }
}
