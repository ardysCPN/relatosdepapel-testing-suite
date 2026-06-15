# Estrategia de Pruebas - Relatos de Papel

Este documento establece la estrategia y las directrices para la validación y aseguramiento de la calidad de la plataforma **Relatos de Papel**, compuesta por microservicios en Spring Boot y un frontend React.

---

## 1. Alcance del Plan de Pruebas

El alcance de este proyecto de pruebas automatizadas abarca la validación de las APIs expuestas por los servicios backend:
* **API Gateway**: Enrutamiento y control de acceso.
* **Eureka Server**: Registro y descubrimiento de servicios.
* **Catalogue Service**: CRUD y catálogo de libros.
* **Orders Service**: Registro y cálculo de compras.

No se incluye en esta fase el testing de interfaz gráfica frontend (UI) del usuario. Las pruebas se centran en el comportamiento funcional, cumplimiento de contratos OpenAPI y rendimiento de las APIs.

---

## 2. Tipos y Niveles de Pruebas

Para garantizar una cobertura integral, implementamos una estrategia piramidal con los siguientes niveles:

### A. Pruebas de Humo (Smoke Testing)
* **Objetivo**: Validar rápidamente que la infraestructura base y los microservicios estén levantados y accesibles.
* **Frecuencia**: En cada despliegue o antes de iniciar suites complejas.
* **Herramienta**: JUnit 5 + Rest Assured.

### B. Pruebas de Integración (Integration Testing)
* **Objetivo**: Evaluar la corrección de las operaciones de negocio internas del Catalogue Service (CRUD de libros) y Orders Service (generación de compras) de manera aislada y funcional.
* **Herramienta**: JUnit 5 + Rest Assured.

### C. Pruebas de Contrato (OpenAPI Validation)
* **Objetivo**: Garantizar el estricto cumplimiento de los esquemas request/response y códigos de estado REST definidos en la especificación OpenAPI (Swagger). Evita que cambios en el backend rompan a los consumidores (Frontend).
* **Herramienta**: Rest Assured + Atlassian Swagger Request Validator.

### D. Pruebas End-to-End (E2E)
* **Objetivo**: Simular el flujo transaccional real de un usuario: Crear un libro en catálogo -> Buscar el libro -> Colocar una orden de compra -> Verificar que el stock disminuya. Todo esto enrutado a través del **API Gateway**.
* **Herramienta**: JUnit 5 + Rest Assured + Gateway routing.

### E. BDD (Behavior-Driven Development) con Cucumber
* **Objetivo**: Alinear los criterios de aceptación técnicos con el entendimiento de negocio mediante especificaciones ejecutables en lenguaje natural (Gherkin).
* **Herramienta**: Cucumber + JUnit 5 Platform.

### F. Pruebas de Rendimiento (Performance Testing)
* **Objetivo**: Determinar el comportamiento de los servicios bajo carga concurrente y verificar tiempos de respuesta y tasas de error.
* **Escenarios**: Carga concurrente con 10, 50 y 100 usuarios.
* **Herramienta**: JMeter.

---

## 3. Criterios de Aceptación y Calidad

* **Éxito de Pruebas Funcionales**: 100% de los casos de prueba automatizados en JUnit y Cucumber deben pasar exitosamente (`Green state`).
* **Cumplimiento de Contratos**: 0 discrepancias frente a la definición OpenAPI 3.0.
* **Rendimiento**:
  * Tasa de error en solicitudes: `< 1%`.
  * Tiempo medio de respuesta (Average Response Time): `< 500ms` para el Gateway y endpoints en condiciones estándar.

---

## 4. Reporte y Evidencias

El suite generará automáticamente reportes detallados en:
1. **HTML estándar de Cucumber**: Reporte visual e interactivo de los escenarios BDD.
2. **Allure Reports**: Tablero avanzado de control con el detalle de ejecuciones JUnit, Cucumber, logs, pasos específicos y gráficos de tendencias.
3. **Logs**: Historial guardado localmente en `reports/logs/testing-suite.log`.
4. **JMeter HTML Dashboard**: Reporte estadístico y visual del desempeño de carga.
