package com.thebear.cafeteria.casosdeuso;

import com.thebear.cafeteria.AplicacionCafeteria;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de integración del caso de uso CU-06 (Adapter): se ejecuta de principio a fin.
 */
public class CasosDeUsoTest {

    /**
     * Crea una instancia de {@code CasosDeUsoTest}.
     */
    public CasosDeUsoTest() {
        // Sin estado inicial que configurar.
    }

    /** El catálogo contiene el caso de uso del patrón. */
    @Test
    public void elCatalogoContieneElCasoDeUso() {
        List<CasoDeUso> casos = AplicacionCafeteria.catalogoCasosDeUso();
        assertEquals(1, casos.size());
        assertEquals("Adapter", casos.get(0).obtenerPatron());
        assertEquals("CU-06 Cobrar pedidos con la terminal bancaria", casos.get(0).obtenerNombre());
    }

    /** La demostración cobra en efectivo, con la terminal adaptada, muestra el rechazo y la entrada inválida. */
    @Test
    public void laDemostracionCubreTodosLosCasos() {
        String bitacora = String.join("\n", new CasoUsoCobrarConTerminal().ejecutar());
        assertTrue(bitacora.contains("Caja con efectivo → Ticket PED-0041 · $85.00 MXN · APROBADO (pago en efectivo)"));
        assertTrue(bitacora.contains("4) La caja recibe la respuesta traducida → Ticket PED-0042 · $128.50 MXN · APROBADO (autorización AUT345448)"));
        assertTrue(bitacora.contains("numeroOperacion=43) → \"51;\""));
        assertTrue(bitacora.contains("Entrada no traducible → El folio \"MESA-3\" no tiene el formato PED-#### (la terminal sigue con 3 registros; antes tenía 3)"));
    }
}
