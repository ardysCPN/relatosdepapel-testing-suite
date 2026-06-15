package com.relatosdepapel.testing.support;

import io.restassured.response.Response;

public class OrdersClient extends BaseApiClient {

    public OrdersClient() {
        super(TestConfig.getOrdersUrl());
    }

    public OrdersClient(boolean useGateway) {
        super(useGateway ? TestConfig.getGatewayUrl() + TestConfig.getOrdersPath() : TestConfig.getOrdersUrl());
    }

    public Response createOrder(Object payload) {
        return getSpec()
                .body(payload)
                .when()
                .post("/api/v1/orders");
    }

    public Response getOrder(Long id) {
        return getSpec()
                .pathParam("orderId", id)
                .when()
                .get("/api/v1/orders/{orderId}");
    }

    public Response getOrdersByUser(Long userId) {
        return getSpec()
                .pathParam("userId", userId)
                .when()
                .get("/api/v1/orders/user/{userId}");
    }

    public Response getAllOrders() {
        return getSpec()
                .when()
                .get("/api/v1/orders");
    }

    public Response cancelOrder(Long id) {
        // Enviar DELETE para simular cancelación (esta operación no está soportada y debe retornar 405 o 404)
        return getSpec()
                .pathParam("orderId", id)
                .when()
                .delete("/api/v1/orders/{orderId}");
    }
}
