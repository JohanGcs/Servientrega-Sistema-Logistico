package vista.componentes;

import java.awt.Dimension;
import java.awt.LayoutManager;
import java.awt.Rectangle;

import javax.swing.JPanel;
import javax.swing.JViewport;
import javax.swing.Scrollable;

/**
 * Panel que, dentro de un área con desplazamiento, se ajusta siempre al ancho
 * visible y solo muestra desplazamiento vertical cuando su contenido no cabe.
 */
public class PanelAjustable extends JPanel implements Scrollable {

    /**
     * Crea el panel con el gestor de distribución indicado.
     *
     * @param distribucion el gestor de distribución
     */
    public PanelAjustable(LayoutManager distribucion) {
        super(distribucion);
    }

    /**
     * Devuelve el tamaño preferido del área visible.
     *
     * @return el tamaño preferido
     */
    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    /**
     * Devuelve el incremento de desplazamiento por unidad.
     *
     * @param visible     el rectángulo visible
     * @param orientacion la orientación
     * @param direccion   la dirección
     * @return el incremento en píxeles
     */
    @Override
    public int getScrollableUnitIncrement(Rectangle visible, int orientacion, int direccion) {
        return 16;
    }

    /**
     * Devuelve el incremento de desplazamiento por bloque.
     *
     * @param visible     el rectángulo visible
     * @param orientacion la orientación
     * @param direccion   la dirección
     * @return el incremento en píxeles
     */
    @Override
    public int getScrollableBlockIncrement(Rectangle visible, int orientacion, int direccion) {
        return Math.max(visible.height - 32, 16);
    }

    /**
     * Indica que el panel siempre ocupa el ancho visible.
     *
     * @return siempre {@code true}
     */
    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    /**
     * Indica que el panel ocupa el alto visible cuando su contenido cabe en él.
     *
     * @return {@code true} si el área visible es más alta que el contenido
     */
    @Override
    public boolean getScrollableTracksViewportHeight() {
        return getParent() instanceof JViewport
                && getParent().getHeight() > getPreferredSize().height;
    }
}
