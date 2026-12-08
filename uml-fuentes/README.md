# Fuentes editables de los diagramas UML · Patrón Adapter

Por requisito de la actividad, **`docs/uml/` contiene únicamente los diagramas en formato SVG**:

| Diagrama | Tipo UML | Entregable (SVG) | Fuente editable |
|----------|----------|------------------|-----------------|
| Roles del patrón Adapter | **Clases** | [`docs/uml/diagrama-clases.svg`](../docs/uml/diagrama-clases.svg) | [`diagrama-clases.puml`](diagrama-clases.puml) |
| CU-06 Cobrar pedidos con la terminal bancaria | **Secuencia** | [`docs/uml/diagrama-secuencia.svg`](../docs/uml/diagrama-secuencia.svg) | [`diagrama-secuencia.puml`](diagrama-secuencia.puml) |

Las fuentes viven aquí, en `uml-fuentes/`, para que los diagramas se puedan **editar** sin mezclar otros
formatos con los entregables.

## Cómo editar y regenerar

```bash
./scripts/generar-diagramas.sh        # escribe solo los .svg en docs/uml/
```

- **Con PlantUML instalado** (comando `plantuml`, o `PLANTUML_JAR=/ruta/plantuml.jar`), el script exporta a SVG
  directamente desde los `.puml`.
- **Sin PlantUML**, usa las fuentes equivalentes de [`exportacion/`](exportacion/): Graphviz (`.dot`) para el
  diagrama de clases y un script de Python para el de secuencia. Así se generaron los SVG incluidos, porque en
  el entorno donde se construyó el proyecto no se pudo ejecutar PlantUML. El contenido (clases, roles,
  relaciones y mensajes) es el mismo que el de los `.puml`.
- En **VS Code**, con la extensión *PlantUML* (jebbs.plantuml): abrir el `.puml` → `Alt+D` para la vista
  previa → *Export Current Diagram* → **SVG**, y guardarlo en `docs/uml/`.

## Roles del patrón en el diagrama de clases

| Estereotipo | Elemento | Rol |
|-------------|----------|-----|
| `«Interfaz objetivo (Target)»` | `ProcesadorPago` | Lo que la caja necesita: `cobrar(folio, totalEnPesos)` |
| `«Cliente»` | `CajaRegistradora` | Solo conoce la interfaz objetivo |
| `«Adaptador (Adapter)»` | `AdaptadorTerminalBancaria` | Implementa el objetivo, **contiene** la terminal (rombo de agregación), traduce y delega |
| `«Componente existente (Adaptee)»` | `TerminalBancaria` | Código del proveedor, en su propio paquete; no se modifica |
| `«Implementación nativa»` | `PagoEnEfectivo` | Implementa el objetivo directamente, sin adaptador |

Los tres recuadros punteados son los paquetes `pagos` (sistema de The Bear), `adaptador` y `proveedor`: la
única flecha que cruza de la cafetería al banco sale del adaptador. La nota resume las traducciones.

## Diagrama de secuencia

Muestra que la caja invoca `ProcesadorPago.cobrar("PED-0042", 128.50)`; el adaptador traduce folio y monto,
abre la sesión (solo la primera vez), delega `ejecutarTransaccion(12850, "484", 42)` y convierte la respuesta
`"00;AUT345448"` en un `ResultadoCobro`. Después, el rechazo `"51;"` (fondos insuficientes) y una entrada no
traducible (`MESA-3`), que se rechaza sin llegar a la terminal.
