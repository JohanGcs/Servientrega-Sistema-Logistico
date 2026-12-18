package vista.componentes;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.JButton;

import util.PaletaColores;

/**
 * Botón plano con esquinas redondeadas, estados de cursor encima y presionado,
 * cursor de mano y un icono vectorial opcional.
 */
public class BotonModerno extends JButton {

    /** Variantes visuales del botón. */
    public enum Variante {
        /** Acción principal en verde corporativo. */
        PRIMARIO,
        /** Acción secundaria con fondo blanco y borde. */
        SECUNDARIO,
        /** Acción de advertencia en ámbar. */
        ADVERTENCIA
    }

    /** Variante visual del botón. */
    private final Variante variante;

    /**
     * Crea un botón con texto, variante e icono.
     *
     * @param texto    el texto del botón
     * @param variante la variante visual
     * @param tipo     el tipo de icono, o {@code null} para no mostrar icono
     */
    public BotonModerno(String texto, Variante variante, Icono.Tipo tipo) {
        super(texto);
        this.variante = variante;
        setFont(Tema.fuente(Font.BOLD, 13));
        setForeground(variante == Variante.SECUNDARIO ? Tema.TEXTO : Color.WHITE);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        setIconTextGap(8);
        if (tipo != null) {
            setIcon(new Icono(tipo, 15, null));
        }
    }

    /**
     * Crea un botón con texto y variante, sin icono.
     *
     * @param texto    el texto del botón
     * @param variante la variante visual
     */
    public BotonModerno(String texto, Variante variante) {
        this(texto, variante, null);
    }

    /**
     * Pinta el fondo redondeado según la variante y el estado del botón, y luego
     * el texto y el icono.
     *
     * @param g el contexto gráfico
     */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suavizar(g.create());
        ButtonModel modelo = getModel();
        boolean encima = modelo.isRollover();
        boolean presionado = modelo.isPressed() && modelo.isArmed();
        int radio = Tema.RADIO_CONTROL;
        int ancho = getWidth();
        int alto = getHeight();

        if (!isEnabled()) {
            g2.setColor(new Color(0xE5, 0xE7, 0xEB));
            g2.fillRoundRect(0, 0, ancho, alto, radio, radio);
        } else if (variante == Variante.SECUNDARIO) {
            g2.setColor(presionado ? new Color(0xEC, 0xEF, 0xF3)
                    : encima ? new Color(0xF5, 0xF7, 0xF9) : Tema.SUPERFICIE);
            g2.fillRoundRect(0, 0, ancho, alto, radio, radio);
            g2.setColor(encima ? new Color(0xC8, 0xD0, 0xD9) : Tema.BORDE);
            g2.drawRoundRect(0, 0, ancho - 1, alto - 1, radio, radio);
        } else {
            Color base = variante == Variante.ADVERTENCIA
                    ? new Color(0xE8, 0x8A, 0x0C) : PaletaColores.VERDE_PRINCIPAL;
            Color oscuro = variante == Variante.ADVERTENCIA
                    ? new Color(0xC9, 0x74, 0x05) : PaletaColores.VERDE_OSCURO;
            Color color = presionado ? oscuro : encima ? mezclar(base, oscuro) : base;
            if (encima && !presionado) {
                g2.setColor(Tema.conAlfa(base, 50));
                g2.fillRoundRect(0, 2, ancho, alto - 1, radio, radio);
            }
            g2.setColor(color);
            g2.fillRoundRect(0, 0, ancho, alto - 1, radio, radio);
        }

        if (hasFocus() && isEnabled()) {
            g2.setColor(Tema.conAlfa(PaletaColores.VERDE_PRINCIPAL, 90));
            g2.drawRoundRect(1, 1, ancho - 3, alto - 3, radio, radio);
        }
        g2.dispose();
        super.paintComponent(g);
    }

    /**
     * Habilita o deshabilita el botón ajustando el color del texto.
     *
     * @param habilitado si el botón queda habilitado
     */
    @Override
    public void setEnabled(boolean habilitado) {
        super.setEnabled(habilitado);
        if (variante != null) {
            setForeground(!habilitado ? Tema.TEXTO_TENUE
                    : variante == Variante.SECUNDARIO ? Tema.TEXTO : Color.WHITE);
        }
    }

    /**
     * Mezcla dos colores a partes iguales.
     *
     * @param a primer color
     * @param b segundo color
     * @return el color intermedio
     */
    private static Color mezclar(Color a, Color b) {
        return new Color((a.getRed() + b.getRed()) / 2,
                (a.getGreen() + b.getGreen()) / 2,
                (a.getBlue() + b.getBlue()) / 2);
    }
}
