package util;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import javax.swing.border.EmptyBorder;

/**
 * Paleta de colores corporativa, tipografía y utilidades de espaciado de paneles
 * para las estaciones de trabajo de Servientrega (Requisitos 14.1, 14.2, 14.8,
 * 14.9).
 *
 * <p>Esta clase pertenece a la capa {@code util} y depende únicamente de
 * Swing/AWT. Expone constantes de color inmutables más utilidades para construir
 * la fuente de la interfaz (con un respaldo seguro) y un borde de panel estándar.
 */
public final class PaletaColores {

    /** #009A44 — barras superiores y botones principales (Requisito 14.1). */
    public static final Color VERDE_PRINCIPAL = new Color(0x00, 0x9A, 0x44);

    /** #007A33 — cabeceras de tabla (Requisito 14.2). */
    public static final Color VERDE_OSCURO = new Color(0x00, 0x7A, 0x33);

    /** #FFFFFF — paneles de trabajo (Requisito 14.2). */
    public static final Color BLANCO = new Color(0xFF, 0xFF, 0xFF);

    /** #F4F6F8 — fondos secundarios (Requisito 14.2). */
    public static final Color GRIS_CLARO = new Color(0xF4, 0xF6, 0xF8);

    /** #F39C12 — filas REPROGRAMADO (Requisito 14.3). */
    public static final Color AMBAR = new Color(0xF3, 0x9C, 0x12);

    /** #C0392B — filas EN_CUSTODIA_DEVOLUCION (Requisito 14.3). */
    public static final Color ROJO = new Color(0xC0, 0x39, 0x2B);

    /** Familia tipográfica preferida de la interfaz. */
    private static final String FAMILIA_PREFERIDA = "Segoe UI";

    private PaletaColores() {

    }

    /**
     * Construye una fuente de interfaz usando {@code Segoe UI}, recurriendo a
     * {@link Font#SANS_SERIF} cuando {@code Segoe UI} no está entre los nombres
     * de familias de fuente disponibles del {@link GraphicsEnvironment}
     * (Requisito 14.8).
     *
     * @param style el estilo de fuente (por ejemplo {@link Font#PLAIN}, {@link Font#BOLD})
     * @param size  el tamaño en puntos
     * @return una {@link Font} en la familia preferida cuando está disponible, de
     *         lo contrario en {@link Font#SANS_SERIF}
     */
    public static Font fuente(int style, int size) {
        if (fuentePreferidaDisponible()) {
            return new Font(FAMILIA_PREFERIDA, style, size);
        }
        return new Font(Font.SANS_SERIF, style, size);
    }

    /**
     * Proporciona un {@link EmptyBorder} que aplica un espaciado consistente
     * alrededor de los paneles (Requisito 14.9).
     *
     * @return un {@link EmptyBorder} nuevo con relleno uniforme
     */
    public static EmptyBorder bordePanel() {
        return new EmptyBorder(12, 12, 12, 12);
    }

    /**
     * Comprueba si la familia de fuente preferida está instalada en el entorno
     * gráfico actual.
     *
     * @return {@code true} cuando {@code Segoe UI} está disponible
     */
    private static boolean fuentePreferidaDisponible() {
        String[] familias = GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames();
        for (String familia : familias) {
            if (FAMILIA_PREFERIDA.equalsIgnoreCase(familia)) {
                return true;
            }
        }
        return false;
    }
}
