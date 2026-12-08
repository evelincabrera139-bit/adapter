package com.thebear.cafeteria.pagos;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Resultado de un cobro, expresado en los términos de la cafetería.
 *
 * @param folioPedido folio del pedido cobrado
 * @param total       total cobrado, en pesos
 * @param aprobado    {@code true} si el cobro se aprobó
 * @param detalle     explicación legible: autorización o motivo del rechazo
 */
public record ResultadoCobro(String folioPedido, BigDecimal total, boolean aprobado, String detalle) {

    /**
     * Valida que el resultado tenga todos sus datos.
     *
     * @param folioPedido folio del pedido cobrado
     * @param total       total cobrado, en pesos
     * @param aprobado    {@code true} si el cobro se aprobó
     * @param detalle     explicación legible
     */
    public ResultadoCobro {
        Objects.requireNonNull(folioPedido, "El folio es obligatorio");
        Objects.requireNonNull(total, "El total es obligatorio");
        Objects.requireNonNull(detalle, "El detalle es obligatorio");
    }

    /**
     * Crea un resultado aprobado.
     *
     * @param folioPedido folio del pedido
     * @param total       total cobrado
     * @param detalle     detalle de la aprobación
     * @return resultado aprobado
     */
    public static ResultadoCobro aprobado(String folioPedido, BigDecimal total, String detalle) {
        return new ResultadoCobro(folioPedido, total, true, detalle);
    }

    /**
     * Crea un resultado rechazado.
     *
     * @param folioPedido folio del pedido
     * @param total       total que se intentó cobrar
     * @param motivo      motivo del rechazo
     * @return resultado rechazado
     */
    public static ResultadoCobro rechazado(String folioPedido, BigDecimal total, String motivo) {
        return new ResultadoCobro(folioPedido, total, false, motivo);
    }
}
