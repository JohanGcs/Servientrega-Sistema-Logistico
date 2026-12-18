package prueba;

import java.util.Random;

import modelo.Cliente;
import modelo.Destinatario;
import modelo.EstadoGuia;
import modelo.Guia;
import modelo.Paquete;

/**
 * Prueba basada en propiedades para el marcado de entrega de
 * {@link modelo.Guia#marcarEntregado(String, String)}.
 *
 * <p>Arnes generador-y-corredor dependiente solo de la biblioteca estandar
 * (sin librerias externas): usa {@link java.util.Random} con una semilla fija y
 * ejecuta al menos 100 iteraciones. Genera nombres y documentos de receptor
 * aleatorios, invoca {@code marcarEntregado} y verifica la postcondicion.</p>
 *
 * <p>Verifica que tras la llamada {@code estadoActual == ENTREGADO} y que los
 * campos de receptor almacenados ({@code getReceptorNombre} /
 * {@code getReceptorDocumento}) sean exactamente iguales a las entradas
 * (Requirement 5.4).</p>
 */
// Feature: servientrega-logistica, Property 5: Delivery marking
public final class PruebaMarcadoEntrega {

    /** Semilla fija para reproducibilidad de la prueba basada en propiedades. */
    private static final long SEMILLA = 20240610L;

    /** Numero de iteraciones generadas (minimo 100 por el diseno). */
    private static final int ITERACIONES = 500;

    /**
     * Conjunto de caracteres candidatos para generar nombres y documentos:
     * incluye letras, digitos, espacios y signos habituales.
     */
    private static final char[] ALFABETO = {
            'a', 'b', 'c', 'd', 'e', 'A', 'B', 'C', 'D', 'E',
            'n', 'o', 's', 't', 'r', 'i', 'l', 'm', 'z',
            '0', '1', '2', '3', '4', '5', '6', '7', '8', '9',
            ' ', '-', '.', 'ñ', 'á', 'é'
    };

    private PruebaMarcadoEntrega() {
        // Clase de prueba: no instanciable.
    }

    public static void main(String[] args) {
        Random aleatorio = new Random(SEMILLA);
        int iteracionesEjecutadas = 0;

        for (int i = 0; i < ITERACIONES; i++) {
            String nombreReceptor = generarCadena(aleatorio);
            String documentoReceptor = generarCadena(aleatorio);

            Guia guia = construirGuia();

            // Precondicion: una guia recien creada no esta ENTREGADO.
            afirmar(guia.getEstadoActual() == EstadoGuia.EN_BODEGA,
                    "La guia recien creada deberia estar EN_BODEGA",
                    nombreReceptor, documentoReceptor);

            guia.marcarEntregado(nombreReceptor, documentoReceptor);

            // Postcondicion 1: el estado pasa a ENTREGADO.
            afirmar(guia.getEstadoActual() == EstadoGuia.ENTREGADO,
                    "estadoActual no es ENTREGADO tras marcarEntregado",
                    nombreReceptor, documentoReceptor);

            // Postcondicion 2: los campos de receptor igualan las entradas.
            afirmar(iguales(guia.getReceptorNombre(), nombreReceptor),
                    "El nombre del receptor almacenado no coincide con la entrada",
                    nombreReceptor, documentoReceptor);
            afirmar(iguales(guia.getReceptorDocumento(), documentoReceptor),
                    "El documento del receptor almacenado no coincide con la entrada",
                    nombreReceptor, documentoReceptor);

            iteracionesEjecutadas++;
        }

        System.out.println("OK: Property 5 (Delivery marking)");
        System.out.println("Semilla fija: " + SEMILLA);
        System.out.println("Iteraciones generadas: " + iteracionesEjecutadas);
    }

    /** Construye una guia valida minima para ejercitar el marcado de entrega. */
    private static Guia construirGuia() {
        Cliente remitente = new Cliente(
                "C-100", "Remitente Prueba", "3000000000",
                "remitente@correo.co", "Calle Falsa 123");
        Destinatario destinatario = new Destinatario(
                "Destinatario Prueba", "Carrera 1 # 2-3", "Centro",
                "Bogota", "3111111111");
        Paquete paquete = new Paquete(
                "P-100", 2.0, 10.0, 10.0, 10.0, 50000.0, "Caja de prueba");
        return new Guia("G-100", "2024-06-10 09:00:00",
                remitente, destinatario, paquete);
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

    /** Igualdad null-segura entre el valor almacenado y la entrada. */
    private static boolean iguales(String almacenado, String entrada) {
        return almacenado == null ? entrada == null : almacenado.equals(entrada);
    }

    /** Afirma una condicion; ante el fallo imprime el contraejemplo y aborta. */
    private static void afirmar(boolean condicion, String mensaje,
                                String nombreReceptor, String documentoReceptor) {
        if (!condicion) {
            System.err.println("FALLO Property 5: " + mensaje);
            System.err.println("  Contraejemplo nombreReceptor: "
                    + escapar(nombreReceptor));
            System.err.println("  Contraejemplo documentoReceptor: "
                    + escapar(documentoReceptor));
            System.err.println("  Semilla fija: " + SEMILLA);
            throw new AssertionError("Property 5 fallo: " + mensaje
                    + " | nombreReceptor=" + escapar(nombreReceptor)
                    + " | documentoReceptor=" + escapar(documentoReceptor));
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
