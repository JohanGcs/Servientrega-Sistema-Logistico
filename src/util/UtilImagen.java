package util;

import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.io.File;

import javax.swing.ImageIcon;
import javax.swing.JLabel;

/**
 * Utilidad de carga segura de imágenes para las vistas Swing.
 *
 * <p>Carga imágenes exclusivamente con {@link ImageIcon} y las escala mediante
 * {@link Image#getScaledInstance(int, int, int)} usando {@link Image#SCALE_SMOOTH};
 * no emplea {@code Graphics2D} ni dibujo vectorial (Requisito 14.4, 14.5).</p>
 *
 * <p>Si el archivo de imagen no existe, devuelve una etiqueta de respaldo
 * {@code SERVIENTREGA} en blanco y negrita, sin lanzar {@link NullPointerException},
 * de modo que las vistas continúen ejecutándose (Requisito 14.7).</p>
 */
public final class UtilImagen {

    private UtilImagen() {

    }

    /**
     * Carga la imagen ubicada en {@code ruta} y la ajusta dentro de la caja
     * {@code ancho} x {@code alto} conservando su relación de aspecto original.
     *
     * <p>Cuando el archivo existe, se carga con {@link ImageIcon} y se escala con
     * {@link Image#SCALE_SMOOTH} sin estirarla ni aplastarla (Requisitos 14.4, 14.5,
     * 14.6). Cuando el archivo no existe, se devuelve una etiqueta de respaldo
     * {@code SERVIENTREGA} en blanco y negrita, garantizando que nunca se lance
     * {@link NullPointerException} (Requisito 14.7).</p>
     *
     * @param ruta  ruta del archivo de imagen (por ejemplo {@code recursos/logo_servientrega.png})
     * @param ancho ancho máximo de la caja contenedora en píxeles
     * @param alto  alto máximo de la caja contenedora en píxeles
     * @return un {@link JLabel} con la imagen escalada, o la etiqueta de respaldo; nunca {@code null}
     */
    public static JLabel cargarIcono(String ruta, int ancho, int alto) {
        File f = new File(ruta);
        if (f.exists()) {
            ImageIcon raw = new ImageIcon(ruta);
            Image escalada = escalarAjustado(raw, ancho, alto);
            if (escalada != null) {
                return new JLabel(new ImageIcon(escalada));
            }
        }
        JLabel fallback = new JLabel("SERVIENTREGA");
        fallback.setForeground(Color.WHITE);
        fallback.setFont(PaletaColores.fuente(Font.BOLD, 18));
        return fallback;
    }

    /**
     * Carga la imagen ubicada en {@code ruta} y la ajusta dentro de la caja
     * {@code ancho} x {@code alto} conservando su relación de aspecto original,
     * devolviendo el {@link Image} resultante para usos como el ícono de la ventana
     * ({@link java.awt.Window#setIconImage(Image)}).
     *
     * <p>Reutiliza la misma estrategia segura que {@link #cargarIcono(String, int, int)}:
     * carga con {@link ImageIcon}, escala con {@link Image#SCALE_SMOOTH} sin deformar y,
     * si el archivo no existe, devuelve {@code null} en lugar de lanzar una excepción, de
     * modo que el llamador pueda omitir el ícono sin interrumpir la vista (Requisito 14.7).</p>
     *
     * @param ruta  ruta del archivo de imagen (por ejemplo {@code recursos/logo_servientrega.png})
     * @param ancho ancho máximo de la caja contenedora en píxeles
     * @param alto  alto máximo de la caja contenedora en píxeles
     * @return la imagen escalada, o {@code null} si el archivo no existe o no es legible
     */
    public static Image cargarImagen(String ruta, int ancho, int alto) {
        File f = new File(ruta);
        if (!f.exists()) {
            return null;
        }
        ImageIcon raw = new ImageIcon(ruta);
        return escalarAjustado(raw, ancho, alto);
    }

    /**
     * Escala la imagen de {@code raw} para que quepa dentro del rectángulo
     * {@code ancho} x {@code alto} conservando su relación de aspecto original,
     * de modo que nunca se estire ni se aplaste.
     *
     * <p>Trata {@code ancho} y {@code alto} como una caja contenedora: calcula
     * {@code escala = min(ancho/origW, alto/origH)} y aplica
     * {@code round(origW*escala)} x {@code round(origH*escala)} con
     * {@link Image#SCALE_SMOOTH}.</p>
     *
     * @param raw   la imagen cargada con {@link ImageIcon}
     * @param ancho ancho máximo de la caja contenedora en píxeles
     * @param alto  alto máximo de la caja contenedora en píxeles
     * @return la imagen escalada conservando la proporción, o {@code null} si la
     *         imagen no tiene dimensiones válidas
     */
    private static Image escalarAjustado(ImageIcon raw, int ancho, int alto) {
        int origW = raw.getIconWidth();
        int origH = raw.getIconHeight();
        if (origW <= 0 || origH <= 0) {
            return null;
        }
        double escala = Math.min((double) ancho / origW, (double) alto / origH);
        int escaladoW = Math.max(1, (int) Math.round(origW * escala));
        int escaladoH = Math.max(1, (int) Math.round(origH * escala));
        return raw.getImage().getScaledInstance(escaladoW, escaladoH, Image.SCALE_SMOOTH);
    }
}
