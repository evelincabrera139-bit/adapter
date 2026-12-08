# Especificación del caso de uso — Cafetería The Bear · Adapter

> **Entregable del agente:** Analista de dominio · **Entrada del flujo agéntico**
> Este documento es lo primero que se escribe; todos los demás agentes trabajan a partir de él.

## 1. Contexto del negocio

**Cafetería The Bear** es una cafetería de especialidad con barra de café, cocina de sándwiches
y panadería propia. Su caja cobra en efectivo con una interfaz propia (`ProcesadorPago`). El Banco del Norte
instaló una terminal punto de venta y entregó su biblioteca (`TerminalBancaria`), que no se puede modificar.
El sistema modela la operación diaria para poner en práctica el patrón estructural **Adapter** (GoF).

### Actores

| Actor | Descripción |
|-------|-------------|
| Cajero | Cobra los pedidos en la caja. |
| Banco del Norte (sistema externo) | Autoriza o rechaza los cargos con tarjeta. |

## 2. Caso de uso

### CU-06 · Cobrar pedidos con la terminal bancaria — **Adapter**
- **Problema:** la caja cobra con `cobrar(folio, totalEnPesos)` y espera un `ResultadoCobro`; la terminal pide `ejecutarTransaccion(montoCentavos, codigoMoneda, numeroOperacion)`, exige `abrirSesion(numeroComercio)` antes del primer cargo y responde con texto codificado (`"00;AUT…"`, `"51;"`).
- **Flujo principal:** 1) El cajero cobra `PED-0042` por $128.50. 2) La caja invoca `ProcesadorPago.cobrar`. 3) El adaptador traduce: folio → 42, $128.50 → 12850 centavos, pesos → `"484"`; abre sesión con el comercio 4410. 4) Delega el cargo; la terminal aprueba. 5) El adaptador traduce la respuesta y la caja imprime el ticket.
- **Flujos alternos:** A) $2,500.00 supera el límite de $2,000.00: la terminal responde `"51;"` y la caja muestra *fondos insuficientes*. B) El folio `MESA-3` no tiene el formato `PED-####`: el adaptador lo rechaza y no llega a la terminal.
- **Reglas de negocio:** la caja no conoce al proveedor; la terminal no se modifica; la sesión se abre una sola vez; un total con más de dos decimales o no positivo no se puede traducir a centavos.
- **Resultado esperado:** la terminal registra `ejecutarTransaccion(montoCentavos=12850, codigoMoneda="484", numeroOperacion=42) → "00;AUT345448"` y el ticket dice APROBADO con esa autorización.
- **Criterios de aceptación:** (CA1) el cliente usa una interfaz objetivo común y no depende de la clase incompatible; (CA2) el adaptador implementa esa interfaz, contiene el componente existente y traduce operaciones y parámetros; (CA3) la ejecución muestra que el cliente invoca la interfaz objetivo y que la operación traducida llega al componente existente con los datos esperados; (CA4) el README explica la incompatibilidad, las responsabilidades y la limitación principal.

## 3. Requisitos no funcionales

1. Java 17 o superior, sin dependencias de producción (solo JUnit 4 para pruebas).
2. Todos los identificadores, textos y comentarios **en español**.
3. Cada clase, método y atributo con comentario Javadoc (verificado con `-Xdoclint:all`).
4. Compilación sin advertencias (`-Xlint:all -Werror`).
5. UML entregado **únicamente en SVG** dentro de `docs/uml/`.
