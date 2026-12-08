package com.thebear.cafeteria.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Utilidades para manejar dinero dentro de la Cafetería The Bear.
 *
 * <p>Se usa {@link BigDecimal} en lugar de {@code double} porque los
 * cálculos monetarios con punto flotante acumulan errores de redondeo
 * (por ejemplo, 0.1 + 0.2 no es exactamente 0.3).</p>
 *
 * <p>Clase utilitaria: es {@code final} y su constructor es privado para
 * impedir que se creen instancias.</p>
 */
public final class Moneda {

    /** Número de decimales con los que se expresan los precios (centavos). */
    public static final int DECIMALES = 2;

    /** Constructor privado: esta clase solo ofrece métodos estáticos. */
    private Moneda() {
        throw new UnsupportedOperationException("Clase utilitaria, no se instancia");
    }

    /**
     * Crea un monto monetario a partir de un texto, redondeado a centavos.
     *
     * @param valor texto con el monto, por ejemplo {@code "45.50"}
     * @return el monto como {@link BigDecimal} con dos decimales
     */
    public static BigDecimal de(String valor) {
        return new BigDecimal(valor).setScale(DECIMALES, RoundingMode.HALF_UP);
    }

    /**
     * Redondea un monto a centavos usando redondeo comercial (HALF_UP).
     *
     * @param monto monto a redondear
     * @return el monto redondeado a dos decimales
     */
    public static BigDecimal redondear(BigDecimal monto) {
        return monto.setScale(DECIMALES, RoundingMode.HALF_UP);
    }

    /**
     * Da formato legible a un monto en pesos mexicanos.
     *
     * @param monto monto a formatear
     * @return texto como {@code "$45.50 MXN"}
     */
    public static String formatear(BigDecimal monto) {
        return "$" + redondear(monto).toPlainString() + " MXN";
    }
}
