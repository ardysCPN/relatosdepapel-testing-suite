package com.relatosdepapel.testing.e2e;

import com.relatosdepapel.testing.support.*;
import io.restassured.common.mapper.TypeRef;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

@Tag("e2e")
@DisplayName("Prueba End-To-End (E2E) - Flujo de Compra Completo")
public class EndToEndTest {

    // Instanciamos los clientes configurados para usar el Gateway (true)
    private final CatalogueClient catalogueGatewayClient = new CatalogueClient(true);
    private final OrdersClient ordersGatewayClient = new OrdersClient(true);

    private static final String uniqueIsbn = "ISBN-E2E-" + System.currentTimeMillis();
    private Long bookId;
    private Long orderId;

    @Test
    @DisplayName("Ejecutar flujo completo: Crear Libro -> Buscar Libro -> Crear Orden -> Buscar Orden -> Validar Stock Final")
    public void testCompletePurchaseFlow() {
        // --- 1. Crear libro ---
        BookTestDto bookPayload = BookTestDto.builder()
                .title("Crónica de una muerte anunciada")
                .author("Gabriel García Márquez")
                .publicationDate("1981-03-01")
                .isbn(uniqueIsbn)
                .category("Novela")
                .visibility(true)
                .unitPrice(new BigDecimal("15.50"))
                .stock(20)
                .rating(4.6)
                .build();

        Response createBookResp = catalogueGatewayClient.createBook(bookPayload);
        assertEquals(200, createBookResp.getStatusCode(), "Fallo al crear libro vía Gateway");
        
        BookTestDto createdBook = createBookResp.as(BookTestDto.class);
        assertNotNull(createdBook.getId(), "El ID del libro creado es nulo");
        bookId = createdBook.getId();
        
        // --- 2. Consultar libro ---
        Response getBookResp = catalogueGatewayClient.getBook(bookId);
        assertEquals(200, getBookResp.getStatusCode(), "Fallo al obtener libro vía Gateway");
        
        BookTestDto retrievedBook = getBookResp.as(BookTestDto.class);
        assertEquals(bookId, retrievedBook.getId());
        assertEquals("Crónica de una muerte anunciada", retrievedBook.getTitle());
        assertEquals(20, retrievedBook.getStock(), "El stock inicial debería ser 20");

        // --- 3. Crear orden ---
        OrderItemTestDto orderItem = OrderItemTestDto.builder()
                .bookId(bookId)
                .quantity(3) // Compra de 3 libros
                .build();

        OrderTestDto orderPayload = OrderTestDto.builder()
                .userId(2002L)
                .items(Collections.singletonList(orderItem))
                .build();

        Response createOrderResp = ordersGatewayClient.createOrder(orderPayload);
        assertEquals(201, createOrderResp.getStatusCode(), "Fallo al crear la orden vía Gateway");

        OrderApiResponse<OrderTestDto> apiResponse = createOrderResp.as(new TypeRef<OrderApiResponse<OrderTestDto>>() {});
        assertTrue(apiResponse.isSuccess());
        
        OrderTestDto createdOrder = apiResponse.getData();
        assertNotNull(createdOrder.getId());
        orderId = createdOrder.getId();
        assertEquals("COMPLETED", createdOrder.getStatus());
        assertEquals(0, new BigDecimal("46.50").compareTo(createdOrder.getTotal()), "El total de la compra debería ser 46.50 (15.50 * 3)");

        // --- 4. Consultar orden ---
        Response getOrderResp = ordersGatewayClient.getOrder(orderId);
        assertEquals(200, getOrderResp.getStatusCode(), "Fallo al consultar la orden vía Gateway");

        OrderApiResponse<OrderTestDto> apiResponseRetrieved = getOrderResp.as(new TypeRef<OrderApiResponse<OrderTestDto>>() {});
        assertTrue(apiResponseRetrieved.isSuccess());
        assertEquals(orderId, apiResponseRetrieved.getData().getId());
        assertEquals("COMPLETED", apiResponseRetrieved.getData().getStatus());

        // --- 5. Validar respuesta final (Descuento de Stock en catálogo) ---
        Response getBookAfterResp = catalogueGatewayClient.getBook(bookId);
        assertEquals(200, getBookAfterResp.getStatusCode());
        
        BookTestDto bookAfter = getBookAfterResp.as(BookTestDto.class);
        int expectedStock = 20 - 3; // 17
        assertEquals(expectedStock, bookAfter.getStock(), "El stock en catálogo no se decrementó correctamente tras la compra");
    }

    @AfterEach
    public void cleanup() {
        if (bookId != null) {
            catalogueGatewayClient.deleteBook(bookId);
        }
    }
}
