package com.thebear.cafeteria.pagos;

import java.math.BigDecimal;

/**
 * <b>Interfaz objetivo (Target)</b>: la forma en que la caja de The Bear necesita cobrar.
 *
 * <p>Habla el idioma de la cafetería: un <b>folio de pedido</b> ({@code "PED-0042"}) y un
 * <b>total en pesos</b> con centavos ({@code 128.50}), y devuelve un {@link ResultadoCobro}.
 * El cliente ({@link CajaRegistradora}) solo conoce esta interfaz.</p>
 */
public interface ProcesadorPago {

    /**
     * Cobra un pedido.
     *
     * @param folioPedido  folio del pedido, con formato {@code PED-####}
     * @param totalEnPesos total a cobrar, en pesos mexicanos
     * @return resultado del cobro (aprobado o rechazado, con su detalle)
     */
    ResultadoCobro cobrar(String folioPedido, BigDecimal totalEnPesos);

    /**
     * Nombre legible del medio de pago, para el ticket.
     *
     * @return por ejemplo "Efectivo en caja"
     */
    String obtenerNombre();
}
