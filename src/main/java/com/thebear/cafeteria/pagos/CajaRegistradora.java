package com.thebear.cafeteria.pagos;

import com.thebear.cafeteria.util.Moneda;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * <b>Cliente</b> del patrón Adapter: la caja registradora de The Bear.
 *
 * <p>Su responsabilidad es <b>pedir el cobro y emitir el ticket</b>. Depende <b>solo</b> de la
 * interfaz objetivo {@link ProcesadorPago}: no sabe si detrás hay efectivo, una terminal bancaria
 * adaptada u otro proveedor. Registra cada invocación a la interfaz objetivo para que la
 * demostración muestre qué pidió exactamente.</p>
 */
public class CajaRegistradora {

    /** Medio de pago con el que cobra la caja (interfaz objetivo). */
    private final ProcesadorPago procesador;

    /** Registro de las invocaciones que la caja hizo a la interfaz objetivo. */
    private final List<String> registro = new ArrayList<>();

    /**
     * Crea la caja con el medio de pago que recibirá los cobros.
     *
     * @param procesador cualquier implementación de {@link ProcesadorPago}
     */
    public CajaRegistradora(ProcesadorPago procesador) {
        this.procesador = Objects.requireNonNull(procesador, "La caja necesita un procesador de pago");
    }

    /**
     * Cobra un pedido a través de la interfaz objetivo y devuelve el ticket.
     *
     * @param folioPedido folio del pedido
     * @param total       total en pesos
     * @return texto del ticket con el resultado del cobro
     */
    public String cobrarPedido(String folioPedido, BigDecimal total) {
        registro.add("ProcesadorPago.cobrar(\"" + folioPedido + "\", " + total.toPlainString() + ")");
        ResultadoCobro resultado = procesador.cobrar(folioPedido, total);
        return "Ticket " + resultado.folioPedido() + " · " + Moneda.formatear(resultado.total()) + " · "
                + (resultado.aprobado() ? "APROBADO" : "RECHAZADO") + " (" + resultado.detalle() + ") vía "
                + procesador.obtenerNombre();
    }

    /**
     * Invocaciones que la caja hizo a la interfaz objetivo.
     *
     * @return copia inmutable del registro
     */
    public List<String> obtenerRegistro() {
        return List.copyOf(registro);
    }
}
