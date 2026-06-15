# Relatos de Papel - Testing Suite

Repositorio independiente y centralizado de pruebas automatizadas para la plataforma microservicios **Relatos de Papel**.

---

## 🛠️ Tecnologías Obligatorias

Este proyecto está construido bajo los siguientes estándares y herramientas tecnológicas:
* **Java 21** (Temurin JDK)
* **Maven** (Gestión de construcción y dependencias)
* **JUnit 5 Jupiter** (Ejecución de assertions y suites funcionales)
* **Cucumber JVM 7** (Testing BDD en lenguaje natural Gherkin)
* **Rest Assured 5** (Interacción con APIs REST, parsing y logging)
* **Swagger Request Validator** (Validación automática de contratos OpenAPI)
* **Allure Reports 2** (Reportería avanzada y dashboard de control)
* **JMeter 5.5** (Pruebas cuantitativas de rendimiento y carga)

---

## 📂 Estructura del Proyecto

El repositorio sigue la siguiente arquitectura física estructurada:

```text
relatosdepapel-testing-suite
│
├── docs/                      # Documentación estratégica y operacional de QA
│   ├── estrategia-pruebas.md
│   ├── plan-pruebas.md
│   ├── casos-prueba.md
│   ├── matriz-trazabilidad.md
│   └── ejecucion-pruebas.md
│
├── reports/                   # Evidencias: logs, reportes Allure y JMeter
│   └── logs/
│       └── testing-suite.log
│
├── src/test/java/
│   └── com/relatosdepapel/testing/
│       ├── smoke/             # Smoke tests de disponibilidad
│       ├── integration/       # Pruebas CRUD y flujos funcionales
│       ├── contract/          # Validación frente a esquemas OpenAPI
│       ├── e2e/               # Escenario transaccional completo vía Gateway
│       ├── cucumber/
│       │   ├── steps/         # Step Definitions (BDD Glue)
│       │   └── runner/        # Runner JUnit Platform Suite
│       └── support/           # Clientes Base, Catalogue, Orders y Config
│
├── src/test/resources/
│   ├── features/              # Ficheros de especificación .feature
│   ├── payloads/              # Definición OpenAPI (.yaml)
│   ├── jmeter/                # Scripts de carga (.jmx)
│   ├── application.properties # Parámetros y endpoints de ejecución
│   └── logback.xml            # Configuración de sistema de logs
│
├── pom.xml                    # Configuración Maven y dependencias del suite
└── README.md                  # Este archivo
```

---

## 🚀 Guía Rápida de Ejecución

Para una guía detallada y completa, consulte el [Manual de Ejecución](file:///c:/maestria/Semestre1/Desarrollo%20Full%20Stack/actividad-presentada/relatosdepapel-testing-suite/docs/ejecucion-pruebas.md).

### 1. Iniciar Microservicios
Antes de iniciar, verifique que Eureka (8761), API Gateway (8762), Catalogue (8080) y Orders (8081) estén activos en su máquina.

### 2. Ejecutar Pruebas Automatizadas
Ejecute toda la suite de pruebas funcionales (Humo, Integración, Contrato, E2E y BDD):
```bash
mvn clean test
```

### 3. Generar Reporte Visual de Allure
Genere el reporte HTML interactivo y ábralo en su navegador predeterminado:
```bash
mvn allure:serve
```

### 4. Ejecutar Pruebas de Carga (JMeter)
Ejecute el plan de JMeter para 50 usuarios concurrentes en modo CLI:
```bash
jmeter -n -t src/test/resources/jmeter/relatosdepapel-performance-plan.jmx -l reports/jmeter/results_50.jtl -e -o reports/jmeter/dashboard_50 -Jthreads=50 -Jrampup=5 -Jloops=1
```

---

## 📖 Documentación Detallada

Consulte los archivos de la carpeta `docs/` para profundizar en los detalles del diseño del repositorio de pruebas:
1. 💡 [Estrategia de Pruebas](file:///c:/maestria/Semestre1/Desarrollo%20Full%20Stack/actividad-presentada/relatosdepapel-testing-suite/docs/estrategia-pruebas.md): Metodología y enfoque general.
2. 📋 [Plan de Pruebas](file:///c:/maestria/Semestre1/Desarrollo%20Full%20Stack/actividad-presentada/relatosdepapel-testing-suite/docs/plan-pruebas.md): Requerimientos del entorno y datos de prueba.
3. 🔬 [Casos de Prueba](file:///c:/maestria/Semestre1/Desarrollo%20Full%20Stack/actividad-presentada/relatosdepapel-testing-suite/docs/casos-prueba.md): Detalle lógico de cada prueba y sampler.
4. 🗺️ [Matriz de Trazabilidad](file:///c:/maestria/Semestre1/Desarrollo%20Full%20Stack/actividad-presentada/relatosdepapel-testing-suite/docs/matriz-trazabilidad.md): Asociación de requerimientos con automatizaciones.
5. ⚡ [Manual de Ejecución](file:///c:/maestria/Semestre1/Desarrollo%20Full%20Stack/actividad-presentada/relatosdepapel-testing-suite/docs/ejecucion-pruebas.md): Comandos e instrucciones paso a paso.
