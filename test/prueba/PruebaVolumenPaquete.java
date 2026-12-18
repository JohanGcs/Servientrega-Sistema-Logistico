package prueba;

import java.util.Random;

import modelo.Paquete;

/**
 * Prueba basada en propiedades para el calculo de volumen de
 * {@link modelo.Paquete#calcularVolumen()}.
 *
 * <p>Arnes generador-y-corredor dependiente solo de la biblioteca estandar
 * (sin librerias externas): usa {@link java.util.Random} con una semilla fija y
 * ejecuta al menos 100 iteraciones. Genera dimensiones aleatorias (incluyendo
 * cero) y verifica que {@code calcularVolumen()} sea igual al producto
 * {@code altoCm * anchoCm * largoCm} dentro de una tolerancia de punto
 * flotante.</p>
 */
// Feature: servientrega-logistica, Property 3: Package volume
public final class PruebaVolumenPaquete {

    /** Semilla fija para reproducibilidad de la prueba basada en propiedades. */
    private static final long SEMILLA = 20240612L;

    /** Numero de iteraciones generadas (minimo 100 por el diseno). */
    private static final int ITERACIONES = 500;

    /** Cota superior (exclusiva) para cada dimension generada en centimetros. */
    private static final double DIMENSION_MAXIMA = 500.0;

    /** Tolerancia absoluta o relativa para la comparacion de punto flotante. */
    private static final double TOLERANCIA = 1e-6;

    private PruebaVolumenPaquete() {
        // Clase de prueba: no instanciable.
    }

    public static void main(String[] args) {
        Random aleatorio = new Random(SEMILLA);
        int iteracionesEjecutadas = 0;

        for (int i = 0; i < ITERACIONES; i++) {
            double alto = generarDimension(aleatorio);
            double ancho = generarDimension(aleatorio);
            double largo = generarDimension(aleatorio);

            Paquete paquete = new Paquete(
                    "PQ-" + i, 1.0, alto, ancho, largo, 0.0, "muestra");

            double esperado = alto * ancho * largo;
            double obtenido = paquete.calcularVolumen();

            afirmar(aproximadamenteIguales(esperado, obtenido),
                    "calcularVolumen() no coincide con alto*ancho*largo",
                    alto, ancho, largo, esperado, obtenido);

            iteracionesEjecutadas++;
        }

        // Casos limite deterministas adicionales (fuera de la generacion).
        comprobarCasoLimite(0.0, 0.0, 0.0);
        comprobarCasoLimite(0.0, 10.0, 25.0);
        comprobarCasoLimite(10.0, 0.0, 25.0);
        comprobarCasoLimite(10.0, 25.0, 0.0);
        comprobarCasoLimite(1.0, 1.0, 1.0);

        System.out.println("OK: Property 3 (Package volume)");
        System.out.println("Semilla fija: " + SEMILLA);
        System.out.println("Iteraciones generadas: " + iteracionesEjecutadas);
    }

    /**
     * Genera una dimension aleatoria en {@code [0, DIMENSION_MAXIMA)}. Fuerza el
     * valor cero aproximadamente en uno de cada diez casos para cubrir el limite
     * requerido por la propiedad.
     */
    private static double generarDimension(Random aleatorio) {
        if (aleatorio.nextInt(10) == 0) {
            return 0.0;
        }
        return aleatorio.nextDouble() * DIMENSION_MAXIMA;
    }

    /** Compara dos dobles con tolerancia absoluta y relativa. */
    private static boolean aproximadamenteIguales(double esperado, double obtenido) {
        double diferencia = Math.abs(esperado - obtenido);
        if (diferencia <= TOLERANCIA) {
            return true;
        }
        double escala = Math.max(Math.abs(esperado), Math.abs(obtenido));
        return diferencia <= TOLERANCIA * escala;
    }

    private static void comprobarCasoLimite(double alto, double ancho, double largo) {
        Paquete paquete = new Paquete(
                "PQ-limite", 1.0, alto, ancho, largo, 0.0, "muestra");
        double esperado = alto * ancho * largo;
        double obtenido = paquete.calcularVolumen();
        afirmar(aproximadamenteIguales(esperado, obtenido),
                "Caso limite: calcularVolumen() no coincide con alto*ancho*largo",
                alto, ancho, largo, esperado, obtenido);
    }

    /** Afirma una condicion; ante el fallo imprime el contraejemplo y aborta. */
    private static void afirmar(boolean condicion, String mensaje,
                                double alto, double ancho, double largo,
                                double esperado, double obtenido) {
        if (!condicion) {
            System.err.println("FALLO Property 3: " + mensaje);
            System.err.println("  alto     = " + alto);
            System.err.println("  ancho    = " + ancho);
            System.err.println("  largo    = " + largo);
            System.err.println("  esperado = " + esperado);
            System.err.println("  obtenido = " + obtenido);
            System.err.println("  Semilla fija: " + SEMILLA);
            throw new AssertionError("Property 3 fallo: " + mensaje
                    + " | alto=" + alto + " ancho=" + ancho + " largo=" + largo
                    + " esperado=" + esperado + " obtenido=" + obtenido);
        }
    }
}
