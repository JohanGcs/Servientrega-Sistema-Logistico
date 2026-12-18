package prueba;

import java.util.Random;

import modelo.Cliente;
import modelo.Destinatario;
import modelo.Guia;
import modelo.Paquete;

/**
 * Prueba basada en propiedades para el calculo del flete de {@link modelo.Guia}.
 *
 * <p>Arnes generador-y-corredor dependiente solo de la biblioteca estandar
 * (sin librerias externas): usa {@link java.util.Random} con una semilla fija y
 * ejecuta al menos 100 iteraciones. Genera paquetes con {@code pesoKg >= 0} y
 * {@code valorDeclarado >= 0}, construye una {@link Guia} con el constructor SIN
 * flete explicito (de modo que {@code calcularFlete()} se ejecute) y verifica
 * que {@code valorFlete} coincida con la formula
 * {@code 8500.0 + 1200.0 * pesoKg + 0.01 * valorDeclarado} dentro de una
 * tolerancia de punto flotante.</p>
 */
// Feature: servientrega-logistica, Property 1: Freight calculation formula
public final class PruebaCalculoFlete {

    /** Semilla fija para reproducibilidad de la prueba basada en propiedades. */
    private static final long SEMILLA = 20240610L;

    /** Numero de iteraciones generadas (minimo 100 por el diseno). */
    private static final int ITERACIONES = 500;

    /**
     * Tolerancia relativa/absoluta para la comparacion de punto flotante. El
     * flete puede alcanzar magnitudes grandes (peso y valor declarado altos),
     * por lo que la tolerancia escala con la magnitud del valor esperado.
     */
    private static final double TOLERANCIA = 1e-6;

    private PruebaCalculoFlete() {
        // Clase de prueba: no instanciable.
    }

    public static void main(String[] args) {
        Random aleatorio = new Random(SEMILLA);
        int iteracionesEjecutadas = 0;

        for (int i = 0; i < ITERACIONES; i++) {
            double pesoKg = generarNoNegativo(aleatorio);
            double valorDeclarado = generarNoNegativo(aleatorio);

            Paquete paquete = new Paquete(
                    "P-" + i, pesoKg, 10.0, 10.0, 10.0, valorDeclarado, "desc");
            Cliente remitente = new Cliente(
                    "123", "Remitente", "600", "r@x.co", "Dir Fact");
            Destinatario destinatario = new Destinatario(
                    "Receptor", "Calle 1", "Centro", "Cali", "700");

            // Constructor SIN valorFlete explicito -> ejecuta calcularFlete().
            Guia guia = new Guia("G-" + i, "2024-06-10 10:00:00",
                    remitente, destinatario, paquete);

            double esperado = 8500.0 + 1200.0 * pesoKg + 0.01 * valorDeclarado;
            double obtenido = guia.getValorFlete();
            double tolerancia = TOLERANCIA * Math.max(1.0, Math.abs(esperado));

            afirmar(Math.abs(obtenido - esperado) <= tolerancia,
                    "valorFlete no coincide con la formula del flete",
                    pesoKg, valorDeclarado, esperado, obtenido);

            iteracionesEjecutadas++;
        }

        // Casos limite deterministas adicionales (fuera de la generacion).
        comprobarCero();

        System.out.println("OK: Property 1 (Freight calculation formula)");
        System.out.println("Semilla fija: " + SEMILLA);
        System.out.println("Iteraciones generadas: " + iteracionesEjecutadas);
    }

    /**
     * Genera un valor {@code double} no negativo. Mezcla valores pequenos,
     * cero exacto y valores grandes para ejercitar el rango de entrada.
     */
    private static double generarNoNegativo(Random aleatorio) {
        int clase = aleatorio.nextInt(10);
        if (clase == 0) {
            return 0.0;
        }
        if (clase == 1) {
            // Enteros pequenos.
            return aleatorio.nextInt(100);
        }
        if (clase <= 6) {
            // Valores fraccionarios moderados (0..1000).
            return aleatorio.nextDouble() * 1000.0;
        }
        // Valores grandes, p. ej. valores declarados elevados (0..5_000_000).
        return aleatorio.nextDouble() * 5_000_000.0;
    }

    private static void comprobarCero() {
        Paquete paquete = new Paquete("P-0", 0.0, 1.0, 1.0, 1.0, 0.0, "desc");
        Cliente remitente = new Cliente("1", "R", "6", "r@x.co", "D");
        Destinatario destinatario = new Destinatario("N", "C", "B", "Cali", "7");
        Guia guia = new Guia("G-0", "2024-06-10 10:00:00",
                remitente, destinatario, paquete);
        afirmar(Math.abs(guia.getValorFlete() - 8500.0) <= TOLERANCIA,
                "valorFlete base (peso=0, valor=0) debe ser 8500.0",
                0.0, 0.0, 8500.0, guia.getValorFlete());
    }

    /** Afirma una condicion; ante el fallo imprime el contraejemplo y aborta. */
    private static void afirmar(boolean condicion, String mensaje,
                                double pesoKg, double valorDeclarado,
                                double esperado, double obtenido) {
        if (!condicion) {
            System.err.println("FALLO Property 1: " + mensaje);
            System.err.println("  Contraejemplo: pesoKg=" + pesoKg
                    + ", valorDeclarado=" + valorDeclarado
                    + ", esperado=" + esperado
                    + ", obtenido=" + obtenido);
            System.err.println("  Semilla fija: " + SEMILLA);
            throw new AssertionError("Property 1 fallo: " + mensaje
                    + " | pesoKg=" + pesoKg
                    + ", valorDeclarado=" + valorDeclarado
                    + ", esperado=" + esperado
                    + ", obtenido=" + obtenido);
        }
    }
}
