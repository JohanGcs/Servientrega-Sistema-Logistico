package util;

/**
 * Utilidades de saneamiento de texto para los campos que se persisten en el
 * archivo plano o que viajan en las tramas del protocolo.
 *
 * <p>El Separador del sistema es la barra vertical {@code |} (U+007C). La
 * persistencia usa adicionalmente {@code ;} para separar novedades dentro de
 * una lista y {@code ^} para separar los campos internos de una novedad.</p>
 *
 * <p>Garantía: un campo saneado con {@link #sanitizar(String)} nunca contiene
 * el Separador {@code |} ni un salto de línea (CR o LF), de modo que al dividir
 * una línea por {@code |} se recupera exactamente el número original de campos.
 * El saneamiento para novedades añade {@code ;} y {@code ^} al conjunto
 * prohibido.</p>
 *
 * <p>Feature: servientrega-logistica. Requirements: 9.4.</p>
 */
public final class UtilTexto {

    /** Carácter de reemplazo para todo carácter prohibido. */
    private static final char ESPACIO = ' ';

    private UtilTexto() {

    }

    /**
     * Sanea un texto de uso general para persistencia o tramas, reemplazando
     * el Separador {@code |} y los saltos de línea (CR {@code \r} y LF
     * {@code \n}) por un espacio.
     *
     * @param s texto de entrada (puede ser {@code null})
     * @return el texto saneado, o {@code null} si la entrada es {@code null}
     */
    public static String sanitizar(String s) {
        return sanitizar(s, false);
    }

    /**
     * Sanea un texto destinado a un campo de novedad. Además de los caracteres
     * que elimina {@link #sanitizar(String)} ({@code |}, CR y LF), reemplaza
     * los sub-delimitadores de la lista de novedades {@code ;} y {@code ^} por
     * un espacio.
     *
     * @param s texto de entrada (puede ser {@code null})
     * @return el texto saneado, o {@code null} si la entrada es {@code null}
     */
    public static String sanitizarNovedad(String s) {
        return sanitizar(s, true);
    }

    /**
     * Implementación compartida del saneamiento.
     *
     * @param s       texto de entrada (puede ser {@code null})
     * @param novedad si es {@code true} también reemplaza {@code ;} y {@code ^}
     * @return el texto saneado, o {@code null} si la entrada es {@code null}
     */
    public static String sanitizar(String s, boolean novedad) {
        if (s == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (esProhibido(c, novedad)) {
                sb.append(ESPACIO);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static boolean esProhibido(char c, boolean novedad) {
        if (c == '|' || c == '\r' || c == '\n') {
            return true;
        }
        return novedad && (c == ';' || c == '^');
    }
}
