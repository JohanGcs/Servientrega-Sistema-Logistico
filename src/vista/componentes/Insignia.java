package vista.componentes;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JComponent;

/**
 * Insignia en forma de cápsula con texto breve, usada para contadores.
 */
public class Insignia extends JComponent {

    /** Texto mostrado. */
    private String texto;

    /** Color de fondo. */
    private final Color fondo;

    /** Color del texto. */
    private final Color colorTexto;

    /**
     * Crea la insignia.
     *
     * @param texto      el texto inicial
     * @param fondo      el color de fondo
     * @param colorTexto el color del texto
     */
    public Insignia(String texto, Color fondo, Color colorTexto) {
        this.texto = texto;
        this.fondo = fondo;
        this.colorTexto = colorTexto;
        setFont(Tema.fuente(Font.BOLD, 12));
        setOpaque(false);
    }

    /**
     * Cambia el texto mostrado.
     *
     * @param texto el nuevo texto
     */
    public void setTexto(String texto) {
        this.texto = texto == null ? "" : texto;
        revalidate();
        repaint();
    }

    /**
     * Devuelve el texto mostrado.
     *
     * @return el texto de la insignia
     */
    public String getTexto() {
        return texto;
    }

    /**
     * Calcula el tamaño preferido según el texto.
     *
     * @return el tamaño preferido
     */
    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(fm.stringWidth(texto) + 22, 26);
    }

    /**
     * Pinta la cápsula y el texto centrado.
     *
     * @param g el contexto gráfico
     */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suavizar(g.create());
        int alto = 24;
        int y = (getHeight() - alto) / 2;
        g2.setColor(fondo);
        g2.fillRoundRect(0, y, getWidth(), alto, alto, alto);
        g2.setFont(getFont());
        g2.setColor(colorTexto);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(texto, (getWidth() - fm.stringWidth(texto)) / 2,
                y + (alto - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
