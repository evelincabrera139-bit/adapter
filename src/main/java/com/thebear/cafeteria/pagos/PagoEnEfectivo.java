package com.thebear.cafeteria.pagos;

import java.math.BigDecimal;

/**
 * Implementación <b>nativa</b> de la interfaz objetivo: el cobro en efectivo de la propia caja.
 *
 * <p>No necesita adaptador porque ya habla el idioma de {@link ProcesadorPago}. Sirve para mostrar
 * que la caja trabaja igual con un medio de pago propio y con uno adaptado.</p>
 */
public class PagoEnEfectivo implements ProcesadorPago {

    /**
     * Crea el medio de pago en efectivo.
     */
    public PagoEnEfectivo() {
        // Sin configuración: el efectivo se recibe en la caja.
    }

    /**
     * Cobra en efectivo: se aprueba si el total es mayor que cero.
     *
     * @param folioPedido  folio del pedido
     * @param totalEnPesos total a cobrar
     * @return resultado del cobro
     */
    @Override
    public ResultadoCobro cobrar(String folioPedido, BigDecimal totalEnPesos) {
        if (totalEnPesos == null || totalEnPesos.signum() <= 0) {
            return ResultadoCobro.rechazado(folioPedido, totalEnPesos == null ? BigDecimal.ZERO : totalEnPesos,
                    "total inválido");
        }
        return ResultadoCobro.aprobado(folioPedido, totalEnPesos, "pago en efectivo");
    }

    /**
     * Nombre del medio de pago.
     *
     * @return "Efectivo en caja"
     */
    @Override
    public String obtenerNombre() {
        return "Efectivo en caja";
    }
}
