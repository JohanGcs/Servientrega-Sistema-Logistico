package prueba;

import modelo.Mensajero;

/**
 * Prueba unitaria del ciclo de ida y vuelta de la disponibilidad de
 * {@link modelo.Mensajero}.
 *
 * <p>Arnes dependiente solo de la biblioteca estandar (sin librerias externas),
 * siguiendo la convencion de las pruebas bajo {@code test/prueba/}: un
 * {@code main} con afirmaciones deterministas que aborta ante el primer fallo.
 * </p>
 *
 * <p>Verifica tres hechos sobre {@code setDisponible}/{@code isDisponible}
 * (Requisito 2.5) y el valor por defecto de {@code disponible} al construir
 * (Requisito 2.4):</p>
 * <ul>
 *   <li>un mensajero recien construido esta disponible ({@code true});</li>
 *   <li>{@code setDisponible(false)} hace que {@code isDisponible()} sea
 *   {@code false};</li>
 *   <li>{@code setDisponible(true)} restaura {@code isDisponible()} a
 *   {@code true}.</li>
 * </ul>
 */
// Feature: servientrega-logistica, Unit test (Requirement 2.5): Mensajero availability round-trip
public final class PruebaDisponibilidadMensajero {

    private PruebaDisponibilidadMensajero() {
        // Clase de prueba: no instanciable.
    }

    public static void main(String[] args) {
        Mensajero mensajero = new Mensajero(
                "1098765432",
                "Carlos Mendez",
                "3101234567",
                "carlos.mendez@servientrega.com",
                "KLO-452");

        // Valor por defecto al construir: disponible == true.
        afirmar(mensajero.isDisponible(),
                "Un mensajero recien construido debe estar disponible (true)");

        // Ida: false -> false.
        mensajero.setDisponible(false);
        afirmar(!mensajero.isDisponible(),
                "setDisponible(false) debe dejar isDisponible() en false");

        // Vuelta: true -> true.
        mensajero.setDisponible(true);
        afirmar(mensajero.isDisponible(),
                "setDisponible(true) debe dejar isDisponible() en true");

        // Idempotencia de cada ajuste (asignar el mismo valor no lo altera).
        mensajero.setDisponible(true);
        afirmar(mensajero.isDisponible(),
                "setDisponible(true) repetido debe mantener isDisponible() en true");
        mensajero.setDisponible(false);
        mensajero.setDisponible(false);
        afirmar(!mensajero.isDisponible(),
                "setDisponible(false) repetido debe mantener isDisponible() en false");

        System.out.println("OK: Unit test (Requirement 2.5) Mensajero availability round-trip");
    }

    /** Afirma una condicion; ante el fallo imprime el mensaje y aborta. */
    private static void afirmar(boolean condicion, String mensaje) {
        if (!condicion) {
            System.err.println("FALLO (Requisito 2.5): " + mensaje);
            throw new AssertionError("Prueba de disponibilidad fallo: " + mensaje);
        }
    }
}
