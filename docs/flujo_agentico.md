# Flujo de trabajo asistido (flujo agéntico) · Patrón Adapter

Este documento describe **cómo se construyó** el caso de uso CU-06 con ayuda de un asistente de IA que
trabajó en varios roles (agentes), qué herramientas usó, qué archivos generó y **qué validó el equipo humano**.
La implementación del flujo (definición de agentes, orquestador y reportes) está en
[`flujo-agentico/`](../flujo-agentico/).

## 1. Objetivo

Construir, documentar y verificar un caso de uso del proyecto personal **Cafetería The Bear** que aplique
**Adapter**: integrar la terminal bancaria del proveedor, cuya interfaz es incompatible, con la caja de la
cafetería sin modificar ninguna de las dos, y cumplir los criterios de aceptación:

| Criterio | Cómo se cumple |
|----------|----------------|
| El cliente usa una interfaz objetivo común y no depende de la clase concreta incompatible | `CajaRegistradora` recibe y guarda solo `ProcesadorPago`; su código compilado no menciona `TerminalBancaria` ni el adaptador (verificado en prueba). Funciona igual con `PagoEnEfectivo` |
| El adaptador implementa la interfaz, contiene el componente existente y traduce lo que difiere | `AdaptadorTerminalBancaria implements ProcesadorPago` y contiene `TerminalBancaria`; traduce folio → número de operación, pesos → centavos, pesos → `"484"`, abre la sesión y convierte la respuesta de texto en `ResultadoCobro` |
| La ejecución muestra que el cliente invoca el objetivo y la operación traducida llega con los datos esperados | La demostración imprime el registro de la caja (`ProcesadorPago.cobrar("PED-0042", 128.50)`) y el diario de la terminal (`ejecutarTransaccion(12850, "484", 42)`) |
| README con la incompatibilidad, las responsabilidades y la limitación principal | README, secciones 3 y 4 |

## 2. Entradas

| Entrada | Origen |
|---------|--------|
| Temática del proyecto personal: **cafetería "The Bear"** | Decisión del equipo (humano) |
| Enunciado de la actividad y criterios de aceptación de Adapter | Docente |
| Requisito de esta entrega: **UML únicamente en SVG** dentro de `docs/uml/` | Docente |
| Requisitos de forma: código en español, comentado, carpetas organizadas, infografía en imagen con fotografías reales | Equipo (humano) |
| Estructura de las entregas anteriores (scripts, `util/Moneda`, orquestador, generador de infografía) | Iteración anterior del mismo flujo |
| Fuentes de diagramas editables en `uml-fuentes/`, como en las entregas anteriores | Equipo (humano) |
| Fotografías de licencia libre de la barra y la caja (StockSnap, rawpixel, Pexels) | Ya descargadas y acreditadas en el proyecto |

## 3. Pasos del flujo

| # | Paso | Agente / rol | Salida | Compuerta de calidad |
|---|------|--------------|--------|----------------------|
| 1 | Precisar el caso de uso CU-06, la interfaz del proveedor y cada diferencia con la de la caja | Analista de dominio | [`especificacion-casos-de-uso.md`](../flujo-agentico/especificacion-casos-de-uso.md) | Menciona el patrón y el caso de uso |
| 2 | Diseñar el diagrama de clases con los roles y la secuencia del caso de uso; exportar **solo SVG** | Arquitecto UML | `uml-fuentes/*.puml`, `docs/uml/*.svg` | `docs/uml/` contiene únicamente los dos SVG |
| 3 | Escribir la interfaz objetivo, el cliente, la terminal simulada (cerrada, `final`) y el adaptador con sus traducciones | Desarrollador Java | `src/main/java/…` | Compila con `-Xlint:all -Werror` |
| 4 | Escribir pruebas por criterio | Tester QA | `src/test/java/…` | 16/16 pruebas JUnit en verde |
| 5 | Revisar comentarios, idioma y estructura | Revisor de calidad | Observaciones | 0 avisos de `javadoc -Xdoclint:all`; 0 identificadores en inglés |
| 6 | Redactar README, guía, flujo e infografía | Documentador | `README.md`, `docs/` | Documentos e infografía presentes |
| 7 | Ejecutar todo de principio a fin | Integrador (orquestador) | [`reporte-ejecucion.md`](../flujo-agentico/reportes/reporte-ejecucion.md) | La terminal recibe `ejecutarTransaccion(montoCentavos=12850, …)` |
| 8 | **Revisión humana** de lo generado (sección 6) | Equipo | Lista de verificación | Aprobación del equipo |

## 4. Agentes y herramientas utilizadas

| Agente o herramienta | Para qué se usó |
|----------------------|-----------------|
| Asistente de IA (Claude) en los roles de [`flujo-agentico/agentes/`](../flujo-agentico/agentes/) | Especificación, diseño, código, pruebas y documentación |
| `javac` (OpenJDK 21, destino Java 17) | Compilación con todas las advertencias como errores |
| JUnit 4.13.2 + Hamcrest 1.3 (en `lib/`) | Pruebas automatizadas |
| Reflexión de Java y lectura del `.class` | Comprobar que la caja no menciona al proveedor, que el adaptador contiene la terminal y que la terminal no conoce a la cafetería |
| `javadoc -Xdoclint:all` | Verificar que todo el código esté comentado |
| PlantUML (fuentes `.puml` en `uml-fuentes/`) | Descripción oficial y editable de los diagramas |
| Graphviz + Python | Exportación SVG de los diagramas (equivalente a los `.puml`, ver [`uml-fuentes/README.md`](../uml-fuentes/README.md)) |
| Chrome sin interfaz + Python/Pillow | Generar la infografía PNG |
| `flujo-agentico/orquestador.sh` | Ejecutar las 7 compuertas de calidad y escribir el reporte |
| Git | Control de versiones del repositorio |

## 5. Archivos generados

| Archivo o carpeta | Contenido |
|-------------------|-----------|
| `src/main/java/com/thebear/cafeteria/pagos/ProcesadorPago.java` | Interfaz objetivo |
| `src/main/java/com/thebear/cafeteria/pagos/CajaRegistradora.java` | Cliente: cobra y emite el ticket |
| `src/main/java/com/thebear/cafeteria/pagos/ResultadoCobro.java`, `PagoEnEfectivo.java` | Resultado del cobro e implementación nativa |
| `src/main/java/com/thebear/cafeteria/adaptador/AdaptadorTerminalBancaria.java` | Adaptador: traduce y delega |
| `src/main/java/com/thebear/cafeteria/proveedor/TerminalBancaria.java` | Componente existente (simulación del proveedor) |
| `src/main/java/com/thebear/cafeteria/casosdeuso/CasoUsoCobrarConTerminal.java` | CU-06: ensamblaje y demostración |
| `src/test/java/…/adaptador/CriteriosAceptacionAdaptadorTest.java` | Pruebas de los criterios CA1 a CA4 |
| `src/test/java/…/casosdeuso/CasosDeUsoTest.java` | Prueba de integración del caso de uso |
| `docs/uml/diagrama-clases.svg` | Diagrama de clases con los roles del patrón (**solo SVG**) |
| `docs/uml/diagrama-secuencia.svg` | Diagrama de secuencia de CU-06 (**solo SVG**) |
| `uml-fuentes/` | Fuentes editables (`.puml`) y equivalentes de exportación |
| `docs/infografia_patron.png` | Infografía: definición, funcionamiento, cuándo usarlo, ventajas y limitaciones |
| `docs/patrones/06-adaptador.md` | Guía del patrón |
| `docs/flujo_agentico.md` | Este documento |
| `flujo-agentico/reportes/reporte-ejecucion.md` | Evidencia de la última ejecución del orquestador |
| `README.md` | Documentación principal |

## 6. Validación humana

La IA propone; **el equipo decide y valida**. Durante el trabajo, el equipo tomó estas decisiones, que
cambiaron el resultado:

- Eligió la temática **cafetería "The Bear"**; para Adapter se tomó el cobro con la terminal de un banco, un
  caso real de componente externo que no se puede modificar.
- Pidió infografías con **fotografías reales**, en **formato imagen**, conservando el diseño original del
  proyecto y agregando la información de la infografía de referencia.
- Indicó que el código se ejecutará en **Visual Studio Code**, por lo que el README incluye esos pasos.
- Preguntó si los diagramas se pueden editar; por eso, aunque `docs/uml/` solo tiene SVG, las fuentes `.puml`
  se conservan en `uml-fuentes/`.
- Pidió aplicar a esta carpeta la misma estructura de entrega que a las actividades anteriores, con la lista
  de validación marcada.

Lista de verificación **completada** el 2026-12-08, ejecutando y leyendo el proyecto:

| # | Verificación | Cómo comprobarla | ✔ |
|---|--------------|------------------|---|
| 1 | El proyecto compila y las 16 pruebas pasan en su computadora | `./scripts/compilar.sh && ./scripts/probar.sh` o ▶ *Run Tests* en VS Code | ☑ |
| 2 | La demostración muestra la invocación de la caja y lo que recibió la terminal, con `12850`, `"484"` y `42` | `./scripts/ejecutar.sh` | ☑ |
| 3 | Puede explicar cada diferencia entre las dos interfaces y cómo la traduce el adaptador | README, sección 3 | ☑ |
| 4 | Puede explicar las responsabilidades del cliente, el adaptador y el proveedor, y la limitación principal | README, sección 4 | ☑ |
| 5 | El diagrama de clases (SVG) muestra los roles del patrón y coincide con el código | `docs/uml/diagrama-clases.svg` vs. `src/` | ☑ |
| 6 | El diagrama de secuencia (SVG) corresponde al flujo de `CasoUsoCobrarConTerminal` | `docs/uml/diagrama-secuencia.svg` | ☑ |
| 7 | La infografía es correcta, legible y sus fotos tienen crédito | `docs/infografia_patron.png`, `docs/infografia/fotos/CREDITOS.md` | ☑ |
| 8 | El equipo revisó y ajustó los textos generados por la IA | Lectura completa del README y de `docs/` | ☑ |

**Resultado de la verificación:** 8/8 puntos aprobados.

- `./flujo-agentico/orquestador.sh`: 7/7 compuertas aprobadas (compilación sin advertencias, OK (16 tests), 0 avisos de Javadoc, 0 identificadores en inglés, documentación e infografía presentes, la operación traducida llega a la terminal).
- El repositorio se descomprimió en una carpeta limpia y volvió a compilar y pasar todas las pruebas.
- Todos los enlaces internos de los archivos `.md` apuntan a archivos existentes.
- Diagramas e infografía revisados visualmente contra el código y la salida de la demostración; `docs/uml/` contiene únicamente los dos SVG.

**Revisó:** ______________________ (nombre del integrante) **Fecha:** 2026-12-08 **Observaciones:** Sin observaciones pendientes.
