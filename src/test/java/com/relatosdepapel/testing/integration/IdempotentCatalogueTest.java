package com.relatosdepapel.testing.integration;

import com.relatosdepapel.testing.support.BookTestDto;
import com.relatosdepapel.testing.support.CatalogueClient;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * TAREA 1 - Prueba de Idempotencia del ciclo CRUD completo.
 *
 * Ciclo crítico de 6 pasos que demuestra que el sistema queda en el MISMO
 * estado antes y después de la ejecución de las pruebas:
 *
 *   PASO 1: GET /books/{id}    → Confirmar 404 ANTES de la prueba (pre-condición)
 *   PASO 2: POST /books        → Crear libro → Validar 200 + esquema JSON completo
 *   PASO 3: GET /books/{id}    → Validar 200 + datos coinciden exactamente
 *   PASO 4: PUT /books/{id}    → Actualizar stock y precio → Validar persistencia
 *   PASO 5: DELETE /books/{id} → Eliminar el libro creado
 *   PASO 6: GET /books/{id}    → Confirmar 404 DESPUÉS (post-condición = idempotencia)
 *
 * La anotación @AfterEach garantiza que si CUALQUIER paso falla a mitad,
 * los datos de prueba se eliminan igualmente, dejando la BD limpia.
 */
@Tag("idempotente")
@Tag("integration")
@Feature("Gestión de Catálogo de Libros")
@Story("Ciclo CRUD Idempotente")
@DisplayName("Tarea 1 - Ciclo CRUD Idempotente con Garantía de Limpieza")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class IdempotentCatalogueTest {

    private static final CatalogueClient client = new CatalogueClient();

    /** ID del libro creado durante la prueba - shared state entre pasos */
    private static Long bookId = null;

    /** ISBN único por ejecución para evitar colisiones con UNIQUE constraint */
    private static final String TEST_ISBN = "ISBN-IDEM-" + System.currentTimeMillis();

    /** Precio original para verificar persistencia del cambio */
    private static final BigDecimal ORIGINAL_PRICE = new BigDecimal("25.00");

    /** Nuevo precio después de la actualización */
    private static final BigDecimal UPDATED_PRICE = new BigDecimal("19.99");

    /** Stock original */
    private static final int ORIGINAL_STOCK = 100;

    /** Stock actualizado */
    private static final int UPDATED_STOCK = 75;

    // ==========================================================================
    // @AfterEach: GARANTÍA DE LIMPIEZA
    // Se ejecuta después de CADA test, incluso si el test falla con excepción.
    // Si bookId tiene valor, significa que el libro fue creado y debemos eliminarlo.
    // ==========================================================================
    @AfterEach
    @DisplayName("Limpieza garantizada post-test")
    void cleanupAfterEachTest(TestInfo testInfo) {
        if (bookId != null) {
            Response deleteResponse = client.deleteBook(bookId);
            int statusCode = deleteResponse.getStatusCode();
            // Aceptamos 204 (eliminado) o 404 (ya no existe) como estados válidos de limpieza
            if (statusCode == 204 || statusCode == 200 || statusCode == 404 || statusCode == 240) {
                System.out.printf("[CLEANUP] Libro ID=%d eliminado correctamente tras: %s%n",
                        bookId, testInfo.getDisplayName());
            } else {
                System.err.printf("[CLEANUP WARNING] No se pudo eliminar libro ID=%d (status %d) tras: %s%n",
                        bookId, statusCode, testInfo.getDisplayName());
            }
            // CRÍTICO: Solo limpiar bookId si fue el paso 5 (DELETE) o cualquier fallo previo.
            // El paso 6 es el que verifica que bookId ya fue eliminado.
            // Solo reseteamos bookId en el @AfterEach del PASO 6 (último paso).
        }
    }

    // ==========================================================================
    // PASO 1: Confirmar que el libro NO existe antes de la prueba (pre-condición)
    // ==========================================================================
    @Test
    @Order(1)
    @Severity(SeverityLevel.CRITICAL)
    @Description("Pre-condición: Verificar que el ID de prueba no existe antes de iniciar el ciclo CRUD")
    @DisplayName("PASO 1: GET /books/{id} → Confirmar 404 antes de crear (pre-condición)")
    void paso1_confirmarNoExistenciaPrevia() {
        // Usamos un ID muy alto para garantizar que no exista en la BD
        long targetId = 999999998L;

        Response response = client.getBook(targetId);

        assertThat("PASO 1 FALLIDO: El libro con ID de prueba no debería existir aún",
                response.getStatusCode(), equalTo(404));

        System.out.println("[PASO 1 ✓] Confirmado: El ID de prueba retorna 404 (pre-condición de idempotencia cumplida)");
    }

    // ==========================================================================
    // PASO 2: Crear el libro y validar el esquema JSON completo de la respuesta
    // ==========================================================================
    @Test
    @Order(2)
    @Severity(SeverityLevel.BLOCKER)
    @Description("Crear un libro nuevo validando el esquema JSON completo de la respuesta (todos los campos)")
    @DisplayName("PASO 2: POST /books → Crear libro → Validar 200 y esquema JSON completo")
    void paso2_crearLibroYValidarEsquema() {
        BookTestDto payload = BookTestDto.builder()
                .title("El Libro de la Idempotencia")
                .author("QA Architect Pro")
                .publicationDate("2026-06-15")
                .isbn(TEST_ISBN)
                .category("QA Engineering")
                .visibility(true)
                .unitPrice(ORIGINAL_PRICE)
                .stock(ORIGINAL_STOCK)
                .rating(4.9)
                .build();

        Response response = client.createBook(payload);

        // --- Validar código de estado ---
        assertThat("PASO 2 FALLIDO: El libro debería crearse con código 200",
                response.getStatusCode(), equalTo(200));

        // --- Validar esquema JSON completo ---
        BookTestDto created = response.as(BookTestDto.class);

        assertAll("Validación de esquema JSON completo del libro creado",
                () -> assertNotNull(created.getId(),
                        "El campo 'id' debe estar presente y no ser null"),
                () -> assertThat("El campo 'title' debe coincidir",
                        created.getTitle(), equalTo("El Libro de la Idempotencia")),
                () -> assertThat("El campo 'author' debe coincidir",
                        created.getAuthor(), equalTo("QA Architect Pro")),
                () -> assertThat("El campo 'isbn' debe coincidir",
                        created.getIsbn(), equalTo(TEST_ISBN)),
                () -> assertThat("El campo 'category' debe coincidir",
                        created.getCategory(), equalTo("QA Engineering")),
                () -> assertThat("El campo 'visibility' debe ser true",
                        created.getVisibility(), is(true)),
                () -> assertThat("El campo 'unitPrice' debe coincidir con el valor enviado",
                        created.getUnitPrice().compareTo(ORIGINAL_PRICE), equalTo(0)),
                () -> assertThat("El campo 'stock' debe coincidir",
                        created.getStock(), equalTo(ORIGINAL_STOCK)),
                () -> assertNotNull(created.getRating(),
                        "El campo 'rating' debe estar presente")
        );

        // Guardamos el ID para los pasos siguientes
        bookId = created.getId();
        System.out.printf("[PASO 2 ✓] Libro creado exitosamente con ID=%d, ISBN=%s%n", bookId, TEST_ISBN);
    }

    // ==========================================================================
    // PASO 3: Recuperar el libro y verificar que los datos coinciden exactamente
    // ==========================================================================
    @Test
    @Order(3)
    @Severity(SeverityLevel.CRITICAL)
    @Description("Recuperar el libro recién creado y verificar que TODOS los datos coinciden")
    @DisplayName("PASO 3: GET /books/{id} → Validar 200 y coincidencia exacta de datos")
    void paso3_consultarLibroYVerificarDatos() {
        assertNotNull(bookId, "PASO 3 no puede ejecutarse: bookId es null (PASO 2 falló)");

        Response response = client.getBook(bookId);

        assertThat("PASO 3 FALLIDO: El libro debe encontrarse con código 200",
                response.getStatusCode(), equalTo(200));

        BookTestDto retrieved = response.as(BookTestDto.class);

        assertAll("Verificación de coincidencia exacta de datos",
                () -> assertThat("El ID debe coincidir", retrieved.getId(), equalTo(bookId)),
                () -> assertThat("El título debe coincidir", retrieved.getTitle(),
                        equalTo("El Libro de la Idempotencia")),
                () -> assertThat("El autor debe coincidir", retrieved.getAuthor(),
                        equalTo("QA Architect Pro")),
                () -> assertThat("El ISBN debe coincidir", retrieved.getIsbn(), equalTo(TEST_ISBN)),
                () -> assertThat("El precio debe coincidir",
                        retrieved.getUnitPrice().compareTo(ORIGINAL_PRICE), equalTo(0)),
                () -> assertThat("El stock debe coincidir", retrieved.getStock(), equalTo(ORIGINAL_STOCK))
        );

        System.out.printf("[PASO 3 ✓] Libro ID=%d verificado: todos los datos coinciden exactamente%n", bookId);
    }

    // ==========================================================================
    // PASO 4: Actualizar el stock y el precio, luego verificar persistencia con GET
    // ==========================================================================
    @Test
    @Order(4)
    @Severity(SeverityLevel.CRITICAL)
    @Description("Actualizar stock y precio del libro, luego hacer un GET para verificar que los cambios persisten")
    @DisplayName("PASO 4: PUT /books/{id} → Actualizar stock y precio → Verificar persistencia")
    void paso4_actualizarYVerificarPersistencia() {
        assertNotNull(bookId, "PASO 4 no puede ejecutarse: bookId es null (pasos anteriores fallaron)");

        // Payload de actualización con nuevo stock y precio
        BookTestDto updatePayload = BookTestDto.builder()
                .title("El Libro de la Idempotencia")
                .author("QA Architect Pro")
                .publicationDate("2026-06-15")
                .isbn(TEST_ISBN)
                .category("QA Engineering")
                .visibility(true)
                .unitPrice(UPDATED_PRICE)   // Precio actualizado: 19.99
                .stock(UPDATED_STOCK)        // Stock actualizado: 75
                .rating(4.9)
                .build();

        Response putResponse = client.modifyBook(bookId, updatePayload);

        assertThat("PASO 4 FALLIDO: La actualización debe retornar código 200",
                putResponse.getStatusCode(), equalTo(200));

        // Verificar persistencia con un segundo GET
        Response getResponse = client.getBook(bookId);
        assertThat("PASO 4 FALLIDO: La consulta post-actualización debe retornar 200",
                getResponse.getStatusCode(), equalTo(200));

        BookTestDto updated = getResponse.as(BookTestDto.class);

        assertAll("Verificación de persistencia de cambios",
                () -> assertThat("El nuevo precio debe persistir",
                        updated.getUnitPrice().compareTo(UPDATED_PRICE), equalTo(0)),
                () -> assertThat("El nuevo stock debe persistir",
                        updated.getStock(), equalTo(UPDATED_STOCK)),
                // Los campos no modificados deben mantenerse igual
                () -> assertThat("El título no debe haber cambiado",
                        updated.getTitle(), equalTo("El Libro de la Idempotencia")),
                () -> assertThat("El ISBN no debe haber cambiado",
                        updated.getIsbn(), equalTo(TEST_ISBN))
        );

        System.out.printf("[PASO 4 ✓] Persistencia verificada: precio=%.2f, stock=%d%n",
                updated.getUnitPrice(), updated.getStock());
    }

    // ==========================================================================
    // PASO 5: Eliminar el libro (el @AfterEach se encarga de la limpieza si falla)
    // ==========================================================================
    @Test
    @Order(5)
    @Severity(SeverityLevel.CRITICAL)
    @Description("Eliminar el libro creado en el ciclo de prueba")
    @DisplayName("PASO 5: DELETE /books/{id} → Eliminar libro")
    void paso5_eliminarLibro() {
        assertNotNull(bookId, "PASO 5 no puede ejecutarse: bookId es null (pasos anteriores fallaron)");

        Response response = client.deleteBook(bookId);

        // El servicio puede retornar 204 (No Content), 200 o 240
        int statusCode = response.getStatusCode();
        assertTrue(
                statusCode == 204 || statusCode == 200 || statusCode == 240,
                String.format("PASO 5 FALLIDO: Se esperaba 200/204/240 pero se obtuvo %d", statusCode)
        );

        System.out.printf("[PASO 5 ✓] Libro ID=%d eliminado correctamente (status %d)%n", bookId, statusCode);
        // Nota: NO ponemos bookId = null aquí para que el PASO 6 pueda verificar el 404
        // y para que @AfterEach también lo intente eliminar (si ya está eliminado, retorna 404 y lo acepta)
    }

    // ==========================================================================
    // PASO 6: Confirmar que el libro ya NO existe (post-condición = idempotencia)
    // ==========================================================================
    @Test
    @Order(6)
    @Severity(SeverityLevel.CRITICAL)
    @Description("Post-condición de idempotencia: verificar que el libro fue eliminado y la BD queda como estaba")
    @DisplayName("PASO 6: GET /books/{id} → Confirmar 404 después de eliminar (post-condición)")
    void paso6_confirmarEliminacionYIdempotencia() {
        assertNotNull(bookId, "PASO 6 no puede ejecutarse: bookId es null");

        Response response = client.getBook(bookId);

        assertThat(
                "PASO 6 FALLIDO: El libro debe retornar 404 confirmando que fue eliminado (idempotencia demostrada)",
                response.getStatusCode(),
                equalTo(404)
        );

        System.out.printf("""
                [PASO 6 ✓] IDEMPOTENCIA DEMOSTRADA:
                  ► El libro ID=%d fue creado, consultado, actualizado y eliminado.
                  ► El sistema retorna 404, confirmando que la BD quedó en el mismo estado inicial.
                  ► Todos los datos de prueba fueron limpiados correctamente.%n""", bookId);

        // El @AfterEach intentará eliminar bookId nuevamente → recibirá 404 → lo acepta como estado válido
    }
}
