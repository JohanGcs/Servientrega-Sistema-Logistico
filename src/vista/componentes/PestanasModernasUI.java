package vista.componentes;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;

import javax.swing.plaf.basic.BasicTabbedPaneUI;

import util.PaletaColores;

/**
 * Interfaz de pestañas plana: franja blanca, texto gris en las pestañas
 * inactivas y texto verde con un subrayado grueso en la pestaña activa.
 */
public class PestanasModernasUI extends BasicTabbedPaneUI {

    /** Índice de la pestaña bajo el cursor, o {@code -1}. */
    private int pestanaEncima = -1;

    /**
     * Instala los márgenes y oyentes de la interfaz.
     */
    @Override
    protected void installDefaults() {
        super.installDefaults();
        tabInsets = new Insets(14, 18, 14, 18);
        selectedTabPadInsets = new Insets(0, 0, 0, 0);
        tabAreaInsets = new Insets(0, 18, 0, 18);
        contentBorderInsets = new Insets(0, 0, 0, 0);
        tabPane.setOpaque(true);
        tabPane.setBackground(Tema.SUPERFICIE);
        tabPane.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseMoved(java.awt.event.MouseEvent e) {
                int indice = tabForCoordinate(tabPane, e.getX(), e.getY());
                if (indice != pestanaEncima) {
                    pestanaEncima = indice;
                    tabPane.repaint();
                }
            }
        });
        tabPane.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                pestanaEncima = -1;
                tabPane.repaint();
            }
        });
    }

    /**
     * Pinta la línea divisoria inferior de la franja antes de las pestañas.
     *
     * @param g              el contexto gráfico
     * @param ubicacion      la ubicación de las pestañas
     * @param seleccionada   el índice de la pestaña seleccionada
     */
    @Override
    protected void paintTabArea(Graphics g, int ubicacion, int seleccionada) {
        int alto = calculateTabAreaHeight(ubicacion, runCount, maxTabHeight);
        g.setColor(Tema.SUPERFICIE);
        g.fillRect(0, 0, tabPane.getWidth(), alto);
        g.setColor(Tema.BORDE);
        g.fillRect(0, alto - 1, tabPane.getWidth(), 1);
        super.paintTabArea(g, ubicacion, seleccionada);
    }

    /**
     * Pinta un fondo suave en la pestaña bajo el cursor.
     *
     * @param g            el contexto gráfico
     * @param ubicacion    la ubicación de las pestañas
     * @param indice       el índice de la pestaña
     * @param x            coordenada x
     * @param y            coordenada y
     * @param ancho        ancho de la pestaña
     * @param alto         alto de la pestaña
     * @param seleccionada si es la pestaña seleccionada
     */
    @Override
    protected void paintTabBackground(Graphics g, int ubicacion, int indice,
            int x, int y, int ancho, int alto, boolean seleccionada) {
        if (indice == pestanaEncima && !seleccionada) {
            Graphics2D g2 = Tema.suavizar(g.create());
            g2.setColor(new Color(0xF3, 0xF5, 0xF8));
            g2.fillRoundRect(x + 4, y + 8, ancho - 8, alto - 16, 10, 10);
            g2.dispose();
        }
    }

    /**
     * Pinta el subrayado verde de la pestaña seleccionada.
     *
     * @param g            el contexto gráfico
     * @param ubicacion    la ubicación de las pestañas
     * @param indice       el índice de la pestaña
     * @param x            coordenada x
     * @param y            coordenada y
     * @param ancho        ancho de la pestaña
     * @param alto         alto de la pestaña
     * @param seleccionada si es la pestaña seleccionada
     */
    @Override
    protected void paintTabBorder(Graphics g, int ubicacion, int indice,
            int x, int y, int ancho, int alto, boolean seleccionada) {
        if (seleccionada) {
            Graphics2D g2 = Tema.suavizar(g.create());
            g2.setColor(PaletaColores.VERDE_PRINCIPAL);
            g2.fillRoundRect(x + 10, y + alto - 3, ancho - 20, 3, 3, 3);
            g2.dispose();
        }
    }

    /**
     * Pinta el texto de la pestaña en verde y negrita si está seleccionada, o en
     * gris si no lo está.
     *
     * @param g            el contexto gráfico
     * @param ubicacion    la ubicación de las pestañas
     * @param fuente       la fuente de la pestaña
     * @param metricas     las métricas de la fuente
     * @param indice       el índice de la pestaña
     * @param titulo       el título de la pestaña
     * @param rectTexto    el rectángulo del texto
     * @param seleccionada si es la pestaña seleccionada
     */
    @Override
    protected void paintText(Graphics g, int ubicacion, Font fuente, FontMetrics metricas,
            int indice, String titulo, Rectangle rectTexto, boolean seleccionada) {
        Graphics2D g2 = Tema.suavizar(g.create());
        Font f = Tema.fuente(seleccionada ? Font.BOLD : Font.PLAIN, 13);
        g2.setFont(f);
        g2.setColor(seleccionada ? PaletaColores.VERDE_OSCURO
                : indice == pestanaEncima ? Tema.TEXTO : Tema.TEXTO_SECUNDARIO);
        FontMetrics fm = g2.getFontMetrics();
        int x = rectTexto.x + (rectTexto.width - fm.stringWidth(titulo)) / 2;
        int y = rectTexto.y + fm.getAscent();
        g2.drawString(titulo, x, y);
        g2.dispose();
    }

    /**
     * Calcula el ancho de una pestaña usando la fuente en negrita para que no
     * cambie de tamaño al seleccionarse.
     *
     * @param ubicacion la ubicación de las pestañas
     * @param indice    el índice de la pestaña
     * @param metricas  las métricas de la fuente
     * @return el ancho de la pestaña
     */
    @Override
    protected int calculateTabWidth(int ubicacion, int indice, FontMetrics metricas) {
        FontMetrics negrita = tabPane.getFontMetrics(Tema.fuente(Font.BOLD, 13));
        return super.calculateTabWidth(ubicacion, indice, negrita);
    }

    /**
     * No pinta indicador de foco.
     *
     * @param g             el contexto gráfico
     * @param ubicacion     la ubicación de las pestañas
     * @param rects         los rectángulos de las pestañas
     * @param indice        el índice de la pestaña
     * @param rectIcono     el rectángulo del icono
     * @param rectTexto     el rectángulo del texto
     * @param seleccionada  si es la pestaña seleccionada
     */
    @Override
    protected void paintFocusIndicator(Graphics g, int ubicacion, Rectangle[] rects,
            int indice, Rectangle rectIcono, Rectangle rectTexto, boolean seleccionada) {
    }

    /**
     * No pinta borde alrededor del contenido.
     *
     * @param g            el contexto gráfico
     * @param ubicacion    la ubicación de las pestañas
     * @param seleccionada el índice de la pestaña seleccionada
     */
    @Override
    protected void paintContentBorder(Graphics g, int ubicacion, int seleccionada) {
    }
}
