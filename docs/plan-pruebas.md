# Plan de Pruebas - Relatos de Papel

Este plan define las actividades, requerimientos de entorno, datos de prueba y la planificación detallada de la suite de pruebas del proyecto **Relatos de Papel**.

---

## 1. Requerimientos de Entorno

Las pruebas se pueden ejecutar apuntando a dos configuraciones posibles:

### A. Ejecución en Local (Desarrollo)
* **API Gateway**: `http://localhost:8762`
* **Eureka Server**: `http://localhost:8761`
* **Catalogue Service**: `http://localhost:8080`
* **Orders Service**: `http://localhost:8081`

### B. Ejecución en Contenedores (Docker Compose)
Las variables en `application.properties` pueden sobrescribirse mediante variables del entorno o propiedades del sistema (por ejemplo, `-Dgateway.url=http://custom-host:port`) en entornos de integración continua (CI/CD).

---

## 2. Gestión de Datos de Prueba

Para garantizar pruebas repetibles e independientes del estado previo de la base de datos:
1. **Datos Temporales Autogenerados**: Las pruebas de integración, contract y BDD crean sus propios libros en Catalogue y sus propias órdenes, eliminando los libros creados en los métodos `@AfterEach` / `@AfterAll` o al terminar los escenarios.
2. **Evitar Colisiones de Restricciones**: Los ISBN de los libros creados dinámicamente contienen un sufijo basado en `System.currentTimeMillis()`, lo que impide fallos por ISBNs duplicados (restricción única en base de datos).
3. **Usuarios y Clientes**: Se asume la existencia de los ID de usuario `1001` y `3003` para pruebas de orders o se simulan identificadores estándar ya que la API actual del Orders Service los recibe sin realizar un JOIN duro de FK contra una tabla de usuarios externa en la base de datos de catálogo (aislamiento de datos de microservicios).

---

## 3. Recursos y Herramientas

* **Lenguaje de Programación**: Java 21 LTS
* **Gestor de Dependencias**: Maven 3.8+
* **Framework de Testing**: JUnit 5 Jupiter
* **Cliente HTTP**: Rest Assured 5.4.0
* **Framework BDD**: Cucumber JVM 7.15.0
* **Validador de Especificación**: Swagger Request Validator 2.40.0
* **Motor de Rendimiento**: JMeter 5.5+
* **Reportador de Resultados**: Allure Reports 2.25.0

---

## 4. Estrategia de Ejecución de Pruebas

### Fase 1: Pruebas de Humo (Pre-Flight)
Verificar que la malla de microservicios y Eureka estén operativos. Si las pruebas de humo fallan, se aborta la ejecución para ahorrar tiempo de cómputo.

### Fase 2: Pruebas de Integración y Contrato
Validación del CRUD y cumplimiento OpenAPI del Catalogue Service, y validación funcional del Orders Service.

### Fase 3: Pruebas End-to-End
Ejecución del flujo de compra secuencial simulando la integración completa del negocio a través de las rutas del API Gateway.

### Fase 4: Pruebas BDD con Cucumber
Verificación del comportamiento y casos de negocio en lenguaje de negocio mediante Cucumber.

### Fase 5: Pruebas de Carga y Rendimiento
Ejecución de los samplers de JMeter con 10, 50 y 100 usuarios en modo CLI para obtener métricas cuantitativas del sistema.
