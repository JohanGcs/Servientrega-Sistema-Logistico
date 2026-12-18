package vista.componentes;

import java.awt.BasicStroke;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;

/**
 * Interfaz plana para combos con una flecha tipo chevron dibujada a mano y una
 * lista desplegable con borde sutil.
 */
public class ComboModernoUI extends BasicComboBoxUI {

    /**
     * Crea el botón de flecha plano con un chevron.
     *
     * @return el botón de flecha
     */
    @Override
    protected JButton createArrowButton() {
        JButton boton = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Tema.suavizar(g.create());
                g2.setColor(Tema.TEXTO_SECUNDARIO);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                g2.dispose();
            }
        };
        boton.setBorder(BorderFactory.createEmptyBorder());
        boton.setContentAreaFilled(false);
        boton.setFocusPainted(false);
        boton.setOpaque(false);
        return boton;
    }

    /**
     * Pinta el fondo del valor actual siempre en blanco, sin el realce azul del
     * sistema.
     *
     * @param g        el contexto gráfico
     * @param limites  los límites del valor
     * @param conFoco  si el combo tiene el foco
     */
    @Override
    public void paintCurrentValueBackground(Graphics g, Rectangle limites, boolean conFoco) {
        g.setColor(Tema.SUPERFICIE);
        g.fillRect(limites.x, limites.y, limites.width, limites.height);
    }

    /**
     * Pinta el valor actual sin el realce de selección del sistema.
     *
     * @param g        el contexto gráfico
     * @param limites  los límites del valor
     * @param conFoco  si el combo tiene el foco
     */
    @Override
    public void paintCurrentValue(Graphics g, Rectangle limites, boolean conFoco) {
        super.paintCurrentValue(g, limites, false);
    }

    /**
     * Crea la lista desplegable con un borde sutil.
     *
     * @return la lista desplegable
     */
    @Override
    protected ComboPopup createPopup() {
        BasicComboPopup popup = new BasicComboPopup(comboBox);
        popup.setBorder(BorderFactory.createLineBorder(Tema.BORDE));
        return popup;
    }

    /**
     * Instala la interfaz dejando el combo transparente para que se vea su borde.
     *
     * @param c el combo
     */
    @Override
    public void installUI(JComponent c) {
        super.installUI(c);
        c.setOpaque(true);
    }
}
