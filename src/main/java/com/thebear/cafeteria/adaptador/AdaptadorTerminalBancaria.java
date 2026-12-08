package com.thebear.cafeteria.adaptador;

import com.thebear.cafeteria.pagos.ProcesadorPago;
import com.thebear.cafeteria.pagos.ResultadoCobro;
import com.thebear.cafeteria.proveedor.TerminalBancaria;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * <b>Adaptador (Adapter)</b>: permite que la caja cobre con la terminal del Banco del Norte sin que
 * ninguna de las dos cambie.
 *
 * <p>Es un <b>adaptador de objeto</b>: implementa la interfaz objetivo {@link ProcesadorPago} y
 * <b>contiene</b> (recibe en el constructor) la {@link TerminalBancaria} existente. Por cada
 * cobro hace cuatro traducciones y luego <b>delega</b>:</p>
 *
 * <table>
 *   <caption>Traducciones que hace el adaptador</caption>
 *   <tr><th>Lo que envía la caja</th><th>Lo que recibe la terminal</th></tr>
 *   <tr><td>folio {@code "PED-0042"}</td><td>número de operación {@code 42}</td></tr>
 *   <tr><td>total {@code 128.50} pesos</td><td>{@code 12850} centavos</td></tr>
 *   <tr><td>moneda implícita: pesos (MXN)</td><td>código {@code "484"}</td></tr>
 *   <tr><td>(sin sesión)</td><td>{@code abrirSesion(numeroComercio)} la primera vez</td></tr>
 *   <tr><td>{@link ResultadoCobro}</td><td>respuesta {@code "00;AUT345448"} o {@code "51;"}</td></tr>
 * </table>
 *
 * <p>Las entradas que no se pueden traducir (folio con otro formato, más de dos decimales, total
 * cero o negativo) se rechazan con {@link IllegalArgumentException} <b>antes</b> de llegar a la
 * terminal.</p>
 */
public class AdaptadorTerminalBancaria implements ProcesadorPago {

    /** Formato del folio de la cafetería: "PED-" seguido de 1 a 6 dígitos. */
    private static final Pattern FORMATO_FOLIO = Pattern.compile("PED-(\\d{1,6})");

    /** Componente existente al que se delega (no se modifica). */
    private final TerminalBancaria terminal;

    /** Número de comercio con el que se abre la sesión en la terminal. */
    private final int numeroComercio;

    /** Indica si el adaptador ya abrió la sesión con la terminal. */
    private boolean sesionAbierta;

    /**
     * Crea el adaptador alrededor de la terminal existente.
     *
     * @param terminal       terminal bancaria del proveedor
     * @param numeroComercio número de comercio asignado por el banco
     */
    public AdaptadorTerminalBancaria(TerminalBancaria terminal, int numeroComercio) {
        this.terminal = Objects.requireNonNull(terminal, "El adaptador necesita la terminal bancaria");
        this.numeroComercio = numeroComercio;
    }

    /**
     * Traduce la solicitud de la caja al protocolo del banco y delega en la terminal.
     *
     * @param folioPedido  folio con formato {@code PED-####}
     * @param totalEnPesos total en pesos, con hasta dos decimales
     * @return la respuesta del banco traducida a {@link ResultadoCobro}
     * @throws IllegalArgumentException si el folio o el total no se pueden traducir
     */
    @Override
    public ResultadoCobro cobrar(String folioPedido, BigDecimal totalEnPesos) {
        int numeroOperacion = traducirFolio(folioPedido);
        long montoCentavos = traducirMonto(totalEnPesos);
        if (!sesionAbierta) {
            terminal.abrirSesion(numeroComercio);
            sesionAbierta = true;
        }
        String respuesta = terminal.ejecutarTransaccion(montoCentavos, TerminalBancaria.CODIGO_PESO_MEXICANO,
                numeroOperacion);
        return traducirRespuesta(folioPedido, totalEnPesos, respuesta);
    }

    /**
     * Nombre del medio de pago adaptado.
     *
     * @return "Terminal Banco del Norte (adaptada)"
     */
    @Override
    public String obtenerNombre() {
        return "Terminal Banco del Norte (adaptada)";
    }

    /**
     * Traduce el folio de la cafetería al número de operación del banco.
     *
     * @param folioPedido folio con formato {@code PED-####}
     * @return número de operación, por ejemplo {@code 42} para {@code "PED-0042"}
     * @throws IllegalArgumentException si el folio no tiene el formato esperado
     */
    public static int traducirFolio(String folioPedido) {
        Matcher coincidencia = FORMATO_FOLIO.matcher(folioPedido == null ? "" : folioPedido);
        if (!coincidencia.matches()) {
            throw new IllegalArgumentException("El folio \"" + folioPedido + "\" no tiene el formato PED-####");
        }
        return Integer.parseInt(coincidencia.group(1));
    }

    /**
     * Traduce un total en pesos a centavos.
     *
     * @param totalEnPesos total en pesos, mayor que cero y con hasta dos decimales
     * @return el total en centavos, por ejemplo {@code 12850} para {@code 128.50}
     * @throws IllegalArgumentException si el total es nulo, no es positivo o tiene más de dos decimales
     */
    public static long traducirMonto(BigDecimal totalEnPesos) {
        if (totalEnPesos == null || totalEnPesos.signum() <= 0) {
            throw new IllegalArgumentException("El total debe ser mayor que cero");
        }
        if (totalEnPesos.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("El total " + totalEnPesos.toPlainString()
                    + " tiene más de dos decimales y no se puede expresar en centavos");
        }
        return totalEnPesos.movePointRight(2).longValueExact();
    }

    /**
     * Traduce la respuesta de texto del banco a un {@link ResultadoCobro}.
     *
     * @param folioPedido  folio del pedido
     * @param totalEnPesos total del pedido
     * @param respuesta    respuesta de la terminal, por ejemplo {@code "00;AUT345448"}
     * @return resultado en términos de la cafetería
     */
    static ResultadoCobro traducirRespuesta(String folioPedido, BigDecimal totalEnPesos, String respuesta) {
        String[] partes = respuesta.split(";", -1);
        String codigo = partes[0];
        String autorizacion = partes.length > 1 ? partes[1] : "";
        switch (codigo) {
            case TerminalBancaria.APROBADA:
                return ResultadoCobro.aprobado(folioPedido, totalEnPesos, "autorización " + autorizacion);
            case TerminalBancaria.FONDOS_INSUFICIENTES:
                return ResultadoCobro.rechazado(folioPedido, totalEnPesos, "fondos insuficientes");
            case TerminalBancaria.MONTO_INVALIDO:
                return ResultadoCobro.rechazado(folioPedido, totalEnPesos, "el banco consideró inválido el monto");
            case TerminalBancaria.MONEDA_NO_PERMITIDA:
                return ResultadoCobro.rechazado(folioPedido, totalEnPesos, "moneda no permitida");
            case TerminalBancaria.SIN_SESION:
                return ResultadoCobro.rechazado(folioPedido, totalEnPesos, "la terminal no tenía sesión abierta");
            default:
                return ResultadoCobro.rechazado(folioPedido, totalEnPesos, "código desconocido del banco: " + codigo);
        }
    }
}
