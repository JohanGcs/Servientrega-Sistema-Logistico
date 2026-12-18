package vista.componentes;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 * Tarjeta blanca con esquinas redondeadas, borde sutil y una sombra suave,
 * usada como contenedor principal de cada bloque de la interfaz.
 */
public class PanelTarjeta extends JPanel {

    /** Margen reservado alrededor de la tarjeta para pintar la sombra. */
    private static final int SOMBRA = 4;

    /** Radio de las esquinas. */
    private final int radio;

    /** Color de relleno de la tarjeta. */
    private Color relleno = Tema.SUPERFICIE;

    /**
     * Crea una tarjeta con el gestor de distribución y el relleno estándar.
     *
     * @param distribucion el gestor de distribución del contenido
     */
    public PanelTarjeta(LayoutManager distribucion) {
        this(distribucion, Tema.rellenoTarjeta());
    }

    /**
     * Crea una tarjeta con el gestor de distribución y el relleno indicados.
     *
     * @param distribucion el gestor de distribución del contenido
     * @param relleno      el relleno interno del contenido
     */
    public PanelTarjeta(LayoutManager distribucion, Insets relleno) {
        super(distribucion);
        this.radio = Tema.RADIO_TARJETA;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(
                relleno.top + SOMBRA / 2, relleno.left + SOMBRA / 2,
                relleno.bottom + SOMBRA, relleno.right + SOMBRA / 2));
    }

    /**
     * Crea una tarjeta con distribución {@link BorderLayout} y relleno estándar.
     */
    public PanelTarjeta() {
        this(new BorderLayout());
    }

    /**
     * Cambia el color de relleno de la tarjeta.
     *
     * @param relleno el nuevo color de relleno
     */
    public void setRelleno(Color relleno) {
        this.relleno = relleno;
        repaint();
    }

    /**
     * Pinta la sombra difusa, el fondo redondeado y el borde de la tarjeta.
     *
     * @param g el contexto gráfico
     */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suavizar(g.create());
        int x = SOMBRA / 2;
        int y = 1;
        int ancho = getWidth() - SOMBRA;
        int alto = getHeight() - SOMBRA - 1;
        for (int i = SOMBRA; i > 0; i--) {
            g2.setColor(new Color(15, 23, 42, 6 + (SOMBRA - i) * 2));
            g2.fillRoundRect(x - i / 2, y + i, ancho + i, alto, radio + i, radio + i);
        }
        g2.setColor(relleno);
        g2.fillRoundRect(x, y, ancho, alto, radio, radio);
        g2.setColor(Tema.BORDE);
        g2.drawRoundRect(x, y, ancho - 1, alto - 1, radio, radio);
        g2.dispose();
        super.paintComponent(g);
    }
}
