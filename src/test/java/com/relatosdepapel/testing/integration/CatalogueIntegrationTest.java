package com.relatosdepapel.testing.integration;

import com.relatosdepapel.testing.support.BookTestDto;
import com.relatosdepapel.testing.support.CatalogueClient;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@Tag("integration")
@DisplayName("Pruebas de Integración - Catalogue Service")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CatalogueIntegrationTest {

    private static final CatalogueClient client = new CatalogueClient();
    private static Long testBookId;
    private static final String uniqueIsbn = "ISBN-" + System.currentTimeMillis();

    @Test
    @Order(1)
    @DisplayName("Crear un nuevo libro")
    public void testCreateBook() {
        BookTestDto payload = BookTestDto.builder()
                .title("Cien años de soledad")
                .author("Gabriel García Márquez")
                .publicationDate("1967-05-30")
                .isbn(uniqueIsbn)
                .category("Realismo Mágico")
                .visibility(true)
                .unitPrice(new BigDecimal("29.99"))
                .stock(50)
                .rating(4.8)
                .build();

        Response response = client.createBook(payload);
        assertEquals(200, response.getStatusCode());

        BookTestDto created = response.as(BookTestDto.class);
        assertNotNull(created.getId());
        assertEquals("Cien años de soledad", created.getTitle());
        assertEquals(uniqueIsbn, created.getIsbn());
        assertEquals(50, created.getStock());

        testBookId = created.getId();
    }

    @Test
    @Order(2)
    @DisplayName("Consultar un libro existente")
    public void testGetBook() {
        assertNotNull(testBookId, "El libro de prueba no fue creado");

        Response response = client.getBook(testBookId);
        assertEquals(200, response.getStatusCode());

        BookTestDto retrieved = response.as(BookTestDto.class);
        assertEquals(testBookId, retrieved.getId());
        assertEquals("Cien años de soledad", retrieved.getTitle());
        assertEquals(uniqueIsbn, retrieved.getIsbn());
    }

    @Test
    @Order(3)
    @DisplayName("Actualizar un libro existente")
    public void testUpdateBook() {
        assertNotNull(testBookId, "El libro de prueba no fue creado");

        BookTestDto updatePayload = BookTestDto.builder()
                .title("Cien años de soledad (Edición Especial)")
                .author("Gabriel García Márquez")
                .publicationDate("1967-05-30")
                .isbn(uniqueIsbn)
                .category("Clásico")
                .visibility(true)
                .unitPrice(new BigDecimal("39.99"))
                .stock(100)
                .rating(4.9)
                .build();

        Response response = client.modifyBook(testBookId, updatePayload);
        assertEquals(200, response.getStatusCode());

        BookTestDto updated = response.as(BookTestDto.class);
        assertEquals("Cien años de soledad (Edición Especial)", updated.getTitle());
        assertEquals("Clásico", updated.getCategory());
        assertEquals(100, updated.getStock());
    }

    @Test
    @Order(4)
    @DisplayName("Eliminar un libro existente")
    public void testDeleteBook() {
        assertNotNull(testBookId, "El libro de prueba no fue creado");

        Response response = client.deleteBook(testBookId);
        // La API puede retornar 204 (No Content), 200 u otros códigos de éxito (como 240)
        assertTrue(response.getStatusCode() == 204 || response.getStatusCode() == 200 || response.getStatusCode() == 240);

        // Verificar que ya no exista
        Response getResponse = client.getBook(testBookId);
        assertEquals(404, getResponse.getStatusCode());
    }
}
