package vista.componentes;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicScrollBarUI;

/**
 * Interfaz de barra de desplazamiento delgada y minimalista, sin flechas y con
 * un pulgar redondeado que se oscurece al pasar el cursor.
 */
public class BarraDesplazamientoUI extends BasicScrollBarUI {

    /** Color del pulgar en reposo. */
    private static final Color PULGAR = new Color(0xC9, 0xD0, 0xD8);

    /** Color del pulgar bajo el cursor o al arrastrar. */
    private static final Color PULGAR_ACTIVO = new Color(0xA3, 0xAD, 0xB8);

    /**
     * Crea un botón invisible de tamaño cero para ocultar las flechas.
     *
     * @param orientacion orientación solicitada por la interfaz base
     * @return un botón sin tamaño
     */
    @Override
    protected JButton createDecreaseButton(int orientacion) {
        return botonVacio();
    }

    /**
     * Crea un botón invisible de tamaño cero para ocultar las flechas.
     *
     * @param orientacion orientación solicitada por la interfaz base
     * @return un botón sin tamaño
     */
    @Override
    protected JButton createIncreaseButton(int orientacion) {
        return botonVacio();
    }

    /**
     * Construye un botón sin dimensiones.
     *
     * @return el botón vacío
     */
    private JButton botonVacio() {
        JButton boton = new JButton();
        Dimension cero = new Dimension(0, 0);
        boton.setPreferredSize(cero);
        boton.setMinimumSize(cero);
        boton.setMaximumSize(cero);
        return boton;
    }

    /**
     * Pinta la pista de forma transparente.
     *
     * @param g      el contexto gráfico
     * @param c      el componente
     * @param limites los límites de la pista
     */
    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle limites) {
        g.setColor(c.getParent() != null ? c.getParent().getBackground() : Tema.SUPERFICIE);
        g.fillRect(limites.x, limites.y, limites.width, limites.height);
    }

    /**
     * Pinta el pulgar como una cápsula redondeada.
     *
     * @param g       el contexto gráfico
     * @param c       el componente
     * @param limites los límites del pulgar
     */
    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle limites) {
        if (limites.isEmpty() || !scrollbar.isEnabled()) {
            return;
        }
        Graphics2D g2 = Tema.suavizar(g.create());
        g2.setColor(isDragging || isThumbRollover() ? PULGAR_ACTIVO : PULGAR);
        int margen = 2;
        int ancho = limites.width - margen * 2;
        int alto = limites.height - margen * 2;
        int radio = Math.min(ancho, alto);
        g2.fillRoundRect(limites.x + margen, limites.y + margen, ancho, alto, radio, radio);
        g2.dispose();
    }
}
