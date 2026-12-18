package vista.componentes;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import util.PaletaColores;
import util.UtilImagen;

/**
 * Encabezado de la aplicación con degradado verde corporativo, el logo y el
 * icono del módulo en mosaicos blancos redondeados, el título con subtítulo y
 * el indicador de conexión a la derecha.
 */
public class EncabezadoApp extends JPanel {

    /** Indicador de conexión mostrado a la derecha. */
    private final IndicadorConexion indicador = new IndicadorConexion();

    /**
     * Crea el encabezado.
     *
     * @param titulo      el título principal del módulo
     * @param subtitulo   la descripción breve del módulo
     * @param rutaIcono   la ruta de la imagen del icono del módulo
     */
    public EncabezadoApp(String titulo, String subtitulo, String rutaIcono) {
        super(new BorderLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));
        setPreferredSize(new Dimension(0, 86));

        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        izquierda.setOpaque(false);

        izquierda.add(new Mosaico(UtilImagen.cargarIcono("recursos/logo_servientrega.png", 48, 48), 56));
        izquierda.add(espacio(10));
        izquierda.add(new Mosaico(UtilImagen.cargarIcono(rutaIcono, 50, 50), 56));
        izquierda.add(espacio(18));

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(Tema.fuente(Font.BOLD, 21));
        lblTitulo.setForeground(Color.WHITE);
        JLabel lblSubtitulo = new JLabel(subtitulo);
        lblSubtitulo.setFont(Tema.fuente(Font.PLAIN, 13));
        lblSubtitulo.setForeground(new Color(255, 255, 255, 200));
        textos.add(javax.swing.Box.createVerticalStrut(6));
        textos.add(lblTitulo);
        textos.add(javax.swing.Box.createVerticalStrut(2));
        textos.add(lblSubtitulo);
        izquierda.add(textos);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 13));
        derecha.setOpaque(false);
        derecha.add(indicador);

        add(izquierda, BorderLayout.WEST);
        add(derecha, BorderLayout.EAST);
    }

    /**
     * Actualiza el indicador de conexión.
     *
     * @param conectado si hay conexión activa
     * @param texto     el texto a mostrar
     */
    public void setConexion(boolean conectado, String texto) {
        indicador.setEstado(conectado, texto);
    }

    /**
     * Devuelve el indicador de conexión del encabezado.
     *
     * @return el indicador de conexión
     */
    public IndicadorConexion getIndicador() {
        return indicador;
    }

    /**
     * Pinta el degradado verde y unos círculos decorativos translúcidos.
     *
     * @param g el contexto gráfico
     */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suavizar(g.create());
        int ancho = getWidth();
        int alto = getHeight();
        g2.setPaint(new GradientPaint(0, 0, PaletaColores.VERDE_OSCURO, ancho, alto, Tema.VERDE_BRILLANTE));
        g2.fillRect(0, 0, ancho, alto);
        g2.setColor(new Color(255, 255, 255, 18));
        g2.fillOval(ancho - 260, -120, 260, 260);
        g2.fillOval(ancho - 420, 30, 180, 180);
        g2.setColor(new Color(0, 0, 0, 30));
        g2.fillRect(0, alto - 1, ancho, 1);
        g2.dispose();
    }

    /**
     * Crea un separador horizontal transparente.
     *
     * @param ancho el ancho en píxeles
     * @return el separador
     */
    private static JComponent espacio(int ancho) {
        JPanel espacio = new JPanel();
        espacio.setOpaque(false);
        espacio.setPreferredSize(new Dimension(ancho, 1));
        return espacio;
    }

    /**
     * Mosaico blanco redondeado que aloja una imagen centrada, de modo que los
     * márgenes blancos de las imágenes se integren con el fondo del mosaico.
     */
    private static final class Mosaico extends JPanel {

        /** Lado del mosaico en píxeles. */
        private final int lado;

        /**
         * Crea el mosaico con la etiqueta de imagen indicada.
         *
         * @param imagen la etiqueta con la imagen o su texto de respaldo
         * @param lado   el lado del mosaico en píxeles
         */
        Mosaico(JLabel imagen, int lado) {
            super(new BorderLayout());
            this.lado = lado;
            setOpaque(false);
            imagen.setHorizontalAlignment(SwingConstants.CENTER);
            if (imagen.getIcon() == null) {
                imagen.setForeground(PaletaColores.VERDE_PRINCIPAL);
                imagen.setFont(Tema.fuente(Font.BOLD, 20));
                imagen.setText("S");
            }
            add(imagen, BorderLayout.CENTER);
        }

        /**
         * Devuelve el tamaño fijo del mosaico.
         *
         * @return el tamaño preferido
         */
        @Override
        public Dimension getPreferredSize() {
            return new Dimension(lado, lado);
        }

        /**
         * Pinta la sombra suave y el fondo blanco redondeado.
         *
         * @param g el contexto gráfico
         */
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.suavizar(g.create());
            g2.setColor(new Color(0, 0, 0, 28));
            g2.fillRoundRect(0, 2, getWidth(), getHeight() - 1, 16, 16);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth(), getHeight() - 2, 16, 16);
            g2.dispose();
        }
    }
}
