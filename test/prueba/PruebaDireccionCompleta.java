package prueba;

import java.util.Random;

import modelo.Destinatario;

/**
 * Prueba basada en propiedades para la composicion de la direccion completa de
 * {@link modelo.Destinatario#getDireccionCompleta()}.
 *
 * <p>Arnes generador-y-corredor dependiente solo de la biblioteca estandar
 * (sin librerias externas): usa {@link java.util.Random} con una semilla fija y
 * ejecuta al menos 100 iteraciones. Genera valores aleatorios de
 * {@code direccion}, {@code barrio} y {@code ciudad}, construye un
 * {@link Destinatario} y verifica que cada uno de los tres componentes aparezca
 * como subcadena del resultado de {@code getDireccionCompleta()}.</p>
 */
// Feature: servientrega-logistica, Property 4: Complete address composition
public final class PruebaDireccionCompleta {

    /** Semilla fija para reproducibilidad de la prueba basada en propiedades. */
    private static final long SEMILLA = 20240614L;

    /** Numero de iteraciones generadas (minimo 100 por el diseno). */
    private static final int ITERACIONES = 500;

    /**
     * Conjunto de caracteres candidatos para la generacion. Incluye letras,
     * digitos, espacios y signos de puntuacion comunes en direcciones, asi como
     * la coma y el espacio que forman parte del separador interno, para ejercer
     * los casos en que los componentes contienen el separador.
     */
    private static final char[] ALFABETO = {
            'a', 'b', 'c', 'd', 'e', 'f', 'g', 'n', 'o', 's', 't', 'r', 'i',
            'A', 'B', 'C', 'D', 'E', 'F', 'G',
            '0', '1', '2', '3', '7', '8', '9',
            ' ', '-', '.', ',', '#', '/', 'N', '\u00b0'
    };

    private PruebaDireccionCompleta() {
        // Clase de prueba: no instanciable.
    }

    public static void main(String[] args) {
        Random aleatorio = new Random(SEMILLA);
        int iteracionesEjecutadas = 0;

        for (int i = 0; i < ITERACIONES; i++) {
            String direccion = generarCadena(aleatorio);
            String barrio = generarCadena(aleatorio);
            String ciudad = generarCadena(aleatorio);

            Destinatario destinatario = new Destinatario(
                    "Receptor", direccion, barrio, ciudad, "3000000000");
            String completa = destinatario.getDireccionCompleta();

            afirmar(completa != null,
                    "getDireccionCompleta() no debe devolver null",
                    direccion, barrio, ciudad);
            afirmar(completa.contains(direccion),
                    "La direccion completa no contiene 'direccion' como subcadena",
                    direccion, barrio, ciudad);
            afirmar(completa.contains(barrio),
                    "La direccion completa no contiene 'barrio' como subcadena",
                    direccion, barrio, ciudad);
            afirmar(completa.contains(ciudad),
                    "La direccion completa no contiene 'ciudad' como subcadena",
                    direccion, barrio, ciudad);

            iteracionesEjecutadas++;
        }

        // Casos limite deterministas adicionales (fuera de la generacion).
        comprobarVacios();

        System.out.println("OK: Property 4 (Complete address composition)");
        System.out.println("Semilla fija: " + SEMILLA);
        System.out.println("Iteraciones generadas: " + iteracionesEjecutadas);
    }

    /** Genera una cadena aleatoria de longitud 0..24 a partir del alfabeto. */
    private static String generarCadena(Random aleatorio) {
        int longitud = aleatorio.nextInt(25);
        StringBuilder sb = new StringBuilder(longitud);
        for (int i = 0; i < longitud; i++) {
            sb.append(ALFABETO[aleatorio.nextInt(ALFABETO.length)]);
        }
        return sb.toString();
    }

    /** Caso limite: todos los componentes vacios siguen siendo subcadenas. */
    private static void comprobarVacios() {
        Destinatario destinatario = new Destinatario("R", "", "", "", "T");
        String completa = destinatario.getDireccionCompleta();
        afirmar(completa.contains(""),
                "La cadena vacia siempre es subcadena", "", "", "");
    }

    /** Afirma una condicion; ante el fallo imprime el contraejemplo y aborta. */
    private static void afirmar(boolean condicion, String mensaje,
                                String direccion, String barrio, String ciudad) {
        if (!condicion) {
            System.err.println("FALLO Property 4: " + mensaje);
            System.err.println("  direccion=\"" + direccion + "\"");
            System.err.println("  barrio=\"" + barrio + "\"");
            System.err.println("  ciudad=\"" + ciudad + "\"");
            System.err.println("  Semilla fija: " + SEMILLA);
            throw new AssertionError("Property 4 fallo: " + mensaje
                    + " | direccion=\"" + direccion + "\""
                    + " barrio=\"" + barrio + "\""
                    + " ciudad=\"" + ciudad + "\"");
        }
    }
}
