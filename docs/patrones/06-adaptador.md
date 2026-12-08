# Adapter (Adaptador)

> Patrón estructural · Caso de uso: **CU-06 Cobrar pedidos con la terminal bancaria** · Paquetes: `com.thebear.cafeteria.pagos`, `com.thebear.cafeteria.adaptador`, `com.thebear.cafeteria.proveedor`

![La barra de The Bear: el cliente paga como siempre.](../infografia/fotos/adaptador-barra.jpg)
*La caja cobra como siempre; el adaptador hace que la terminal del banco encaje. Foto: Jordan Sanchez (StockSnap, CC0), ver [créditos](../infografia/fotos/CREDITOS.md).*

📊 **Infografía (imagen):** [`../infografia_patron.png`](../infografia_patron.png)

## 1. Definición conceptual

**Convierte la interfaz de una clase en otra interfaz que el cliente espera.** Permite que trabajen juntas
clases que de otro modo no podrían por tener interfaces incompatibles (GoF).

## 2. Problema en la Cafetería The Bear

La caja cobra con `ProcesadorPago.cobrar(folio, totalEnPesos)`. La terminal del Banco del Norte pide
`ejecutarTransaccion(montoCentavos, codigoMoneda, numeroOperacion)`, exige abrir sesión y responde con texto
como `"00;AUT345448"`. Ninguna de las dos se puede modificar.

## 3. Solución aplicada

`AdaptadorTerminalBancaria` implementa `ProcesadorPago`, contiene la `TerminalBancaria` y, por cada cobro,
traduce folio → número de operación, pesos → centavos, pesos → código `"484"`, abre la sesión la primera vez,
delega el cargo y traduce la respuesta a `ResultadoCobro`.

## 4. Participantes

| Rol en el patrón | Clase | Responsabilidad |
|---|---|---|
| Interfaz objetivo | `ProcesadorPago` | Lo que la caja necesita. |
| Cliente | `CajaRegistradora` | Pide el cobro y emite el ticket; solo conoce la interfaz objetivo. |
| Adaptador | `AdaptadorTerminalBancaria` | Implementa el objetivo, traduce y delega. |
| Componente existente | `TerminalBancaria` | Código del proveedor con interfaz incompatible; no se modifica. |
| Implementación nativa | `PagoEnEfectivo` | Ya habla el objetivo: no necesita adaptador. |

## 5. Diagramas UML

![Diagrama de clases de Adapter](../uml/diagrama-clases.svg)

Diagrama de secuencia del caso de uso: [`../uml/diagrama-secuencia.svg`](../uml/diagrama-secuencia.svg)

Fuente editable: [`uml-fuentes/diagrama-clases.puml`](../../uml-fuentes/diagrama-clases.puml)

## 6. Fragmento clave del código

```java
@Override
public ResultadoCobro cobrar(String folioPedido, BigDecimal totalEnPesos) {
    int numeroOperacion = traducirFolio(folioPedido);     // "PED-0042" → 42
    long montoCentavos = traducirMonto(totalEnPesos);     // 128.50 → 12850
    if (!sesionAbierta) {
        terminal.abrirSesion(numeroComercio);
        sesionAbierta = true;
    }
    String respuesta = terminal.ejecutarTransaccion(montoCentavos, TerminalBancaria.CODIGO_PESO_MEXICANO, numeroOperacion);
    return traducirRespuesta(folioPedido, totalEnPesos, respuesta);
}
```

> **Variante usada.** Adaptador **de objeto** (composición): el adaptador contiene la terminal. El adaptador
> **de clase** heredaría de `TerminalBancaria`, lo que aquí es imposible porque la clase del proveedor es
> `final`, y además expondría a la caja los métodos del banco.

## 7. Ventajas

- Ni la caja ni el banco se modifican.
- La traducción vive en un solo lugar y se prueba aparte.
- Cambiar de banco es escribir otro adaptador.
- El cliente se prueba con medios de pago simulados.

## 8. Limitaciones

- Una capa más: más clases y un punto extra al depurar.
- Solo traduce lo que ambas interfaces pueden expresar.
- Si el proveedor cambia su API, el adaptador debe actualizarse.

## 9. ¿Cuándo usarlo?

Cuando quieres usar una clase existente (proveedor, código heredado o biblioteca) cuya interfaz no coincide
con la que tu sistema ya usa, y no puedes o no quieres modificarla.

## 10. Cómo comprobarlo

```bash
./scripts/compilar.sh && ./scripts/ejecutar.sh
```

Pruebas: [`src/test/java/com/thebear/cafeteria/adaptador/CriteriosAceptacionAdaptadorTest.java`](../../src/test/java/com/thebear/cafeteria/adaptador/CriteriosAceptacionAdaptadorTest.java)

Incompatibilidad, responsabilidades y limitación: [README, secciones 3 y 4](../../README.md#3-incompatibilidad-resuelta).

## 11. Infografía

![Infografía del patrón Adapter](../infografia_patron.png)

---
[← Volver al README](../../README.md)
