package vista.componentes;

import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;

import javax.swing.border.AbstractBorder;

import util.PaletaColores;

/**
 * Borde redondeado para campos de entrada que cambia a verde corporativo con un
 * halo suave cuando el componente vigilado tiene el foco.
 */
public class BordeCampo extends AbstractBorder {

    /** Componente cuyo foco determina el color del borde. */
    private final Component objetivoFoco;

    /**
     * Crea el borde vigilando el foco del componente indicado.
     *
     * @param objetivoFoco el componente cuyo foco activa el resaltado
     */
    public BordeCampo(Component objetivoFoco) {
        this.objetivoFoco = objetivoFoco;
    }

    /**
     * Pinta el contorno redondeado y, si hay foco, un halo verde translúcido.
     *
     * @param c      el componente que lleva el borde
     * @param g      el contexto gráfico
     * @param x      coordenada x del borde
     * @param y      coordenada y del borde
     * @param ancho  ancho del borde
     * @param alto   alto del borde
     */
    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int ancho, int alto) {
        Graphics2D g2 = Tema.suavizar(g.create());
        boolean enfocado = objetivoFoco != null && objetivoFoco.hasFocus();
        int radio = Tema.RADIO_CONTROL;
        if (enfocado) {
            g2.setColor(Tema.conAlfa(PaletaColores.VERDE_PRINCIPAL, 45));
            g2.setStroke(new BasicStroke(3f));
            g2.drawRoundRect(x + 1, y + 1, ancho - 3, alto - 3, radio, radio);
            g2.setColor(PaletaColores.VERDE_PRINCIPAL);
        } else {
            g2.setColor(Tema.BORDE);
        }
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(x + 1, y + 1, ancho - 3, alto - 3, radio, radio);
        g2.dispose();
    }

    /**
     * Devuelve los márgenes que ocupa el borde.
     *
     * @param c el componente que lleva el borde
     * @return los márgenes del borde
     */
    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(2, 2, 2, 2);
    }

    /**
     * Rellena los márgenes indicados con los del borde.
     *
     * @param c        el componente que lleva el borde
     * @param margenes el objeto a rellenar
     * @return el mismo objeto con los márgenes del borde
     */
    @Override
    public Insets getBorderInsets(Component c, Insets margenes) {
        margenes.set(2, 2, 2, 2);
        return margenes;
    }
}
