package com.thebear.cafeteria;

import com.thebear.cafeteria.casosdeuso.CasoDeUso;
import com.thebear.cafeteria.casosdeuso.CasoUsoCobrarConTerminal;

import java.util.List;

/**
 * Punto de entrada de la aplicación de consola de la Cafetería The Bear ·
 * patrón <b>Adapter</b>.
 *
 * <p>Ejecuta el caso de uso <b>CU-06 · Cobrar pedidos con la terminal bancaria</b> e imprime su
 * bitácora en la consola.</p>
 */
public final class AplicacionCafeteria {

    /** Constructor privado: la clase solo contiene el método {@code main}. */
    private AplicacionCafeteria() {
    }

    /**
     * Catálogo de casos de uso de la aplicación.
     *
     * @return lista con el caso de uso del patrón Adapter
     */
    public static List<CasoDeUso> catalogoCasosDeUso() {
        return List.of(new CasoUsoCobrarConTerminal());
    }

    /**
     * Ejecuta la demostración.
     *
     * @param argumentos no se usan; el proyecto tiene un solo caso de uso
     */
    public static void main(String[] argumentos) {
        System.out.println("==============================================");
        System.out.println("   CAFETERÍA THE BEAR · Patrón Adapter");
        System.out.println("==============================================");
        catalogoCasosDeUso().forEach(AplicacionCafeteria::imprimir);
    }

    /**
     * Imprime en consola el encabezado y la bitácora de un caso de uso.
     *
     * @param caso caso de uso a ejecutar e imprimir
     */
    private static void imprimir(CasoDeUso caso) {
        System.out.println();
        System.out.println("▶ " + caso.obtenerNombre() + "  [" + caso.obtenerPatron() + "]");
        System.out.println("----------------------------------------------");
        caso.ejecutar().forEach(linea -> System.out.println("  " + linea));
    }
}
