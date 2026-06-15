# Especificación de Casos de Prueba - Relatos de Papel

A continuación se detallan todos los casos de prueba automatizados y los scripts de rendimiento construidos en la suite `relatosdepapel-testing-suite`.

---

## 1. Pruebas de Humo (Smoke Tests)

### TC-SMOKE-01: Disponibilidad del API Gateway
* **Método**: `GET /actuator/health` (o raíz `/` del gateway)
* **Resultado Esperado**: Estado HTTP `200 OK` (o `404 Not Found` pero respondiendo el servidor del gateway, validando que el puerto 8762 está activo).

### TC-SMOKE-02: Disponibilidad del Servidor Eureka
* **Método**: `GET /` en puerto `8761`
* **Resultado Esperado**: Estado HTTP `200 OK` y retorno del panel de administración de Eureka Server.

### TC-SMOKE-03: Disponibilidad Directa del Catálogo
* **Método**: `GET /api/v1/books` en puerto `8080`
* **Resultado Esperado**: Estado HTTP `200 OK`.

### TC-SMOKE-04: Disponibilidad Directa del Servicio de Órdenes
* **Método**: `GET /api/v1/orders` en puerto `8081`
* **Resultado Esperado**: Estado HTTP `200 OK`.

### TC-SMOKE-05: Enrutamiento de Catálogo en Gateway
* **Método**: `GET /catalogue/api/v1/books` en puerto `8762`
* **Resultado Esperado**: Estado HTTP `200 OK`, validando el correcto enrutamiento del gateway hacia el microservicio Catalogue.

### TC-SMOKE-06: Enrutamiento de Órdenes en Gateway
* **Método**: `GET /orders-service/api/v1/orders` en puerto `8762`
* **Resultado Esperado**: Estado HTTP `200 OK`, validando el correcto enrutamiento del gateway hacia el microservicio Orders.

---

## 2. Pruebas de Integración (JUnit 5 + Rest Assured)

### Catalogue Service

#### TC-INT-CAT-01: Crear Libro
* **Método**: `POST /api/v1/books`
* **Payload**: `BookTestDto` (con título, autor, unitPrice, stock, isbn único, etc.)
* **Resultado Esperado**: Código HTTP `200 OK`, retorno del objeto con un ID autogenerado, coincidencia en título e isbn.

#### TC-INT-CAT-02: Consultar Libro por ID
* **Método**: `GET /api/v1/books/{id}`
* **Resultado Esperado**: Código HTTP `200 OK`, coincidencia exacta de los campos del libro respecto a los creados previamente.

#### TC-INT-CAT-03: Actualizar Libro
* **Método**: `PUT /api/v1/books/{id}`
* **Payload**: `BookTestDto` modificado (Título y Stock actualizados)
* **Resultado Esperado**: Código HTTP `200 OK`, coincidencia en los valores actualizados.

#### TC-INT-CAT-04: Eliminar Libro
* **Método**: `DELETE /api/v1/books/{id}`
* **Resultado Esperado**: Código HTTP `204 No Content` (o `200` de éxito). Al consultar nuevamente el ID del libro, debe retornar un código de error `404 Not Found`.

### Orders Service

#### TC-INT-ORD-01: Crear Orden de Compra Válida
* **Método**: `POST /api/v1/orders`
* **Payload**: `CreateOrderRequest` con `userId` y `items` (que contienen un `bookId` real y `quantity`)
* **Resultado Esperado**: Código HTTP `201 Created`, respuesta JSON con estructura `ApiResponse` que contiene `success: true`, status `COMPLETED` y el cálculo matemático del total correcto.

#### TC-INT-ORD-02: Consultar Orden por ID
* **Método**: `GET /api/v1/orders/{id}`
* **Resultado Esperado**: Código HTTP `200 OK`, retorno de los detalles de la compra válidos.

#### TC-INT-ORD-03: Historial de Órdenes por Usuario
* **Método**: `GET /api/v1/orders/user/{userId}`
* **Resultado Esperado**: Código HTTP `200 OK`, listado que contenga la orden de compra recién creada por el usuario.

#### TC-INT-ORD-04: Intentar Cancelar Orden de Compra (Rechazo)
* **Método**: `DELETE /api/v1/orders/{id}`
* **Resultado Esperado**: Código HTTP `405 Method Not Allowed` o `404 Not Found`, verificando que la API no permite ni soporta cancelaciones de órdenes.

---

## 3. Pruebas End-to-End (E2E)

### TC-E2E-01: Flujo de Compra Completo a través del Gateway
1. **Paso 1 (POST a Gateway /catalogue)**: Crear un libro con stock = 20.
2. **Paso 2 (GET a Gateway /catalogue)**: Consultar el libro creado para verificar su stock.
3. **Paso 3 (POST a Gateway /orders-service)**: Realizar una compra de 3 unidades del libro.
4. **Paso 4 (GET a Gateway /orders-service)**: Consultar el detalle de la compra para verificar su estado `COMPLETED` y monto total.
5. **Paso 5 (GET a Gateway /catalogue)**: Consultar nuevamente el libro y verificar que el stock en catálogo se decrementó automáticamente a `17` (20 - 3).

---

## 4. Pruebas de Contrato (OpenAPI Validation)

### TC-CON-01: Validación de Contrato para Catalogue GET
* **Resultado Esperado**: La respuesta de `GET /api/v1/books` debe apegarse estrictamente a la definición de `/components/schemas/GetBooksResponseDto` de `catalogue-openapi.yaml`.

### TC-CON-02: Validación de Contrato para Catalogue POST
* **Resultado Esperado**: El request enviado a `POST /api/v1/books` y el response deben apegarse a `WriteBookRequestDto` y `GetBookResponseDto`.

### TC-CON-03: Validación de Contrato para Orders GET
* **Resultado Esperado**: La respuesta de `GET /api/v1/orders` debe apegarse a `ApiResponseListOrderResponse` de `orders-openapi.yaml`.

### TC-CON-04: Validación de Contrato para Orders POST
* **Resultado Esperado**: El request a `POST /api/v1/orders` debe apegarse a `CreateOrderRequest` y el response debe validar con `ApiResponseOrderResponse`.

---

## 5. Pruebas de Rendimiento (JMeter)

### Samplers Definidos
1. **Sampler 1**: `GET /catalogue/api/v1/books`
2. **Sampler 2**: `POST /catalogue/api/v1/books` (Crea libro aleatorio)
3. **Sampler 3**: `POST /orders-service/api/v1/orders` (Realiza una orden usando el ID devuelto por el Sampler 2)

### Escenarios de Concurrencia (Ejecución CLI)
* **Escenario A**: 10 usuarios concurrentes, rampa de 5 segundos.
* **Escenario B**: 50 usuarios concurrentes, rampa de 5 segundos.
* **Escenario C**: 100 usuarios concurrentes, rampa de 5 segundos.
* **Métricas Esperadas**: Promedio de tiempos de respuesta, percentiles 90%, 95%, 99% y porcentaje de errores.
