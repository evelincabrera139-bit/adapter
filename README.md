# ☕ Cafetería The Bear — Patrón Adapter

Caso de uso del proyecto personal **Cafetería The Bear** que aplica **Adapter** en Java: la caja de la
cafetería necesita cobrar con tarjeta usando la **terminal del Banco del Norte**, un componente que ya existe
y que **no se puede modificar**, pero cuya interfaz es **incompatible** con la que usa la caja. Un adaptador
implementa la interfaz que espera la caja, traduce la solicitud y delega el cargo a la terminal.

![Infografía del patrón](docs/infografia_patron.png)

## Contenido

1. [Problema y caso de uso](#1-problema-y-caso-de-uso)
2. [Patrón aplicado](#2-patrón-aplicado)
3. [Incompatibilidad resuelta](#3-incompatibilidad-resuelta)
4. [Responsabilidades: cliente, adaptador y proveedor](#4-responsabilidades-cliente-adaptador-y-proveedor)
5. [Demostración en ejecución](#5-demostración-en-ejecución)
6. [¿Cuándo conviene? Ventajas y limitaciones](#6-cuándo-conviene-ventajas-y-limitaciones)
7. [Estructura de carpetas](#7-estructura-de-carpetas)
8. [Requisitos](#8-requisitos)
9. [Instrucciones para ejecutar](#9-instrucciones-para-ejecutar)
10. [Pruebas](#10-pruebas)
11. [UML, infografía y flujo agéntico](#11-uml-infografía-y-flujo-agéntico)

## 1. Problema y caso de uso

**Problema.** Toda la caja de The Bear está escrita contra una interfaz propia, `ProcesadorPago`, que cobra
con un **folio de pedido** y un **total en pesos**. El banco instaló una terminal punto de venta y entregó su
biblioteca, `TerminalBancaria`, que funciona de otra manera: pide **centavos**, un **código numérico de
moneda**, un **número de operación entero**, exige **abrir sesión** antes de cobrar y responde con **texto
codificado**. No se puede cambiar la caja (se rompería el resto del sistema) ni la terminal (es código del
proveedor).

**Caso de uso CU-06 · Cobrar pedidos con la terminal bancaria.**

| | |
|---|---|
| **Actor** | Cajero |
| **Precondición** | La terminal está instalada con el número de comercio 4410 y un límite de $2,000.00 por transacción |
| **Flujo principal** | 1. El cajero cobra el pedido `PED-0042` por $128.50. 2. La caja invoca `ProcesadorPago.cobrar(...)`. 3. El adaptador traduce los datos, abre sesión la primera vez y delega el cargo en la terminal. 4. La terminal aprueba y la caja imprime el ticket con la autorización. |
| **Flujos alternos** | A. El pedido `PED-0043` por $2,500.00 supera el límite: el banco responde `"51;"` y la caja muestra *fondos insuficientes*. B. El folio `MESA-3` no se puede traducir: se rechaza **antes** de llegar a la terminal. |
| **Postcondición** | La caja cobró con la terminal sin conocerla y sin que ninguna de las dos se modificara |

## 2. Patrón aplicado

**Adapter** (estructural, GoF): **convierte la interfaz de una clase en otra interfaz que el cliente espera**,
para que trabajen juntas clases con interfaces incompatibles. Aquí se usa la variante **adaptador de objeto**:
el adaptador *contiene* al componente existente (composición) en lugar de heredar de él.

| Rol | Elemento | Paquete |
|-----|----------|---------|
| Interfaz objetivo (*Target*) | [`ProcesadorPago`](src/main/java/com/thebear/cafeteria/pagos/ProcesadorPago.java) | `pagos` |
| Cliente | [`CajaRegistradora`](src/main/java/com/thebear/cafeteria/pagos/CajaRegistradora.java) | `pagos` |
| Adaptador (*Adapter*) | [`AdaptadorTerminalBancaria`](src/main/java/com/thebear/cafeteria/adaptador/AdaptadorTerminalBancaria.java) | `adaptador` |
| Componente existente (*Adaptee*, proveedor) | [`TerminalBancaria`](src/main/java/com/thebear/cafeteria/proveedor/TerminalBancaria.java) | `proveedor` |
| Implementación nativa del objetivo | [`PagoEnEfectivo`](src/main/java/com/thebear/cafeteria/pagos/PagoEnEfectivo.java) | `pagos` |
| Punto de ensamblaje | [`CasoUsoCobrarConTerminal`](src/main/java/com/thebear/cafeteria/casosdeuso/CasoUsoCobrarConTerminal.java) | `casosdeuso` |

```java
public class AdaptadorTerminalBancaria implements ProcesadorPago {      // implementa la interfaz objetivo
    private final TerminalBancaria terminal;                             // contiene el componente existente

    @Override
    public ResultadoCobro cobrar(String folioPedido, BigDecimal totalEnPesos) {
        int numeroOperacion = traducirFolio(folioPedido);               // "PED-0042" → 42
        long montoCentavos = traducirMonto(totalEnPesos);               // 128.50 → 12850
        if (!sesionAbierta) {                                           // protocolo del banco
            terminal.abrirSesion(numeroComercio);
            sesionAbierta = true;
        }
        String respuesta = terminal.ejecutarTransaccion(                // delega
                montoCentavos, TerminalBancaria.CODIGO_PESO_MEXICANO, numeroOperacion);
        return traducirRespuesta(folioPedido, totalEnPesos, respuesta); // "00;AUT…" → ResultadoCobro
    }
}

// Punto de ensamblaje: el único lugar que conoce las clases concretas
TerminalBancaria terminal = new TerminalBancaria(4410, 200_000L);
CajaRegistradora caja = new CajaRegistradora(new AdaptadorTerminalBancaria(terminal, 4410));
caja.cobrarPedido("PED-0042", Moneda.de("128.50"));   // la caja solo ve ProcesadorPago
```

## 3. Incompatibilidad resuelta

| Aspecto | Lo que usa la caja (`ProcesadorPago`) | Lo que entiende la terminal (`TerminalBancaria`) | Traducción del adaptador |
|---------|--------------------------------------|--------------------------------------------------|--------------------------|
| Operación | `cobrar(folio, total)` | `ejecutarTransaccion(centavos, moneda, operación)` | Cambia el nombre y el orden de los parámetros y delega |
| Identificador | Folio de texto `"PED-0042"` | Número de operación `int` `42` | `traducirFolio()`: extrae el número; rechaza otros formatos |
| Monto | `BigDecimal` en **pesos**: `128.50` | `long` en **centavos**: `12850` | `traducirMonto()`: × 100; rechaza totales ≤ 0 o con más de dos decimales |
| Moneda | Implícita: siempre pesos | Código ISO 4217 numérico: `"484"` | Agrega `"484"` |
| Protocolo | No existe el concepto de sesión | Hay que llamar `abrirSesion(numeroComercio)` antes; sin sesión responde `"96;"` | Abre la sesión **una sola vez**, en el primer cobro |
| Respuesta | Objeto `ResultadoCobro` (aprobado, detalle) | Texto `"00;AUT345448"`, `"51;"`, `"57;"`, `"96;"`… | `traducirRespuesta()`: convierte cada código en un mensaje en español |

Las entradas que no se pueden traducir (por ejemplo, el folio `MESA-3`) se rechazan con
`IllegalArgumentException` **antes** de llegar a la terminal, así que el banco nunca recibe datos inválidos.

## 4. Responsabilidades: cliente, adaptador y proveedor

| Participante | Es responsable de… | **No** es responsable de… |
|--------------|--------------------|---------------------------|
| **Cliente** · `CajaRegistradora` | Pedir el cobro con la interfaz objetivo `ProcesadorPago` y emitir el ticket con el resultado | Saber qué banco cobra, convertir a centavos, abrir sesiones o interpretar códigos. Su código compilado no menciona `TerminalBancaria` ni el adaptador |
| **Adaptador** · `AdaptadorTerminalBancaria` | Implementar `ProcesadorPago`; contener la terminal; traducir folio, monto, moneda y protocolo; delegar el cargo; traducir la respuesta; rechazar lo que no se puede traducir | Decidir si se aprueba un cargo (eso lo decide el banco) ni contener reglas del negocio de la cafetería |
| **Proveedor** · `TerminalBancaria` | Ejecutar el cargo con su propio protocolo, aplicar sus reglas (límite, moneda, sesión) y registrar su diario de transacciones | Conocer la cafetería: no implementa `ProcesadorPago` ni importa nada de `pagos` o `adaptador`. **No se modificó** (es `final`) |

### Limitación principal de agregar una capa de adaptación

**Limitación principal:** el adaptador es **una capa más entre el cliente y el proveedor**. Agrega clases,
una llamada intermedia y un punto extra donde buscar al depurar (un cobro rechazado puede venir de la caja,
de una mala traducción o del banco). Además, **solo puede traducir lo que ambas interfaces pueden expresar**:
si el banco no ofrece algo (por ejemplo, propinas o pagos en dólares), el adaptador no lo puede inventar; y
si el proveedor cambia su API, el adaptador debe actualizarse, porque depende de los detalles del protocolo.

## 5. Demostración en ejecución

`./scripts/ejecutar.sh` (o **Run** en VS Code):

```text
==============================================
   CAFETERÍA THE BEAR · Patrón Adapter
==============================================

▶ CU-06 Cobrar pedidos con la terminal bancaria  [Adapter]
----------------------------------------------
  Interfaz objetivo: ProcesadorPago.cobrar(folio, totalEnPesos) · componente existente: TerminalBancaria.ejecutarTransaccion(montoCentavos, codigoMoneda, numeroOperacion)
  Caja con efectivo → Ticket PED-0041 · $85.00 MXN · APROBADO (pago en efectivo) vía Efectivo en caja
  1) La caja invoca la interfaz objetivo → ProcesadorPago.cobrar("PED-0042", 128.50)
  2) El adaptador traduce → folio "PED-0042" = operación 42 · $128.50 MXN = 12850 centavos · pesos = código "484"
  3) La terminal recibe → abrirSesion(numeroComercio=4410) → sesión abierta
                          ejecutarTransaccion(montoCentavos=12850, codigoMoneda="484", numeroOperacion=42) → "00;AUT345448"
  4) La caja recibe la respuesta traducida → Ticket PED-0042 · $128.50 MXN · APROBADO (autorización AUT345448) vía Terminal Banco del Norte (adaptada)
  Rechazo del banco → la terminal recibe ejecutarTransaccion(montoCentavos=250000, codigoMoneda="484", numeroOperacion=43) → "51;"
     y la caja muestra → Ticket PED-0043 · $2500.00 MXN · RECHAZADO (fondos insuficientes) vía Terminal Banco del Norte (adaptada)
  Entrada no traducible → El folio "MESA-3" no tiene el formato PED-#### (la terminal sigue con 3 registros; antes tenía 3)
```

| Línea | Qué demuestra |
|-------|---------------|
| **1)** | El cliente invoca **la interfaz objetivo** (tomado del registro de la propia caja) |
| **2)** | La traducción que hace el adaptador |
| **3)** | Lo que **llegó a la terminal** (tomado de su diario): sesión abierta y cargo con `12850`, `"484"` y `42`, los datos esperados |
| **4)** | La respuesta del banco traducida de vuelta al idioma de la caja |
| Efectivo | La misma caja funciona con un medio de pago nativo: solo conoce `ProcesadorPago` |
| Rechazo / Entrada no traducible | El código `"51;"` se traduce a *fondos insuficientes*; un folio inválido no llega al banco |

## 6. ¿Cuándo conviene? Ventajas y limitaciones

**Conviene cuando** quieres usar una clase existente (de un proveedor, código heredado o una biblioteca) cuya
interfaz no coincide con la que tu sistema ya usa, y no puedes o no quieres modificarla. En Java aparece en
`Arrays.asList()` (arreglo → `List`) e `InputStreamReader` (flujo de bytes → flujo de caracteres).

**Ventajas:** ni el cliente ni el proveedor se modifican; la traducción vive en un solo lugar y se prueba por
separado; cambiar de banco es escribir otro adaptador; el cliente se puede probar con medios de pago simulados.

**Limitaciones:** la capa extra descrita en la [sección 4](#limitación-principal-de-agregar-una-capa-de-adaptación);
solo se traduce lo que ambas interfaces pueden expresar; el adaptador queda acoplado a la API del proveedor.

## 7. Estructura de carpetas

```text
ad-the-bear/
├── README.md                          ← este documento
├── pom.xml                            ← compilación opcional con Maven
├── lib/                               ← JUnit 4.13.2 y Hamcrest 1.3 (sin internet)
├── scripts/
│   ├── compilar.sh                    ← compila código y pruebas
│   ├── probar.sh                      ← ejecuta las pruebas JUnit
│   ├── ejecutar.sh                    ← ejecuta la demostración
│   ├── generar-diagramas.sh           ← exporta los UML a SVG en docs/uml/
│   └── comun.sh                       ← rutas compartidas por los scripts
├── src/
│   ├── main/java/com/thebear/cafeteria/
│   │   ├── AplicacionCafeteria.java   ← punto de entrada de la demostración
│   │   ├── casosdeuso/
│   │   │   ├── CasoDeUso.java
│   │   │   └── CasoUsoCobrarConTerminal.java      ← CU-06 (punto de ensamblaje)
│   │   ├── pagos/                                 ← sistema de The Bear
│   │   │   ├── ProcesadorPago.java                ← interfaz objetivo
│   │   │   ├── ResultadoCobro.java                ← resultado del cobro (record)
│   │   │   ├── CajaRegistradora.java              ← cliente
│   │   │   └── PagoEnEfectivo.java                ← implementación nativa
│   │   ├── adaptador/
│   │   │   └── AdaptadorTerminalBancaria.java     ← adaptador
│   │   ├── proveedor/
│   │   │   └── TerminalBancaria.java              ← componente existente (no se modifica)
│   │   └── util/Moneda.java                       ← montos con BigDecimal
│   └── test/java/com/thebear/cafeteria/
│       ├── casosdeuso/CasosDeUsoTest.java
│       └── adaptador/CriteriosAceptacionAdaptadorTest.java   ← criterios CA1 a CA4
├── docs/
│   ├── flujo_agentico.md              ← flujo de trabajo asistido y validación humana
│   ├── infografia_patron.png          ← infografía del patrón
│   ├── infografia/                    ← fotos, créditos y generador de la infografía
│   ├── patrones/06-adaptador.md       ← guía del patrón
│   └── uml/                           ← ÚNICAMENTE SVG
│       ├── diagrama-clases.svg        ← roles del patrón
│       └── diagrama-secuencia.svg     ← CU-06
├── uml-fuentes/                       ← fuentes editables de los diagramas (.puml) y su README
└── flujo-agentico/
    ├── agentes/                       ← los 6 agentes del flujo
    ├── especificacion-casos-de-uso.md
    ├── orquestador.sh                 ← ejecuta las 7 compuertas de calidad
    └── reportes/reporte-ejecucion.md
```

## 8. Requisitos

- **JDK 17 o superior** (probado con OpenJDK 21). Comprobar con `java -version`.
- **Visual Studio Code** con la extensión *Extension Pack for Java* (Microsoft), o cualquier IDE Java.
- Opcional: **Maven 3.8+**. JUnit y Hamcrest ya vienen en `lib/`, así que los scripts no necesitan internet.
- Opcional, para editar y regenerar diagramas: **PlantUML** (o la extensión *PlantUML* de VS Code), o Graphviz + Python 3.
- Opcional, para regenerar la infografía: Python 3 con Pillow y Google Chrome o Chromium.

## 9. Instrucciones para ejecutar

### En Visual Studio Code

1. **File → Open Folder…** y elegir esta carpeta (la que contiene `pom.xml`). Esperar a que abajo diga *Java: Ready*.
2. Abrir `src/main/java/com/thebear/cafeteria/AplicacionCafeteria.java` y presionar **Run** (o **F5**).

### Con los scripts (Linux, macOS o Git Bash en Windows)

```bash
./scripts/compilar.sh
./scripts/ejecutar.sh
```

### En Windows con PowerShell

```powershell
mkdir build\clases
javac -encoding UTF-8 -d build\clases (Get-ChildItem -Recurse src\main\java\*.java).FullName
java -cp build\clases com.thebear.cafeteria.AplicacionCafeteria
```

### Con Maven

```bash
mvn -q compile exec:java
```

La salida esperada está en la [sección 5](#5-demostración-en-ejecución).

## 10. Pruebas

```bash
./scripts/compilar.sh && ./scripts/probar.sh     # o: mvn test   ·   en VS Code: 🧪 Testing → ▶ Run Tests
```

```text
=== Ejecutando pruebas JUnit ===
JUnit version 4.13.2
................
Time: 0.07

OK (16 tests)
```

Las 14 pruebas de [`CriteriosAceptacionAdaptadorTest`](src/test/java/com/thebear/cafeteria/adaptador/CriteriosAceptacionAdaptadorTest.java)
cubren los criterios:

| Criterio | Pruebas |
|----------|---------|
| **CA1** · El cliente usa la interfaz objetivo y no depende de la clase incompatible | `ca1_elClienteSoloDependeDeLaInterfazObjetivo` (revisa el `.class` de la caja), `ca1_laTerminalTieneUnaInterfazIncompatible`, `ca1_laCajaTrabajaIgualConCualquierImplementacion` |
| **CA2** · El adaptador implementa la interfaz, contiene la terminal y traduce bien | `ca2_elAdaptadorImplementaLaInterfazYContieneLaTerminal`, `ca2_traduceElMontoAPesosEnCentavos`, `ca2_traduceElFolioANumeroDeOperacion`, `ca2_traduceLasRespuestasDelBanco`, `ca2_abreLaSesionUnaSolaVez`, `ca2_sinAdaptadorElProtocoloFalla`, `ca2_lasEntradasInvalidasNoLleganALaTerminal`, `ca2_elComponenteExistenteNoSeModifica` |
| **CA3** · La operación traducida llega a la terminal con los datos esperados | `ca3_laOperacionTraducidaLlegaConLosDatosEsperados`, `ca3_laEjecucionMuestraLaCadenaCompleta` |
| **CA4** · README con incompatibilidad, responsabilidades y limitación | `ca4_elReadmeExplicaIncompatibilidadResponsabilidadesYLimitacion` |

Además: [`CasosDeUsoTest`](src/test/java/com/thebear/cafeteria/casosdeuso/CasosDeUsoTest.java) (2 pruebas que
verifican la salida de la demostración). El flujo completo se comprueba con `./flujo-agentico/orquestador.sh`
([reporte](flujo-agentico/reportes/reporte-ejecucion.md)).

## 11. UML, infografía y flujo agéntico

- **UML** ([`docs/uml/`](docs/uml/)): **únicamente SVG**, como pide la actividad.

  | Diagrama de clases (roles del patrón) | Diagrama de secuencia (CU-06) |
  |---|---|
  | ![Clases](docs/uml/diagrama-clases.svg) | ![Secuencia](docs/uml/diagrama-secuencia.svg) |

  Las fuentes editables (`.puml`) están en [`uml-fuentes/`](uml-fuentes/), fuera de `docs/uml/`; ahí se explica
  cómo modificarlas y volver a exportar a SVG.
- **Infografía** ([`docs/infografia_patron.png`](docs/infografia_patron.png)): definición, funcionamiento,
  incompatibilidad resuelta, cuándo usarlo, ventajas y limitaciones, con fotografías reales.
- **Flujo agéntico** ([`docs/flujo_agentico.md`](docs/flujo_agentico.md)): objetivo, entradas, pasos, agentes y
  herramientas, archivos generados y validación humana.
- **Guía del patrón**: [`docs/patrones/06-adaptador.md`](docs/patrones/06-adaptador.md).

---

<sub>Proyecto académico. "The Bear" es el nombre de la cafetería del proyecto personal y el "Banco del Norte"
es un proveedor ficticio: la terminal es una simulación. Las fotografías son reales, de licencia libre y se
acreditan en `docs/infografia/fotos/CREDITOS.md`.</sub>
