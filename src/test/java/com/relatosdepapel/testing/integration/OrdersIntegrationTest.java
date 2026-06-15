package com.relatosdepapel.testing.integration;

import com.relatosdepapel.testing.support.*;
import io.restassured.common.mapper.TypeRef;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Tag("integration")
@DisplayName("Pruebas de Integración - Orders Service")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class OrdersIntegrationTest {

    private static final CatalogueClient catalogueClient = new CatalogueClient();
    private static final OrdersClient ordersClient = new OrdersClient();
    
    private static Long testBookId;
    private static Long testOrderId;
    private static final String uniqueIsbn = "ISBN-ORDER-" + System.currentTimeMillis();

    @BeforeAll
    public static void setupDependencies() {
        // En primer lugar creamos un libro en el catálogo para poder realizar pedidos válidos
        BookTestDto payload = BookTestDto.builder()
                .title("El amor en los tiempos del cólera")
                .author("Gabriel García Márquez")
                .publicationDate("1985-03-06")
                .isbn(uniqueIsbn)
                .category("Novela")
                .visibility(true)
                .unitPrice(new BigDecimal("24.99"))
                .stock(30)
                .rating(4.7)
                .build();

        Response response = catalogueClient.createBook(payload);
        assertEquals(200, response.getStatusCode(), "Debe poder crearse el libro previo en catálogo");
        BookTestDto created = response.as(BookTestDto.class);
        testBookId = created.getId();
    }

    @Test
    @Order(1)
    @DisplayName("Crear una orden de compra válida")
    public void testCreateOrder() {
        assertNotNull(testBookId, "El libro de catálogo requerido para la orden no existe");

        OrderItemTestDto orderItem = OrderItemTestDto.builder()
                .bookId(testBookId)
                .quantity(2)
                .build();

        OrderTestDto payload = OrderTestDto.builder()
                .userId(1001L)
                .items(Collections.singletonList(orderItem))
                .build();

        Response response = ordersClient.createOrder(payload);
        assertEquals(201, response.getStatusCode());

        OrderApiResponse<OrderTestDto> apiResponse = response.as(new TypeRef<OrderApiResponse<OrderTestDto>>() {});
        assertTrue(apiResponse.isSuccess());
        assertNotNull(apiResponse.getData());
        
        OrderTestDto createdOrder = apiResponse.getData();
        assertNotNull(createdOrder.getId());
        assertEquals(1001L, createdOrder.getUserId());
        assertEquals("COMPLETED", createdOrder.getStatus());
        assertEquals(0, new BigDecimal("49.98").compareTo(createdOrder.getTotal())); // 24.99 * 2 = 49.98
        
        testOrderId = createdOrder.getId();
    }

    @Test
    @Order(2)
    @DisplayName("Consultar una orden de compra por ID")
    public void testGetOrderById() {
        assertNotNull(testOrderId, "La orden de prueba no fue creada");

        Response response = ordersClient.getOrder(testOrderId);
        assertEquals(200, response.getStatusCode());

        OrderApiResponse<OrderTestDto> apiResponse = response.as(new TypeRef<OrderApiResponse<OrderTestDto>>() {});
        assertTrue(apiResponse.isSuccess());
        
        OrderTestDto retrieved = apiResponse.getData();
        assertEquals(testOrderId, retrieved.getId());
        assertEquals(1001L, retrieved.getUserId());
        assertEquals("COMPLETED", retrieved.getStatus());
    }

    @Test
    @Order(3)
    @DisplayName("Validar consulta del historial de órdenes por usuario")
    public void testGetOrdersByUserId() {
        Response response = ordersClient.getOrdersByUser(1001L);
        assertEquals(200, response.getStatusCode());

        OrderApiResponse<List<OrderTestDto>> apiResponse = response.as(new TypeRef<OrderApiResponse<List<OrderTestDto>>>() {});
        assertTrue(apiResponse.isSuccess());
        assertNotNull(apiResponse.getData());
        assertFalse(apiResponse.getData().isEmpty());

        boolean containsOrder = apiResponse.getData().stream()
                .anyMatch(o -> o.getId().equals(testOrderId));
        assertTrue(containsOrder, "La orden creada debe estar presente en el historial del usuario");
    }

    @Test
    @Order(4)
    @DisplayName("Validar rechazo de cancelación de orden (No implementado en API)")
    public void testCancelOrderRejection() {
        assertNotNull(testOrderId, "La orden de prueba no fue creada");
        
        // Simular intento de cancelar la orden (DELETE /api/v1/orders/{id})
        Response response = ordersClient.cancelOrder(testOrderId);
        
        // Como no está implementado, debe retornar 405 Method Not Allowed o 404 Not Found
        int statusCode = response.getStatusCode();
        assertTrue(statusCode == 405 || statusCode == 404, 
                "El método DELETE no debe estar soportado para órdenes y retornar 404 o 405. Recibido: " + statusCode);
    }

    @AfterAll
    public static void cleanup() {
        if (testBookId != null) {
            catalogueClient.deleteBook(testBookId);
        }
    }
}
