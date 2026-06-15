# Manual de Ejecución de Pruebas - Relatos de Papel

Este manual detalla paso a paso los comandos requeridos para ejecutar la suite completa de pruebas automatizadas, generar los reportes visuales y analizar las evidencias recolectadas.

---

## 1. Prerrequisitos

Antes de iniciar la suite de pruebas, asegúrese de tener configurados:
1. **Java 21 JDK** instalado y configurado en la variable `JAVA_HOME`.
2. **Maven 3.8+** configurado en el `PATH` del sistema.
3. **Microservicios activos**: Asegúrese de que Eureka Server (8761), API Gateway (8762), Catalogue Service (8080) y Orders Service (8081) estén levantados y registrados en Eureka (se pueden ejecutar mediante el docker-compose de cada microservicio en la carpeta backend).

---

## 2. Ejecución de Pruebas Funcionales (JUnit 5 & Cucumber)

Abra una terminal de comandos (PowerShell o CMD en Windows) en el directorio raíz de `relatosdepapel-testing-suite` y ejecute:

### A. Ejecutar todas las pruebas (Smoke, Integración, Contrato, E2E y BDD)
```bash
mvn clean test
```
Este comando ejecutará de forma automática toda la suite de pruebas y generará los resultados Allure en `target/allure-results`.

### B. Ejecutar grupos específicos mediante etiquetas (Tags) de JUnit 5
Si solo desea ejecutar las pruebas de humo:
```bash
mvn test -Dgroups="smoke"
```

Para las pruebas de integración:
```bash
mvn test -Dgroups="integration"
```

Para las pruebas de contrato OpenAPI:
```bash
mvn test -Dgroups="contract"
```

Para las pruebas de flujo completo (E2E):
```bash
mvn test -Dgroups="e2e"
```

---

## 3. Generación de Reportes de Allure

Tras finalizar la ejecución de las pruebas, los datos se almacenan en `target/allure-results`. Siga estos pasos para visualizarlos:

### A. Generar Reporte HTML Estático
Genera los archivos HTML autoportantes en la carpeta `target/allure-report`:
```bash
mvn allure:report
```
El reporte final se creará en la carpeta `reports/allure-report` o dentro de `target/site/allure-maven-plugin`.

### B. Servir e Iniciar el Servidor de Allure localmente
Este comando levantará un servidor web temporal y abrirá automáticamente su navegador web predeterminado con el dashboard gráfico interactivo:
```bash
mvn allure:serve
```
Para apagar el servidor de Allure, presione `Ctrl + C` en la terminal.

---

## 4. Ejecución de Pruebas de Rendimiento (JMeter)

Para ejecutar las pruebas de rendimiento utilizando el motor de JMeter en modo CLI (sin interfaz gráfica para no consumir recursos de CPU/RAM de forma innecesaria), use los siguientes comandos.

### Escenario A: 10 Usuarios Concurrentes
```bash
jmeter -n -t src/test/resources/jmeter/relatosdepapel-performance-plan.jmx -l reports/jmeter/results_10.jtl -e -o reports/jmeter/dashboard_10 -Jthreads=10 -Jrampup=5 -Jloops=1
```

### Escenario B: 50 Usuarios Concurrentes
```bash
jmeter -n -t src/test/resources/jmeter/relatosdepapel-performance-plan.jmx -l reports/jmeter/results_50.jtl -e -o reports/jmeter/dashboard_50 -Jthreads=50 -Jrampup=5 -Jloops=1
```

### Escenario C: 100 Usuarios Concurrentes
```bash
jmeter -n -t src/test/resources/jmeter/relatosdepapel-performance-plan.jmx -l reports/jmeter/results_100.jtl -e -o reports/jmeter/dashboard_100 -Jthreads=100 -Jrampup=5 -Jloops=1
```

### Parámetros Explicados:
* `-n`: Ejecutar JMeter en modo no-GUI (CLI).
* `-t`: Ruta al archivo del plan de pruebas `.jmx`.
* `-l`: Archivo de resultados `.jtl` a generar.
* `-e`: Generar reporte gráfico de dashboard al finalizar.
* `-o`: Carpeta de destino donde se guardará el dashboard HTML interactivo.
* `-Jthreads`: Sobrescribe el número de usuarios simultáneos.
* `-Jrampup`: Período de rampa de subida de carga (segundos).

---

## 5. Inspección de Logs

Los logs detallados de Rest Assured (solicitudes HTTP enviadas, respuestas del servidor con encabezados y cuerpos JSON) y de ejecución interna de la suite se guardan automáticamente en:
```text
reports/logs/testing-suite.log
```
Puede abrir este archivo con cualquier editor de texto para analizar el comportamiento técnico o depurar fallos en los flujos.
