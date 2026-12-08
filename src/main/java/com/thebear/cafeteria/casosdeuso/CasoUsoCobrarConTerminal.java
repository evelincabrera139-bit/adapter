package com.thebear.cafeteria.casosdeuso;

import com.thebear.cafeteria.adaptador.AdaptadorTerminalBancaria;
import com.thebear.cafeteria.pagos.CajaRegistradora;
import com.thebear.cafeteria.pagos.PagoEnEfectivo;
import com.thebear.cafeteria.proveedor.TerminalBancaria;
import com.thebear.cafeteria.util.Moneda;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Caso de uso <b>CU-06 · Cobrar pedidos con la terminal bancaria</b> (patrón <b>Adapter</b>).
 *
 * <p>Este caso de uso es el <b>punto de ensamblaje</b>: es el único lugar que conoce las clases
 * concretas. Crea la terminal del proveedor, la envuelve en el adaptador y entrega a la caja solo
 * la interfaz objetivo. Después muestra, línea por línea, qué invocó la caja y qué recibió la
 * terminal.</p>
 */
public class CasoUsoCobrarConTerminal implements CasoDeUso {

    /** Número de comercio que el banco asignó a The Bear. */
    public static final int NUMERO_COMERCIO = 4410;

    /** Límite de autorización de la terminal: $2,000.00 = 200 000 centavos. */
    public static final long LIMITE_CENTAVOS = 200_000L;

    /**
     * Crea el caso de uso.
     */
    public CasoUsoCobrarConTerminal() {
        // Sin estado: cada ejecución arma sus propios objetos.
    }

    /**
     * Nombre del caso de uso.
     *
     * @return "CU-06 Cobrar pedidos con la terminal bancaria"
     */
    @Override
    public String obtenerNombre() {
        return "CU-06 Cobrar pedidos con la terminal bancaria";
    }

    /**
     * Patrón que pone en práctica.
     *
     * @return "Adapter"
     */
    @Override
    public String obtenerPatron() {
        return "Adapter";
    }

    /**
     * Ejecuta el cobro en efectivo, el cobro con la terminal adaptada, un rechazo del banco y una
     * entrada que el adaptador no puede traducir.
     *
     * @return bitácora de la ejecución
     */
    @Override
    public List<String> ejecutar() {
        List<String> bitacora = new ArrayList<>();
        bitacora.add("Interfaz objetivo: ProcesadorPago.cobrar(folio, totalEnPesos) · componente existente: "
                + "TerminalBancaria.ejecutarTransaccion(montoCentavos, codigoMoneda, numeroOperacion)");

        // 1. Medio de pago nativo: ya habla la interfaz objetivo.
        CajaRegistradora cajaEfectivo = new CajaRegistradora(new PagoEnEfectivo());
        bitacora.add("Caja con efectivo → " + cajaEfectivo.cobrarPedido("PED-0041", Moneda.de("85.00")));

        // 2. Componente existente envuelto en el adaptador; la caja recibe solo la interfaz objetivo.
        TerminalBancaria terminal = new TerminalBancaria(NUMERO_COMERCIO, LIMITE_CENTAVOS);
        CajaRegistradora cajaTarjeta = new CajaRegistradora(new AdaptadorTerminalBancaria(terminal, NUMERO_COMERCIO));

        BigDecimal total = Moneda.de("128.50");
        String ticket = cajaTarjeta.cobrarPedido("PED-0042", total);
        bitacora.add("1) La caja invoca la interfaz objetivo → " + ultimo(cajaTarjeta.obtenerRegistro()));
        bitacora.add("2) El adaptador traduce → folio \"PED-0042\" = operación "
                + AdaptadorTerminalBancaria.traducirFolio("PED-0042") + " · " + Moneda.formatear(total) + " = "
                + AdaptadorTerminalBancaria.traducirMonto(total) + " centavos · pesos = código \""
                + TerminalBancaria.CODIGO_PESO_MEXICANO + "\"");
        List<String> diario = terminal.obtenerDiario();
        bitacora.add("3) La terminal recibe → " + diario.get(0));
        bitacora.add("                        " + diario.get(1));
        bitacora.add("4) La caja recibe la respuesta traducida → " + ticket);

        // 3. Rechazo del banco: el código "51;" se traduce a un resultado legible.
        String rechazo = cajaTarjeta.cobrarPedido("PED-0043", Moneda.de("2500.00"));
        bitacora.add("Rechazo del banco → la terminal recibe " + ultimo(terminal.obtenerDiario()));
        bitacora.add("   y la caja muestra → " + rechazo);

        // 4. Entrada que no se puede traducir: no llega a la terminal.
        int transaccionesAntes = terminal.obtenerDiario().size();
        try {
            cajaTarjeta.cobrarPedido("MESA-3", Moneda.de("60.00"));
        } catch (IllegalArgumentException error) {
            bitacora.add("Entrada no traducible → " + error.getMessage() + " (la terminal sigue con "
                    + terminal.obtenerDiario().size() + " registros; antes tenía " + transaccionesAntes + ")");
        }
        return bitacora;
    }

    /**
     * Último elemento de una lista.
     *
     * @param lista lista no vacía
     * @return su último elemento
     */
    private static String ultimo(List<String> lista) {
        return lista.get(lista.size() - 1);
    }
}
