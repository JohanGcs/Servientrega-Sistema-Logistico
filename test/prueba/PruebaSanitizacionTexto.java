package prueba;

import java.util.Random;

import util.UtilTexto;

/**
 * Prueba basada en propiedades para el saneamiento de texto de
 * {@link util.UtilTexto}.
 *
 * <p>Arnes generador-y-corredor dependiente solo de la biblioteca estandar
 * (sin librerias externas): usa {@link java.util.Random} con una semilla fija y
 * ejecuta al menos 100 iteraciones. Genera cadenas aleatorias que incluyen los
 * caracteres especiales {@code |}, {@code ;}, {@code ^}, CR ({@code \r}) y LF
 * ({@code \n}) mezclados con caracteres ordinarios.</p>
 *
 * <p>Verifica que la salida de persistencia no contenga {@code |}, y que la
 * salida de novedad ademas no contenga {@code ;}, {@code ^}, CR ni LF.</p>
 */
// Feature: servientrega-logistica, Property 10: Text sanitization removes delimiters
public final class PruebaSanitizacionTexto {

    /** Semilla fija para reproducibilidad de la prueba basada en propiedades. */
    private static final long SEMILLA = 20240610L;

    /** Numero de iteraciones generadas (minimo 100 por el diseno). */
    private static final int ITERACIONES = 500;

    /**
     * Conjunto de caracteres candidatos para la generacion: incluye los
     * delimitadores prohibidos y una muestra de caracteres ordinarios.
     */
    private static final char[] ALFABETO = {
            '|', ';', '^', '\r', '\n',
            'a', 'b', 'c', 'A', 'B', 'C',
            '0', '1', '9', ' ', '-', '.', ',',
            'n', 'o', 'e', 's', 't', 'r', 'i',
            '\t', '/', '#', '@', ':'
    };

    private PruebaSanitizacionTexto() {
        // Clase de prueba: no instanciable.
    }

    public static void main(String[] args) {
        Random aleatorio = new Random(SEMILLA);
        int iteracionesEjecutadas = 0;

        for (int i = 0; i < ITERACIONES; i++) {
            String entrada = generarCadena(aleatorio);

            // Variante de persistencia: no debe contener el Separador '|'.
            String persistencia = UtilTexto.sanitizar(entrada);
            afirmar(persistencia != null,
                    "La salida de persistencia no debe ser null para una entrada no null",
                    entrada);
            afirmar(persistencia.indexOf('|') < 0,
                    "La salida de persistencia contiene el Separador '|'",
                    entrada);

            // Variante de novedad: ademas no debe contener ';', '^', CR ni LF.
            String novedad = UtilTexto.sanitizarNovedad(entrada);
            afirmar(novedad != null,
                    "La salida de novedad no debe ser null para una entrada no null",
                    entrada);
            afirmar(novedad.indexOf('|') < 0,
                    "La salida de novedad contiene el Separador '|'",
                    entrada);
            afirmar(novedad.indexOf(';') < 0,
                    "La salida de novedad contiene ';'",
                    entrada);
            afirmar(novedad.indexOf('^') < 0,
                    "La salida de novedad contiene '^'",
                    entrada);
            afirmar(novedad.indexOf('\r') < 0,
                    "La salida de novedad contiene CR",
                    entrada);
            afirmar(novedad.indexOf('\n') < 0,
                    "La salida de novedad contiene LF",
                    entrada);

            // Invariante estructural: el saneamiento solo reemplaza caracteres,
            // nunca cambia la longitud de la cadena.
            afirmar(persistencia.length() == entrada.length(),
                    "El saneamiento de persistencia cambio la longitud",
                    entrada);
            afirmar(novedad.length() == entrada.length(),
                    "El saneamiento de novedad cambio la longitud",
                    entrada);

            iteracionesEjecutadas++;
        }

        // Casos limite deterministas adicionales (fuera de la generacion).
        comprobarNull();
        comprobarVacio();

        System.out.println("OK: Property 10 (Text sanitization removes delimiters)");
        System.out.println("Semilla fija: " + SEMILLA);
        System.out.println("Iteraciones generadas: " + iteracionesEjecutadas);
    }

    /** Genera una cadena aleatoria de longitud 0..39 a partir del alfabeto. */
    private static String generarCadena(Random aleatorio) {
        int longitud = aleatorio.nextInt(40);
        StringBuilder sb = new StringBuilder(longitud);
        for (int i = 0; i < longitud; i++) {
            sb.append(ALFABETO[aleatorio.nextInt(ALFABETO.length)]);
        }
        return sb.toString();
    }

    private static void comprobarNull() {
        afirmar(UtilTexto.sanitizar(null) == null,
                "sanitizar(null) debe devolver null", "<null>");
        afirmar(UtilTexto.sanitizarNovedad(null) == null,
                "sanitizarNovedad(null) debe devolver null", "<null>");
    }

    private static void comprobarVacio() {
        afirmar("".equals(UtilTexto.sanitizar("")),
                "sanitizar(\"\") debe devolver \"\"", "<vacio>");
        afirmar("".equals(UtilTexto.sanitizarNovedad("")),
                "sanitizarNovedad(\"\") debe devolver \"\"", "<vacio>");
    }

    /** Afirma una condicion; ante el fallo imprime el contraejemplo y aborta. */
    private static void afirmar(boolean condicion, String mensaje, String contraejemplo) {
        if (!condicion) {
            System.err.println("FALLO Property 10: " + mensaje);
            System.err.println("  Contraejemplo (entrada escapada): "
                    + escapar(contraejemplo));
            System.err.println("  Semilla fija: " + SEMILLA);
            throw new AssertionError("Property 10 fallo: " + mensaje
                    + " | entrada=" + escapar(contraejemplo));
        }
    }

    /** Escapa caracteres de control para que el contraejemplo sea legible. */
    private static String escapar(String s) {
        if (s == null) {
            return "<null>";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '\r' -> sb.append("\\r");
                case '\n' -> sb.append("\\n");
                case '\t' -> sb.append("\\t");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }
}
