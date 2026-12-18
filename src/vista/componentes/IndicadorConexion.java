package vista.componentes;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JComponent;

/**
 * Píldora translúcida que muestra el estado de la conexión con el Servidor
 * Central mediante un punto de color y un texto breve.
 */
public class IndicadorConexion extends JComponent {

    /** Color del punto cuando hay conexión. */
    private static final Color VERDE_PUNTO = new Color(0x4A, 0xDE, 0x80);

    /** Color del punto cuando no hay conexión. */
    private static final Color ROJO_PUNTO = new Color(0xF8, 0x71, 0x71);

    /** Si hay conexión activa. */
    private boolean conectado;

    /** Texto mostrado junto al punto. */
    private String texto = "Sin conexion";

    /**
     * Crea el indicador en estado desconectado.
     */
    public IndicadorConexion() {
        setFont(Tema.fuente(Font.BOLD, 12));
        setOpaque(false);
    }

    /**
     * Actualiza el estado mostrado.
     *
     * @param conectado si hay conexión activa
     * @param texto     el texto a mostrar
     */
    public void setEstado(boolean conectado, String texto) {
        this.conectado = conectado;
        this.texto = texto == null ? "" : texto;
        setToolTipText(conectado ? "Conectado al Servidor Central" : "El Servidor Central no responde");
        revalidate();
        repaint();
    }

    /**
     * Devuelve el texto mostrado actualmente.
     *
     * @return el texto del indicador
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
        return new Dimension(fm.stringWidth(texto) + 42, 32);
    }

    /**
     * Pinta la píldora, el punto con halo y el texto.
     *
     * @param g el contexto gráfico
     */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suavizar(g.create());
        int alto = 30;
        int y = (getHeight() - alto) / 2;
        int ancho = getWidth();
        g2.setColor(new Color(255, 255, 255, 38));
        g2.fillRoundRect(0, y, ancho, alto, alto, alto);
        g2.setColor(new Color(255, 255, 255, 70));
        g2.drawRoundRect(0, y, ancho - 1, alto - 1, alto, alto);

        Color punto = conectado ? VERDE_PUNTO : ROJO_PUNTO;
        int cy = y + alto / 2;
        g2.setColor(Tema.conAlfa(punto, 80));
        g2.fillOval(10, cy - 7, 14, 14);
        g2.setColor(punto);
        g2.fillOval(13, cy - 4, 8, 8);

        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Color.WHITE);
        g2.drawString(texto, 30, cy - fm.getHeight() / 2 + fm.getAscent());
        g2.dispose();
    }
}
