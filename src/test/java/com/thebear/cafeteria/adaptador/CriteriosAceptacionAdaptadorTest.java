package com.thebear.cafeteria.adaptador;

import com.thebear.cafeteria.casosdeuso.CasoUsoCobrarConTerminal;
import com.thebear.cafeteria.pagos.CajaRegistradora;
import com.thebear.cafeteria.pagos.PagoEnEfectivo;
import com.thebear.cafeteria.pagos.ProcesadorPago;
import com.thebear.cafeteria.pagos.ResultadoCobro;
import com.thebear.cafeteria.proveedor.TerminalBancaria;
import com.thebear.cafeteria.util.Moneda;
import org.junit.Test;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de los <b>criterios de aceptación</b> del patrón Adapter.
 *
 * <ul>
 *   <li><b>CA1</b>: el cliente usa una interfaz objetivo común y no depende de la clase incompatible.</li>
 *   <li><b>CA2</b>: el adaptador implementa la interfaz, contiene el componente existente y traduce
 *       correctamente operaciones y parámetros.</li>
 *   <li><b>CA3</b>: la ejecución muestra que el cliente invoca la interfaz objetivo y que la operación
 *       traducida llega al componente existente con los datos esperados.</li>
 *   <li><b>CA4</b>: el README explica la incompatibilidad, las responsabilidades y la limitación.</li>
 * </ul>
 */
public class CriteriosAceptacionAdaptadorTest {

    /**
     * Crea la clase de pruebas.
     */
    public CriteriosAceptacionAdaptadorTest() {
        // Sin estado inicial que configurar.
    }

    /**
     * Terminal nueva con el comercio y el límite del caso de uso.
     *
     * @return terminal del proveedor
     */
    private static TerminalBancaria terminalNueva() {
        return new TerminalBancaria(CasoUsoCobrarConTerminal.NUMERO_COMERCIO, CasoUsoCobrarConTerminal.LIMITE_CENTAVOS);
    }

    /**
     * Lee el código compilado de una clase como texto para buscar referencias a otras clases.
     *
     * @param clase clase a leer
     * @return contenido del archivo .class
     * @throws IOException si no se puede leer
     */
    private static String bytecode(Class<?> clase) throws IOException {
        try (InputStream entrada = clase.getResourceAsStream(clase.getSimpleName() + ".class")) {
            return new String(entrada.readAllBytes(), StandardCharsets.ISO_8859_1);
        }
    }

    // ---------------------------------------------------------------- CA1

    /**
     * CA1: la caja solo recibe y guarda la interfaz objetivo y su código no menciona al proveedor.
     *
     * @throws IOException si no se puede leer el bytecode
     */
    @Test
    public void ca1_elClienteSoloDependeDeLaInterfazObjetivo() throws IOException {
        for (Constructor<?> constructor : CajaRegistradora.class.getConstructors()) {
            assertEquals(List.of(ProcesadorPago.class), Arrays.asList(constructor.getParameterTypes()));
        }
        for (Field campo : CajaRegistradora.class.getDeclaredFields()) {
            assertFalse(campo.getType().getName().contains("proveedor"));
            assertFalse(campo.getType().getName().contains("adaptador"));
        }
        String codigo = bytecode(CajaRegistradora.class);
        assertFalse("La caja no debe mencionar la terminal", codigo.contains("TerminalBancaria"));
        assertFalse("La caja no debe mencionar el adaptador", codigo.contains("AdaptadorTerminalBancaria"));
        assertTrue(codigo.contains("ProcesadorPago"));
    }

    /** CA1: la terminal es incompatible: no implementa la interfaz objetivo ni tiene un método cobrar. */
    @Test
    public void ca1_laTerminalTieneUnaInterfazIncompatible() {
        assertFalse(ProcesadorPago.class.isAssignableFrom(TerminalBancaria.class));
        for (Method metodo : TerminalBancaria.class.getMethods()) {
            assertFalse("cobrar".equals(metodo.getName()));
        }
    }

    /** CA1: el mismo código de la caja funciona con el medio nativo y con el adaptado. */
    @Test
    public void ca1_laCajaTrabajaIgualConCualquierImplementacion() {
        List<ProcesadorPago> procesadores = List.of(new PagoEnEfectivo(),
                new AdaptadorTerminalBancaria(terminalNueva(), CasoUsoCobrarConTerminal.NUMERO_COMERCIO));
        for (ProcesadorPago procesador : procesadores) {
            String ticket = new CajaRegistradora(procesador).cobrarPedido("PED-0010", Moneda.de("45.00"));
            assertTrue(ticket, ticket.startsWith("Ticket PED-0010 · $45.00 MXN · APROBADO"));
        }
    }

    // ---------------------------------------------------------------- CA2

    /**
     * CA2: el adaptador implementa la interfaz objetivo y contiene la terminal (adaptador de objeto).
     *
     * @throws NoSuchMethodException si el adaptador no tiene el constructor esperado
     */
    @Test
    public void ca2_elAdaptadorImplementaLaInterfazYContieneLaTerminal() throws NoSuchMethodException {
        assertTrue(ProcesadorPago.class.isAssignableFrom(AdaptadorTerminalBancaria.class));
        assertEquals(Object.class, AdaptadorTerminalBancaria.class.getSuperclass());
        boolean contieneTerminal = Arrays.stream(AdaptadorTerminalBancaria.class.getDeclaredFields())
                .anyMatch(campo -> campo.getType() == TerminalBancaria.class
                        && Modifier.isPrivate(campo.getModifiers()) && Modifier.isFinal(campo.getModifiers()));
        assertTrue(contieneTerminal);
        AdaptadorTerminalBancaria.class.getConstructor(TerminalBancaria.class, int.class);
        assertThrows(NullPointerException.class, () -> new AdaptadorTerminalBancaria(null, 1));
    }

    /** CA2: traducción del monto de pesos a centavos y rechazo de lo que no se puede traducir. */
    @Test
    public void ca2_traduceElMontoAPesosEnCentavos() {
        assertEquals(12_850L, AdaptadorTerminalBancaria.traducirMonto(new BigDecimal("128.50")));
        assertEquals(8_500L, AdaptadorTerminalBancaria.traducirMonto(new BigDecimal("85")));
        assertEquals(50L, AdaptadorTerminalBancaria.traducirMonto(new BigDecimal("0.5")));
        assertEquals(1_999L, AdaptadorTerminalBancaria.traducirMonto(new BigDecimal("19.990")));
        assertThrows(IllegalArgumentException.class, () -> AdaptadorTerminalBancaria.traducirMonto(new BigDecimal("1.005")));
        assertThrows(IllegalArgumentException.class, () -> AdaptadorTerminalBancaria.traducirMonto(BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> AdaptadorTerminalBancaria.traducirMonto(null));
    }

    /** CA2: traducción del folio de la cafetería al número de operación del banco. */
    @Test
    public void ca2_traduceElFolioANumeroDeOperacion() {
        assertEquals(42, AdaptadorTerminalBancaria.traducirFolio("PED-0042"));
        assertEquals(7, AdaptadorTerminalBancaria.traducirFolio("PED-7"));
        assertEquals("El folio \"MESA-3\" no tiene el formato PED-####",
                assertThrows(IllegalArgumentException.class,
                        () -> AdaptadorTerminalBancaria.traducirFolio("MESA-3")).getMessage());
        assertThrows(IllegalArgumentException.class, () -> AdaptadorTerminalBancaria.traducirFolio(null));
    }

    /** CA2: traducción de las respuestas de texto del banco a {@link ResultadoCobro}. */
    @Test
    public void ca2_traduceLasRespuestasDelBanco() {
        BigDecimal total = Moneda.de("10.00");
        ResultadoCobro aprobado = AdaptadorTerminalBancaria.traducirRespuesta("PED-1", total, "00;AUT000123");
        assertTrue(aprobado.aprobado());
        assertEquals("autorización AUT000123", aprobado.detalle());
        assertEquals("fondos insuficientes", AdaptadorTerminalBancaria.traducirRespuesta("PED-1", total, "51;").detalle());
        assertEquals("moneda no permitida", AdaptadorTerminalBancaria.traducirRespuesta("PED-1", total, "57;").detalle());
        assertEquals("la terminal no tenía sesión abierta",
                AdaptadorTerminalBancaria.traducirRespuesta("PED-1", total, "96;").detalle());
        ResultadoCobro desconocido = AdaptadorTerminalBancaria.traducirRespuesta("PED-1", total, "99;");
        assertFalse(desconocido.aprobado());
        assertEquals("código desconocido del banco: 99", desconocido.detalle());
    }

    /** CA2: el adaptador cubre el protocolo: abre sesión una sola vez antes de cobrar. */
    @Test
    public void ca2_abreLaSesionUnaSolaVez() {
        TerminalBancaria terminal = terminalNueva();
        AdaptadorTerminalBancaria adaptador = new AdaptadorTerminalBancaria(terminal, CasoUsoCobrarConTerminal.NUMERO_COMERCIO);
        adaptador.cobrar("PED-0001", Moneda.de("30.00"));
        adaptador.cobrar("PED-0002", Moneda.de("40.00"));
        List<String> diario = terminal.obtenerDiario();
        assertEquals(3, diario.size());
        assertEquals("abrirSesion(numeroComercio=4410) → sesión abierta", diario.get(0));
        assertEquals(1, diario.stream().filter(linea -> linea.startsWith("abrirSesion")).count());
    }

    /** CA2: sin el adaptador, la terminal rechaza el cargo por no tener sesión (el protocolo difiere). */
    @Test
    public void ca2_sinAdaptadorElProtocoloFalla() {
        assertEquals("96;", terminalNueva().ejecutarTransaccion(1_000L, TerminalBancaria.CODIGO_PESO_MEXICANO, 1));
    }

    /** CA2: lo que no se puede traducir no llega a la terminal. */
    @Test
    public void ca2_lasEntradasInvalidasNoLleganALaTerminal() {
        TerminalBancaria terminal = terminalNueva();
        CajaRegistradora caja = new CajaRegistradora(
                new AdaptadorTerminalBancaria(terminal, CasoUsoCobrarConTerminal.NUMERO_COMERCIO));
        assertThrows(IllegalArgumentException.class, () -> caja.cobrarPedido("MESA-3", Moneda.de("60.00")));
        assertThrows(IllegalArgumentException.class, () -> caja.cobrarPedido("PED-0005", new BigDecimal("9.999")));
        assertTrue(terminal.obtenerDiario().isEmpty());
    }

    /**
     * CA2: el componente existente no se modificó: es final y no conoce a la cafetería.
     *
     * @throws IOException si no se puede leer el bytecode
     */
    @Test
    public void ca2_elComponenteExistenteNoSeModifica() throws IOException {
        assertTrue(Modifier.isFinal(TerminalBancaria.class.getModifiers()));
        assertEquals(0, TerminalBancaria.class.getInterfaces().length);
        String codigo = bytecode(TerminalBancaria.class);
        assertFalse(codigo.contains("com/thebear/cafeteria/pagos"));
        assertFalse(codigo.contains("com/thebear/cafeteria/adaptador"));
    }

    // ---------------------------------------------------------------- CA3

    /** CA3: la operación traducida llega a la terminal con los datos esperados. */
    @Test
    public void ca3_laOperacionTraducidaLlegaConLosDatosEsperados() {
        TerminalBancaria terminal = terminalNueva();
        CajaRegistradora caja = new CajaRegistradora(
                new AdaptadorTerminalBancaria(terminal, CasoUsoCobrarConTerminal.NUMERO_COMERCIO));
        String ticket = caja.cobrarPedido("PED-0042", Moneda.de("128.50"));
        assertEquals(List.of("ProcesadorPago.cobrar(\"PED-0042\", 128.50)"), caja.obtenerRegistro());
        assertEquals("ejecutarTransaccion(montoCentavos=12850, codigoMoneda=\"484\", numeroOperacion=42) → \"00;AUT345448\"",
                terminal.obtenerDiario().get(1));
        assertTrue(ticket.contains("APROBADO (autorización AUT345448)"));
    }

    /** CA3: la ejecución del caso de uso muestra la invocación del cliente y lo que recibió la terminal. */
    @Test
    public void ca3_laEjecucionMuestraLaCadenaCompleta() {
        String salida = String.join("\n", new CasoUsoCobrarConTerminal().ejecutar());
        assertTrue(salida.contains("1) La caja invoca la interfaz objetivo → ProcesadorPago.cobrar(\"PED-0042\", 128.50)"));
        assertTrue(salida.contains("2) El adaptador traduce → folio \"PED-0042\" = operación 42"));
        assertTrue(salida.contains("3) La terminal recibe → abrirSesion(numeroComercio=4410)"));
        assertTrue(salida.contains("ejecutarTransaccion(montoCentavos=12850, codigoMoneda=\"484\", numeroOperacion=42)"));
        assertTrue(salida.contains("RECHAZADO (fondos insuficientes)"));
    }

    // ---------------------------------------------------------------- CA4

    /**
     * CA4: el README explica la incompatibilidad, las responsabilidades y la limitación.
     *
     * @throws IOException si no se puede leer el README
     */
    @Test
    public void ca4_elReadmeExplicaIncompatibilidadResponsabilidadesYLimitacion() throws IOException {
        String readme = Files.readString(Path.of("README.md"), StandardCharsets.UTF_8);
        assertTrue(readme.contains("## 3. Incompatibilidad resuelta"));
        assertTrue(readme.contains("## 4. Responsabilidades: cliente, adaptador y proveedor"));
        assertTrue(readme.contains("Limitación principal"));
    }
}
