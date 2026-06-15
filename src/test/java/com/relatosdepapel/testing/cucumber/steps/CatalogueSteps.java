package com.relatosdepapel.testing.cucumber.steps;

import com.relatosdepapel.testing.support.BookTestDto;
import com.relatosdepapel.testing.support.CatalogueClient;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Entonces;
import io.cucumber.java.es.Y;
import io.restassured.response.Response;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class CatalogueSteps {

    private final CatalogueClient client = new CatalogueClient();
    private BookTestDto inputBook;
    private Response response;
    private Long createdBookId;
    private BookTestDto createdBook;

    @Dado("que tengo los datos de un nuevo libro")
    public void tengoDatosNuevoLibro(DataTable dataTable) {
        Map<String, String> data = dataTable.asMap(String.class, String.class);
        String uniqueIsbn = data.get("isbn") + "-" + System.currentTimeMillis();
        
        inputBook = BookTestDto.builder()
                .title(data.get("title"))
                .author(data.get("author"))
                .publicationDate(data.get("publicationDate"))
                .isbn(uniqueIsbn)
                .category(data.get("category"))
                .visibility(Boolean.parseBoolean(data.get("visibility")))
                .unitPrice(new BigDecimal(data.get("unitPrice")))
                .stock(Integer.parseInt(data.get("stock")))
                .rating(Double.parseDouble(data.get("rating")))
                .build();
    }

    @Cuando("envío una solicitud POST para crear el libro")
    public void envioSolicitudPOSTCrearLibro() {
        response = client.createBook(inputBook);
    }

    @Entonces("el libro se crea exitosamente con código {int}")
    public void elLibroSeCreaExitosamenteConCodigo(int expectedStatus) {
        assertEquals(expectedStatus, response.getStatusCode());
        createdBook = response.as(BookTestDto.class);
        createdBookId = createdBook.getId();
    }

    @Y("la respuesta contiene un ID de libro válido")
    public void respuestaContieneIDValido() {
        assertNotNull(createdBookId);
        // Limpiar después de la prueba
        client.deleteBook(createdBookId);
    }

    @Dado("que he creado un libro en el catálogo")
    public void heCreadoUnLibroEnElCatalogo() {
        inputBook = BookTestDto.builder()
                .title("Ficciones")
                .author("Jorge Luis Borges")
                .publicationDate("1944-01-01")
                .isbn("ISBN-CUCUMBER-" + System.currentTimeMillis())
                .category("Ficción")
                .visibility(true)
                .unitPrice(new BigDecimal("14.99"))
                .stock(60)
                .rating(4.9)
                .build();
        response = client.createBook(inputBook);
        assertEquals(200, response.getStatusCode());
        createdBook = response.as(BookTestDto.class);
        createdBookId = createdBook.getId();
    }

    @Cuando("consulto el libro por su ID")
    public void consultoElLibroPorSuID() {
        response = client.getBook(createdBookId);
    }

    @Entonces("el catálogo responde con código {int}")
    public void elCatalogoRespondeConCodigo(int expectedStatus) {
        assertEquals(expectedStatus, response.getStatusCode());
    }

    @Y("los detalles del libro coinciden con los datos originales")
    public void detallesCoincidenConOriginales() {
        BookTestDto retrieved = response.as(BookTestDto.class);
        assertEquals(createdBookId, retrieved.getId());
        assertEquals(inputBook.getTitle(), retrieved.getTitle());
        // Limpiar
        client.deleteBook(createdBookId);
    }

    @Cuando("envío una solicitud PUT para actualizar el título a {string} y el stock a {int}")
    public void envioSolicitudPUTActualizarTituloYStock(String newTitle, int newStock) {
        BookTestDto updatePayload = BookTestDto.builder()
                .title(newTitle)
                .author(createdBook.getAuthor())
                .publicationDate(createdBook.getPublicationDate())
                .isbn(createdBook.getIsbn())
                .category(createdBook.getCategory())
                .visibility(createdBook.getVisibility())
                .unitPrice(createdBook.getUnitPrice())
                .stock(newStock)
                .rating(createdBook.getRating())
                .build();
        response = client.modifyBook(createdBookId, updatePayload);
    }

    @Entonces("el libro se actualiza exitosamente con código {int}")
    public void elLibroSeActualizaExitosamenteConCodigo(int expectedStatus) {
        assertEquals(expectedStatus, response.getStatusCode());
    }

    @Y("al consultar el libro el stock es {int}")
    public void alConsultarLibroElStockEs(int expectedStock) {
        Response getResp = client.getBook(createdBookId);
        assertEquals(200, getResp.getStatusCode());
        BookTestDto retrieved = getResp.as(BookTestDto.class);
        assertEquals(expectedStock, retrieved.getStock());
        
        // Limpiar al finalizar escenario
        client.deleteBook(createdBookId);
    }
}
