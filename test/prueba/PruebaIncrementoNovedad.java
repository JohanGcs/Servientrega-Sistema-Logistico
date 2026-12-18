package prueba;

import java.util.List;
import java.util.Random;

import modelo.Cliente;
import modelo.Destinatario;
import modelo.Guia;
import modelo.MotivoNovedad;
import modelo.Novedad;
import modelo.Paquete;

/**
 * Prueba basada en propiedades para el registro de novedades de
 * {@link modelo.Guia#registrarNovedad(MotivoNovedad, String)}.
 *
 * <p>Arnes generador-y-corredor dependiente solo de la biblioteca estandar
 * (sin librerias externas): usa {@link java.util.Random} con una semilla fija y
 * ejecuta al menos 100 iteraciones. En cada iteracion construye una
 * {@link Guia} nueva, captura {@code getContadorIntentos()} y
 * {@code getHistorialNovedades().size()} previos, realiza una unica llamada a
 * {@code registrarNovedad(motivo, observaciones)} con un motivo y unas
 * observaciones aleatorias, y verifica los deltas de exactamente uno.</p>
 *
 * <p>Verifica que una sola llamada incremente {@code contadorIntentos} en
 * exactamente 1, incremente el tamano de {@code historialNovedades} en
 * exactamente 1, y que la {@link Novedad} anadida lleve el motivo dado
 * ({@code getMotivo()}).</p>
 */
// Feature: servientrega-logistica, Property 6: Novelty increments attempts and appends history
public final class PruebaIncrementoNovedad {

    /** Semilla fija para reproducibilidad de la prueba basada en propiedades. */
    private static final long SEMILLA = 20240616L;

    /** Numero de iteraciones generadas (minimo 100 por el diseno). */
    private static final int ITERACIONES = 500;

    /** Valores posibles de {@link MotivoNovedad} para la generacion. */
    private static final MotivoNovedad[] MOTIVOS = MotivoNovedad.values();

    /**
     * Conjunto de caracteres candidatos para generar las observaciones,
     * incluyendo delimitadores que el saneamiento de novedad debe retirar.
     */
    private static final char[] ALFABETO = {
            '|', ';', '^', '\r', '\n',
            'a', 'b', 'c', 'A', 'B', 'C',
            '0', '1', '9', ' ', '-', '.', ',',
            'n', 'o', 'e', 's', 't', 'r', 'i'
    };

    private PruebaIncrementoNovedad() {
        // Clase de prueba: no instanciable.
    }

    public static void main(String[] args) {
        Random aleatorio = new Random(SEMILLA);
        int iteracionesEjecutadas = 0;

        for (int i = 0; i < ITERACIONES; i++) {
            MotivoNovedad motivo = MOTIVOS[aleatorio.nextInt(MOTIVOS.length)];
            String observaciones = generarCadena(aleatorio);

            Guia guia = construirGuia(aleatorio);

            int intentosPrevios = guia.getContadorIntentos();
            int tamanioPrevio = guia.getHistorialNovedades().size();

            guia.registrarNovedad(motivo, observaciones);

            int intentosDespues = guia.getContadorIntentos();
            List<Novedad> historial = guia.getHistorialNovedades();
            int tamanioDespues = historial.size();

            afirmar(intentosDespues == intentosPrevios + 1,
                    "contadorIntentos no aumento en exactamente 1 (previo="
                            + intentosPrevios + ", despues=" + intentosDespues + ")",
                    motivo, observaciones);
            afirmar(tamanioDespues == tamanioPrevio + 1,
                    "el tamano del historial no aumento en exactamente 1 (previo="
                            + tamanioPrevio + ", despues=" + tamanioDespues + ")",
                    motivo, observaciones);
            afirmar(!historial.isEmpty(),
                    "el historial quedo vacio tras registrar una novedad",
                    motivo, observaciones);

            Novedad anadida = historial.get(historial.size() - 1);
            afirmar(anadida != null,
                    "la novedad anadida no debe ser null",
                    motivo, observaciones);
            afirmar(anadida.getMotivo() == motivo,
                    "la novedad anadida no lleva el motivo dado (esperado="
                            + motivo + ", obtenido=" + anadida.getMotivo() + ")",
                    motivo, observaciones);

            iteracionesEjecutadas++;
        }

        System.out.println("OK: Property 6 (Novelty increments attempts and appends history)");
        System.out.println("Semilla fija: " + SEMILLA);
        System.out.println("Iteraciones generadas: " + iteracionesEjecutadas);
    }

    /**
     * Construye una {@link Guia} recien creada (contador de intentos en 0 e
     * historial vacio) con un paquete de dimensiones y valores aleatorios no
     * negativos, de modo que el flete calculado no influya en la propiedad.
     */
    private static Guia construirGuia(Random aleatorio) {
        Cliente remitente = new Cliente(
                "C-1", "Remitente", "3000000000", "remitente@correo.co", "Calle 1");
        Destinatario destinatario = new Destinatario(
                "Receptor", "Carrera 2", "Centro", "Bogota", "3111111111");
        Paquete paquete = new Paquete(
                "P-1",
                aleatorio.nextDouble() * 50.0,
                aleatorio.nextDouble() * 100.0,
                aleatorio.nextDouble() * 100.0,
                aleatorio.nextDouble() * 100.0,
                aleatorio.nextDouble() * 1_000_000.0,
                "Descripcion");
        return new Guia("G-1", "2024-01-01 00:00:00", remitente, destinatario, paquete);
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

    /** Afirma una condicion; ante el fallo imprime el contraejemplo y aborta. */
    private static void afirmar(boolean condicion, String mensaje,
                                MotivoNovedad motivo, String observaciones) {
        if (!condicion) {
            System.err.println("FALLO Property 6: " + mensaje);
            System.err.println("  motivo=" + motivo);
            System.err.println("  observaciones (escapadas)=\""
                    + escapar(observaciones) + "\"");
            System.err.println("  Semilla fija: " + SEMILLA);
            throw new AssertionError("Property 6 fallo: " + mensaje
                    + " | motivo=" + motivo
                    + " observaciones=\"" + escapar(observaciones) + "\"");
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
