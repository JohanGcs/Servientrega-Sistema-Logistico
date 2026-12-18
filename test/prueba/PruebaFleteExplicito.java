package prueba;

import java.util.Random;

import modelo.Cliente;
import modelo.Destinatario;
import modelo.Guia;
import modelo.Paquete;

/**
 * Prueba basada en propiedades para la anulacion del flete calculado mediante
 * el constructor con {@code valorFlete} explicito de {@link modelo.Guia}.
 *
 * <p>Arnes generador-y-corredor dependiente solo de la biblioteca estandar
 * (sin librerias externas): usa {@link java.util.Random} con una semilla fija y
 * ejecuta al menos 100 iteraciones. Genera un {@link modelo.Paquete} aleatorio
 * (peso y valor declarado arbitrarios) junto con un valor de flete explicito
 * {@code f}, construye una {@link modelo.Guia} con el constructor que recibe
 * {@code valorFlete} y verifica que {@code getValorFlete()} sea exactamente
 * {@code f}, sin importar el peso ni el valor declarado del paquete
 * (Requirement 5.3).</p>
 */
// Feature: servientrega-logistica, Property 2: Explicit freight overrides calculation
public final class PruebaFleteExplicito {

    /** Semilla fija para reproducibilidad de la prueba basada en propiedades. */
    private static final long SEMILLA = 20240613L;

    /** Numero de iteraciones generadas (minimo 100 por el diseno). */
    private static final int ITERACIONES = 500;

    /** Cota superior (exclusiva) para el peso generado en kilogramos. */
    private static final double PESO_MAXIMO = 1000.0;

    /** Cota superior (exclusiva) para el valor declarado generado. */
    private static final double VALOR_DECLARADO_MAXIMO = 10_000_000.0;

    /** Cota (en valor absoluto) para el flete explicito generado. */
    private static final double FLETE_MAXIMO = 5_000_000.0;

    private PruebaFleteExplicito() {
        // Clase de prueba: no instanciable.
    }

    public static void main(String[] args) {
        Random aleatorio = new Random(SEMILLA);
        int iteracionesEjecutadas = 0;

        for (int i = 0; i < ITERACIONES; i++) {
            double pesoKg = generarPeso(aleatorio);
            double valorDeclarado = generarValorDeclarado(aleatorio);
            double fleteExplicito = generarFlete(aleatorio);

            Paquete paquete = new Paquete(
                    "PQ-" + i, pesoKg, 10.0, 20.0, 30.0, valorDeclarado, "muestra");
            Guia guia = construirGuia(i, paquete, fleteExplicito);

            // El flete explicito debe conservarse de forma exacta.
            afirmar(guia.getValorFlete() == fleteExplicito,
                    "getValorFlete() no coincide con el valor explicito",
                    pesoKg, valorDeclarado, fleteExplicito, guia.getValorFlete());

            // El flete explicito debe anular la formula: salvo coincidencia
            // numerica deliberada, no debe igualar al flete calculado.
            double fleteCalculado = guia.calcularFlete();
            afirmar(guia.getValorFlete() != fleteCalculado
                            || fleteExplicito == fleteCalculado,
                    "El valor explicito no anulo la formula de calculo",
                    pesoKg, valorDeclarado, fleteExplicito, guia.getValorFlete());

            iteracionesEjecutadas++;
        }

        // Casos limite deterministas adicionales (fuera de la generacion).
        comprobarCasoLimite(0.0, 0.0, 0.0);
        comprobarCasoLimite(0.0, 0.0, 12345.67);
        comprobarCasoLimite(999.0, 9_999_999.0, -1.0);
        comprobarCasoLimite(50.0, 1_000_000.0, Double.MAX_VALUE);

        System.out.println("OK: Property 2 (Explicit freight overrides calculation)");
        System.out.println("Semilla fija: " + SEMILLA);
        System.out.println("Iteraciones generadas: " + iteracionesEjecutadas);
    }

    /** Genera un peso aleatorio en {@code [0, PESO_MAXIMO)}. */
    private static double generarPeso(Random aleatorio) {
        return aleatorio.nextDouble() * PESO_MAXIMO;
    }

    /** Genera un valor declarado aleatorio en {@code [0, VALOR_DECLARADO_MAXIMO)}. */
    private static double generarValorDeclarado(Random aleatorio) {
        return aleatorio.nextDouble() * VALOR_DECLARADO_MAXIMO;
    }

    /**
     * Genera un flete explicito aleatorio en
     * {@code [-FLETE_MAXIMO, FLETE_MAXIMO)}, cubriendo valores negativos, cero
     * y positivos.
     */
    private static double generarFlete(Random aleatorio) {
        return (aleatorio.nextDouble() * 2.0 - 1.0) * FLETE_MAXIMO;
    }

    /** Construye una guia con el constructor que recibe el flete explicito. */
    private static Guia construirGuia(int indice, Paquete paquete, double fleteExplicito) {
        Cliente remitente = new Cliente(
                "CC-" + indice, "Remitente " + indice, "3000000000",
                "remitente" + indice + "@correo.com", "Calle 1 # 2-3");
        Destinatario destinatario = new Destinatario(
                "Receptor " + indice, "Carrera 4 # 5-6", "Centro", "Bogota", "3100000000");
        return new Guia(
                "GU-" + indice, "2024-06-13 10:00:00",
                remitente, destinatario, paquete, fleteExplicito);
    }

    private static void comprobarCasoLimite(double pesoKg, double valorDeclarado,
                                            double fleteExplicito) {
        Paquete paquete = new Paquete(
                "PQ-limite", pesoKg, 10.0, 20.0, 30.0, valorDeclarado, "muestra");
        Guia guia = construirGuia(-1, paquete, fleteExplicito);
        afirmar(guia.getValorFlete() == fleteExplicito,
                "Caso limite: getValorFlete() no coincide con el valor explicito",
                pesoKg, valorDeclarado, fleteExplicito, guia.getValorFlete());
    }

    /** Afirma una condicion; ante el fallo imprime el contraejemplo y aborta. */
    private static void afirmar(boolean condicion, String mensaje,
                                double pesoKg, double valorDeclarado,
                                double fleteExplicito, double obtenido) {
        if (!condicion) {
            System.err.println("FALLO Property 2: " + mensaje);
            System.err.println("  pesoKg         = " + pesoKg);
            System.err.println("  valorDeclarado = " + valorDeclarado);
            System.err.println("  fleteExplicito = " + fleteExplicito);
            System.err.println("  obtenido       = " + obtenido);
            System.err.println("  Semilla fija: " + SEMILLA);
            throw new AssertionError("Property 2 fallo: " + mensaje
                    + " | pesoKg=" + pesoKg + " valorDeclarado=" + valorDeclarado
                    + " fleteExplicito=" + fleteExplicito + " obtenido=" + obtenido);
        }
    }
}
