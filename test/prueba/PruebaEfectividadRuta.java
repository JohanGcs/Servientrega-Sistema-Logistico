package prueba;

import java.util.Random;

import modelo.Cliente;
import modelo.Destinatario;
import modelo.EstadoGuia;
import modelo.Guia;
import modelo.Mensajero;
import modelo.Paquete;
import modelo.RutaReparto;

/**
 * Prueba basada en propiedades para la efectividad de una
 * {@link modelo.RutaReparto} calculada por
 * {@link modelo.RutaReparto#calcularPorcentajeEfectividad()}.
 *
 * <p>Arnes generador-y-corredor dependiente solo de la biblioteca estandar
 * (sin librerias externas): usa {@link java.util.Random} con una semilla fija y
 * ejecuta al menos 100 iteraciones. Genera rutas con listas de guias de tamano
 * variable (incluyendo la ruta vacia) y estados mezclados tomados de
 * {@link modelo.EstadoGuia}.</p>
 *
 * <p>Verifica que la ruta vacia devuelva exactamente {@code 0.0} (Requisito
 * 7.6); que en caso contrario el resultado sea {@code 100 * entregadas / total}
 * dentro de una tolerancia de punto flotante (Requisito 7.5); y que en todos
 * los casos el resultado quede dentro del intervalo cerrado {@code [0, 100]}.</p>
 */
// Feature: servientrega-logistica, Property 9: Route effectiveness
public final class PruebaEfectividadRuta {

    /** Semilla fija para reproducibilidad de la prueba basada en propiedades. */
    private static final long SEMILLA = 20240611L;

    /** Numero de iteraciones generadas (minimo 100 por el diseno). */
    private static final int ITERACIONES = 500;

    /** Tolerancia de punto flotante para las comparaciones de porcentaje. */
    private static final double TOLERANCIA = 1e-9;

    /** Tamano maximo (exclusivo) de la lista de guias generada. */
    private static final int MAX_GUIAS = 12;

    /** Valores posibles del estado de una guia generada. */
    private static final EstadoGuia[] ESTADOS = EstadoGuia.values();

    private PruebaEfectividadRuta() {
        // Clase de prueba: no instanciable.
    }

    public static void main(String[] args) {
        Random aleatorio = new Random(SEMILLA);
        int iteracionesEjecutadas = 0;

        for (int i = 0; i < ITERACIONES; i++) {
            // Tamano 0..MAX_GUIAS-1: incluye la ruta vacia como caso generado.
            int total = aleatorio.nextInt(MAX_GUIAS);
            RutaReparto ruta = nuevaRuta(i);

            int entregadas = 0;
            for (int g = 0; g < total; g++) {
                EstadoGuia estado = ESTADOS[aleatorio.nextInt(ESTADOS.length)];
                if (estado == EstadoGuia.ENTREGADO) {
                    entregadas++;
                }
                ruta.agregarGuia(nuevaGuia(i, g, estado));
            }

            double resultado = ruta.calcularPorcentajeEfectividad();
            String contraejemplo = "total=" + total + ", entregadas=" + entregadas
                    + ", resultado=" + resultado;

            if (total == 0) {
                // Requisito 7.6: la ruta vacia devuelve exactamente 0.0.
                afirmar(resultado == 0.0,
                        "La ruta vacia debe devolver 0.0", contraejemplo);
            } else {
                // Requisito 7.5: 100 * entregadas / total (con tolerancia).
                double esperado = 100.0 * entregadas / total;
                afirmar(Math.abs(resultado - esperado) <= TOLERANCIA,
                        "El porcentaje no coincide con 100 * entregadas / total",
                        contraejemplo + ", esperado=" + esperado);
            }

            // Invariante global: el resultado siempre esta en [0, 100].
            afirmar(resultado >= 0.0 - TOLERANCIA && resultado <= 100.0 + TOLERANCIA,
                    "El resultado quedo fuera del intervalo [0, 100]", contraejemplo);

            iteracionesEjecutadas++;
        }

        // Casos limite deterministas adicionales (fuera de la generacion).
        comprobarRutaVacia();
        comprobarTodasEntregadas();
        comprobarNingunaEntregada();

        System.out.println("OK: Property 9 (Route effectiveness)");
        System.out.println("Semilla fija: " + SEMILLA);
        System.out.println("Iteraciones generadas: " + iteracionesEjecutadas);
    }

    /** Construye una ruta abierta con un mensajero de relleno. */
    private static RutaReparto nuevaRuta(int indice) {
        Mensajero mensajero = new Mensajero(
                "CC-" + indice, "Mensajero " + indice,
                "3000000000", "mensajero" + indice + "@correo.co", "ABC-" + indice);
        return new RutaReparto("R-" + indice, "2024-06-11", "Zona " + indice, mensajero);
    }

    /** Construye una guia de relleno y le fija el estado indicado. */
    private static Guia nuevaGuia(int iteracion, int orden, EstadoGuia estado) {
        Cliente remitente = new Cliente(
                "CC-rem-" + iteracion + "-" + orden, "Remitente " + orden,
                "3011111111", "rem" + orden + "@correo.co", "Calle 1 # 2-3");
        Destinatario destinatario = new Destinatario(
                "Receptor " + orden, "Carrera 4 # 5-6", "Centro", "Bogota", "3022222222");
        Paquete paquete = new Paquete(
                "PK-" + iteracion + "-" + orden, 1.0, 10.0, 10.0, 10.0, 50000.0, "Caja");
        Guia guia = new Guia(
                "G-" + iteracion + "-" + orden, "2024-06-11", remitente, destinatario, paquete);
        guia.setEstadoActual(estado);
        return guia;
    }

    private static void comprobarRutaVacia() {
        RutaReparto ruta = nuevaRuta(9001);
        afirmar(ruta.calcularPorcentajeEfectividad() == 0.0,
                "La ruta vacia determinista debe devolver 0.0", "ruta sin guias");
    }

    private static void comprobarTodasEntregadas() {
        RutaReparto ruta = nuevaRuta(9002);
        for (int g = 0; g < 4; g++) {
            ruta.agregarGuia(nuevaGuia(9002, g, EstadoGuia.ENTREGADO));
        }
        double resultado = ruta.calcularPorcentajeEfectividad();
        afirmar(Math.abs(resultado - 100.0) <= TOLERANCIA,
                "Todas entregadas debe devolver 100.0", "resultado=" + resultado);
    }

    private static void comprobarNingunaEntregada() {
        RutaReparto ruta = nuevaRuta(9003);
        ruta.agregarGuia(nuevaGuia(9003, 0, EstadoGuia.EN_BODEGA));
        ruta.agregarGuia(nuevaGuia(9003, 1, EstadoGuia.EN_REPARTO));
        ruta.agregarGuia(nuevaGuia(9003, 2, EstadoGuia.REPROGRAMADO));
        double resultado = ruta.calcularPorcentajeEfectividad();
        afirmar(Math.abs(resultado - 0.0) <= TOLERANCIA,
                "Ninguna entregada debe devolver 0.0", "resultado=" + resultado);
    }

    /** Afirma una condicion; ante el fallo imprime el contraejemplo y aborta. */
    private static void afirmar(boolean condicion, String mensaje, String contraejemplo) {
        if (!condicion) {
            System.err.println("FALLO Property 9: " + mensaje);
            System.err.println("  Contraejemplo: " + contraejemplo);
            System.err.println("  Semilla fija: " + SEMILLA);
            throw new AssertionError("Property 9 fallo: " + mensaje
                    + " | " + contraejemplo);
        }
    }
}
