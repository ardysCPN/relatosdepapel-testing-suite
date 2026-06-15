package com.relatosdepapel.testing.cucumber.steps;

import com.relatosdepapel.testing.support.*;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Entonces;
import io.cucumber.java.es.Y;
import io.restassured.common.mapper.TypeRef;
import io.restassured.response.Response;

import java.math.BigDecimal;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

public class OrdersSteps {

    private final CatalogueClient catalogueClient = new CatalogueClient();
    private final OrdersClient ordersClient = new OrdersClient();

    private Long testBookId;
    private Long testOrderId;
    private OrderTestDto orderPayload;
    private Response response;

    @Dado("que existe un libro en el catálogo con stock disponible")
    public void existeLibroEnCatalogoConStock() {
        BookTestDto payload = BookTestDto.builder()
                .title("Cazadores de Sombras")
                .author("Cassandra Clare")
                .publicationDate("2007-03-27")
                .isbn("ISBN-ORDER-BDD-" + System.currentTimeMillis())
                .category("Fantasía")
                .visibility(true)
                .unitPrice(new BigDecimal("18.99"))
                .stock(40)
                .rating(4.5)
                .build();
        Response resp = catalogueClient.createBook(payload);
        assertEquals(200, resp.getStatusCode());
        BookTestDto created = resp.as(BookTestDto.class);
        testBookId = created.getId();
    }

    @Y("tengo los datos para crear una orden para el usuario {long}")
    public void tengoDatosParaCrearOrden(long userId) {
        assertNotNull(testBookId);
        OrderItemTestDto item = OrderItemTestDto.builder()
                .bookId(testBookId)
                .quantity(1)
                .build();
        orderPayload = OrderTestDto.builder()
                .userId(userId)
                .items(Collections.singletonList(item))
                .build();
    }

    @Cuando("envío una solicitud POST para registrar la orden de compra")
    public void envioSolicitudPOSTRegistrarOrden() {
        response = ordersClient.createOrder(orderPayload);
    }

    @Entonces("la orden se registra exitosamente con código {int}")
    public void ordenSeRegistraConCodigo(int expectedStatus) {
        assertEquals(expectedStatus, response.getStatusCode());
    }

    @Y("la respuesta indica éxito y contiene el ID de la orden")
    public void respuestaIndicaExitoYContieneID() {
        OrderApiResponse<OrderTestDto> apiResp = response.as(new TypeRef<OrderApiResponse<OrderTestDto>>() {});
        assertTrue(apiResp.isSuccess());
        assertNotNull(apiResp.getData().getId());
        testOrderId = apiResp.getData().getId();
        
        // Limpiar libro creado
        catalogueClient.deleteBook(testBookId);
    }

    @Dado("que he registrado una orden de compra válida")
    public void heRegistradoOrdenCompraValida() {
        existeLibroEnCatalogoConStock();
        tengoDatosParaCrearOrden(3003L);
        envioSolicitudPOSTRegistrarOrden();
        assertEquals(201, response.getStatusCode());
        OrderApiResponse<OrderTestDto> apiResp = response.as(new TypeRef<OrderApiResponse<OrderTestDto>>() {});
        testOrderId = apiResp.getData().getId();
    }

    @Cuando("consulto la orden de compra por su ID")
    public void consultoOrdenPorID() {
        response = ordersClient.getOrder(testOrderId);
    }

    @Entonces("el servicio responde con código {int}")
    public void servicioRespondeConCodigo(int expectedStatus) {
        assertEquals(expectedStatus, response.getStatusCode());
    }

    @Y("la respuesta contiene los detalles correctos de la orden")
    public void respuestaContieneDetallesCorrectos() {
        OrderApiResponse<OrderTestDto> apiResp = response.as(new TypeRef<OrderApiResponse<OrderTestDto>>() {});
        assertTrue(apiResp.isSuccess());
        assertEquals(testOrderId, apiResp.getData().getId());
        assertEquals(3003L, apiResp.getData().getUserId());
        
        // Limpiar libro
        catalogueClient.deleteBook(testBookId);
    }

    @Cuando("intento cancelar la orden por su ID enviando una solicitud DELETE")
    public void intentoCancelarOrdenPorID() {
        response = ordersClient.cancelOrder(testOrderId);
    }

    @Entonces("el servicio rechaza la solicitud retornando código {int} o {int}")
    public void servicioRechazaSolicitudConCodigo(int status1, int status2) {
        int code = response.getStatusCode();
        assertTrue(code == status1 || code == status2, 
                "Se esperaba código " + status1 + " o " + status2 + " pero se obtuvo " + code);
        
        // Limpiar libro
        catalogueClient.deleteBook(testBookId);
    }
}
