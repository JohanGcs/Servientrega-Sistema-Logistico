package prueba;

import java.awt.Color;

import javax.swing.JLabel;

import util.PaletaColores;
import util.UtilImagen;

/**
 * Prueba unitaria del respaldo de {@link util.UtilImagen#cargarIcono} y de los
 * valores RGB de las constantes de color de {@link util.PaletaColores}.
 *
 * <p>Arnes de prueba dependiente solo de la biblioteca estandar (sin librerias
 * externas), siguiendo la convencion en el repositorio: un {@code main} que
 * afirma condiciones e imprime {@code OK} al finalizar, abortando con
 * {@link AssertionError} ante el primer fallo.</p>
 *
 * <p>Verifica (Requisito 14.7) que una ruta de imagen inexistente produce un
 * {@link JLabel} no nulo sin lanzar {@link NullPointerException}, y (Requisitos
 * 14.1, 14.2) que las constantes de la paleta igualan los valores RGB
 * especificados: VERDE_PRINCIPAL {@code #009A44}, VERDE_OSCURO {@code #007A33},
 * BLANCO {@code #FFFFFF}, GRIS_CLARO {@code #F4F6F8}, AMBAR {@code #F39C12} y
 * ROJO {@code #C0392B}.</p>
 */
// Feature: servientrega-logistica
public final class PruebaCargarIconoRespaldo {

    private PruebaCargarIconoRespaldo() {
        // Clase de prueba: no instanciable.
    }

    public static void main(String[] args) {
        // Ejecuta sin pantalla (entornos de CI/servidor) para que Swing/AWT no
        // requieran un display; el respaldo y la paleta no necesitan uno.
        System.setProperty("java.awt.headless", "true");

        comprobarRespaldoIconoFaltante();
        comprobarConstantesPaleta();

        System.out.println("OK: cargarIcono fallback + PaletaColores RGB");
    }

    /**
     * Requisito 14.7: una ruta inexistente devuelve un {@link JLabel} no nulo y
     * no lanza {@link NullPointerException}.
     */
    private static void comprobarRespaldoIconoFaltante() {
        String rutaInexistente = "recursos/__no_existe_" + System.nanoTime() + ".png";

        JLabel etiqueta;
        try {
            etiqueta = UtilImagen.cargarIcono(rutaInexistente, 120, 48);
        } catch (NullPointerException npe) {
            throw new AssertionError(
                    "cargarIcono lanzo NullPointerException para una ruta faltante: "
                            + rutaInexistente, npe);
        }

        afirmar(etiqueta != null,
                "cargarIcono devolvio null para la ruta faltante: " + rutaInexistente);
        afirmar("SERVIENTREGA".equals(etiqueta.getText()),
                "El respaldo debe mostrar el texto 'SERVIENTREGA'; se obtuvo: "
                        + etiqueta.getText());
        afirmar(etiqueta.getIcon() == null,
                "El respaldo de texto no debe tener icono de imagen");
    }

    /**
     * Requisitos 14.1 y 14.2: las constantes de color igualan los valores RGB
     * especificados.
     */
    private static void comprobarConstantesPaleta() {
        afirmarColor(PaletaColores.VERDE_PRINCIPAL, 0x00, 0x9A, 0x44, "VERDE_PRINCIPAL #009A44");
        afirmarColor(PaletaColores.VERDE_OSCURO, 0x00, 0x7A, 0x33, "VERDE_OSCURO #007A33");
        afirmarColor(PaletaColores.BLANCO, 0xFF, 0xFF, 0xFF, "BLANCO #FFFFFF");
        afirmarColor(PaletaColores.GRIS_CLARO, 0xF4, 0xF6, 0xF8, "GRIS_CLARO #F4F6F8");
        afirmarColor(PaletaColores.AMBAR, 0xF3, 0x9C, 0x12, "AMBAR #F39C12");
        afirmarColor(PaletaColores.ROJO, 0xC0, 0x39, 0x2B, "ROJO #C0392B");
    }

    /** Afirma que un color tiene exactamente los componentes R, G, B dados. */
    private static void afirmarColor(Color color, int r, int g, int b, String nombre) {
        afirmar(color != null, "La constante de color " + nombre + " es null");
        afirmar(color.getRed() == r && color.getGreen() == g && color.getBlue() == b,
                "La constante " + nombre + " no coincide; esperado rgb("
                        + r + ", " + g + ", " + b + ") pero fue rgb("
                        + color.getRed() + ", " + color.getGreen() + ", "
                        + color.getBlue() + ")");
    }

    /** Afirma una condicion; ante el fallo imprime el mensaje y aborta. */
    private static void afirmar(boolean condicion, String mensaje) {
        if (!condicion) {
            System.err.println("FALLO: " + mensaje);
            throw new AssertionError(mensaje);
        }
    }
}
