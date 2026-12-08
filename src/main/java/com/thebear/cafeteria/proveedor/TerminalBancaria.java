package com.thebear.cafeteria.proveedor;

import java.util.ArrayList;
import java.util.List;

/**
 * <b>Componente existente (Adaptee)</b>: terminal punto de venta que el Banco del Norte entrega
 * a la cafetería como biblioteca cerrada.
 *
 * <p>Esta clase representa código de un <b>proveedor externo</b>: The Bear <b>no puede ni debe
 * modificarla</b> (por eso es {@code final} y no conoce nada del sistema de la cafetería). Su
 * interfaz es incompatible con la que necesita la caja:</p>
 *
 * <ul>
 *   <li>el monto se recibe en <b>centavos</b> ({@code long}), no en pesos con decimales;</li>
 *   <li>la moneda se indica con el <b>código numérico ISO 4217</b> ({@code "484"} = peso mexicano);</li>
 *   <li>la operación se identifica con un <b>número entero</b>, no con el folio {@code "PED-0042"};</li>
 *   <li>antes de cobrar hay que <b>abrir sesión</b> con el número de comercio;</li>
 *   <li>la respuesta es un <b>texto con código</b>: {@code "00;AUT123456"} (aprobada) o
 *       {@code "51;"} (rechazada), en lugar de un objeto.</li>
 * </ul>
 *
 * <p>La terminal es una <b>simulación</b> determinista: aprueba los montos hasta su límite de
 * autorización y registra en su diario cada llamada recibida, tal como lo haría el diario de
 * transacciones de una terminal real.</p>
 */
public final class TerminalBancaria {

    /** Código ISO 4217 numérico del peso mexicano, el único que acepta esta terminal. */
    public static final String CODIGO_PESO_MEXICANO = "484";

    /** Código de respuesta: transacción aprobada. */
    public static final String APROBADA = "00";

    /** Código de respuesta: monto inválido (cero o negativo). */
    public static final String MONTO_INVALIDO = "13";

    /** Código de respuesta: fondos insuficientes o monto sobre el límite. */
    public static final String FONDOS_INSUFICIENTES = "51";

    /** Código de respuesta: moneda no permitida. */
    public static final String MONEDA_NO_PERMITIDA = "57";

    /** Código de respuesta: no hay sesión abierta con el comercio. */
    public static final String SIN_SESION = "96";

    /** Número de comercio que el banco asignó a la cafetería. */
    private final int numeroComercio;

    /** Monto máximo, en centavos, que la terminal autoriza por transacción. */
    private final long limiteAutorizacionCentavos;

    /** Indica si ya se abrió sesión con el número de comercio correcto. */
    private boolean sesionAbierta;

    /** Diario de transacciones: cada llamada recibida y su respuesta. */
    private final List<String> diario = new ArrayList<>();

    /**
     * Crea la terminal configurada por el banco.
     *
     * @param numeroComercio             número de comercio asignado a la cafetería
     * @param limiteAutorizacionCentavos monto máximo por transacción, en centavos
     */
    public TerminalBancaria(int numeroComercio, long limiteAutorizacionCentavos) {
        this.numeroComercio = numeroComercio;
        this.limiteAutorizacionCentavos = limiteAutorizacionCentavos;
    }

    /**
     * Abre la sesión con el banco. Solo queda abierta si el número de comercio coincide.
     *
     * @param numeroComercioSolicitado número de comercio con el que se intenta abrir sesión
     */
    public void abrirSesion(int numeroComercioSolicitado) {
        sesionAbierta = numeroComercioSolicitado == numeroComercio;
        diario.add("abrirSesion(numeroComercio=" + numeroComercioSolicitado + ") → "
                + (sesionAbierta ? "sesión abierta" : "comercio desconocido"));
    }

    /**
     * Ejecuta un cargo con la interfaz propia del banco.
     *
     * @param montoCentavos   monto del cargo en centavos
     * @param codigoMoneda    código ISO 4217 numérico de la moneda
     * @param numeroOperacion número de operación del comercio
     * @return respuesta con formato {@code "código;autorización"}; la autorización solo viene si se aprobó
     */
    public String ejecutarTransaccion(long montoCentavos, String codigoMoneda, int numeroOperacion) {
        String respuesta;
        if (!sesionAbierta) {
            respuesta = SIN_SESION + ";";
        } else if (!CODIGO_PESO_MEXICANO.equals(codigoMoneda)) {
            respuesta = MONEDA_NO_PERMITIDA + ";";
        } else if (montoCentavos <= 0) {
            respuesta = MONTO_INVALIDO + ";";
        } else if (montoCentavos > limiteAutorizacionCentavos) {
            respuesta = FONDOS_INSUFICIENTES + ";";
        } else {
            long autorizacion = (numeroOperacion * 7919L + montoCentavos) % 1_000_000L;
            respuesta = APROBADA + ";AUT" + String.format("%06d", autorizacion);
        }
        diario.add("ejecutarTransaccion(montoCentavos=" + montoCentavos + ", codigoMoneda=\"" + codigoMoneda
                + "\", numeroOperacion=" + numeroOperacion + ") → \"" + respuesta + "\"");
        return respuesta;
    }

    /**
     * Diario de transacciones recibidas por la terminal.
     *
     * @return copia inmutable del diario, en orden de llegada
     */
    public List<String> obtenerDiario() {
        return List.copyOf(diario);
    }
}
