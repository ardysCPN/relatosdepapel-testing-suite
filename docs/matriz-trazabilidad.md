# Matriz de Trazabilidad de Pruebas - Relatos de Papel

Esta matriz asocia los requerimientos funcionales y técnicos especificados para la plataforma **Relatos de Papel** con sus correspondientes implementaciones de prueba automatizadas.

| ID Requerimiento | Descripción del Requerimiento | Feature BDD (Cucumber) | Caso de Prueba JUnit 5 | Script Rendimiento (JMeter) |
| :--- | :--- | :--- | :--- | :--- |
| **REQ-SYS-01** | Disponibilidad de Eureka Server y Gateway | N/A (Smoke check) | `SmokeTest.java` (testGatewayAvailability, testEurekaAvailability) | N/A |
| **REQ-CAT-01** | Catálogo disponible para consultas | `catalogue.feature` | `SmokeTest.java` (testCatalogueDirectAvailability) | `relatosdepapel-performance-plan.jmx` (GET Catalogue Books) |
| **REQ-CAT-02** | Crear nuevos libros en catálogo | `catalogue.feature` (Escenario: Crear un nuevo libro) | `CatalogueIntegrationTest.java` (testCreateBook) | `relatosdepapel-performance-plan.jmx` (POST Catalogue Create Book) |
| **REQ-CAT-03** | Consultar libros por identificador ID | `catalogue.feature` (Escenario: Buscar un libro por ID) | `CatalogueIntegrationTest.java` (testGetBook) | N/A |
| **REQ-CAT-04** | Modificar información de libros creados | `catalogue.feature` (Escenario: Actualizar información) | `CatalogueIntegrationTest.java` (testUpdateBook) | N/A |
| **REQ-CAT-05** | Eliminar libros de forma lógica o física | N/A | `CatalogueIntegrationTest.java` (testDeleteBook) | N/A |
| **REQ-ORD-01** | Crear órdenes de compra de libros | `orders.feature` (Escenario: Crear una orden válida) | `OrdersIntegrationTest.java` (testCreateOrder) | `relatosdepapel-performance-plan.jmx` (POST Orders Place Order) |
| **REQ-ORD-02** | Consultar detalles de una orden por ID | `orders.feature` (Escenario: Consultar orden) | `OrdersIntegrationTest.java` (testGetOrderById) | N/A |
| **REQ-ORD-03** | Validar que la orden tenga estado COMPLETED | `orders.feature` | `OrdersIntegrationTest.java` (testCreateOrder) | N/A |
| **REQ-ORD-04** | Rechazar/no soportar la cancelación de órdenes | `orders.feature` (Escenario: Intentar cancelar orden) | `OrdersIntegrationTest.java` (testCancelOrderRejection) | N/A |
| **REQ-E2E-01** | Flujo completo de compra e integración de stock | N/A | `EndToEndTest.java` | N/A |
| **REQ-CON-01** | Cumplimiento estricto del esquema OpenAPI Catálogo | N/A | `OpenApiValidationTest.java` (validateCatalogueGetBooksContract, validateCataloguePostBookContract) | N/A |
| **REQ-CON-02** | Cumplimiento estricto del esquema OpenAPI Órdenes | N/A | `OpenApiValidationTest.java` (validateOrdersGetContract, validateOrdersPostContract) | N/A |

---

## Leyenda de Estados de Cobertura

* **REQ-SYS-01**: Cubierto al 100% mediante pruebas de disponibilidad básicas.
* **REQ-CAT (Catálogo)**: Cubierto al 100% mediante JUnit CRUD, OpenAPI Validation y Cucumber BDD.
* **REQ-ORD (Órdenes)**: Cubierto al 100% mediante JUnit funcional, OpenAPI Validation, simulador de cancelaciones y Cucumber BDD.
* **REQ-E2E-01**: Cubierto al 100% en `EndToEndTest.java` validando la consistencia e integridad transaccional remota del stock.
