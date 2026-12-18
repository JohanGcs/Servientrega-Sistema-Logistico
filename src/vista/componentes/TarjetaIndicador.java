package vista.componentes;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Tarjeta de indicador clave con un icono en un círculo de color, un título
 * pequeño y un valor grande.
 */
public class TarjetaIndicador extends PanelTarjeta {

    /** Etiqueta del valor numérico. */
    private final JLabel lblValor;

    /**
     * Crea la tarjeta de indicador.
     *
     * @param titulo el título del indicador
     * @param tipo   el icono del indicador
     * @param acento el color de acento
     */
    public TarjetaIndicador(String titulo, Icono.Tipo tipo, Color acento) {
        super(new BorderLayout(14, 0), new Insets(14, 16, 14, 16));

        lblValor = new JLabel("0");
        lblValor.setFont(Tema.fuente(Font.BOLD, 24));
        lblValor.setForeground(Tema.TEXTO);

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(Tema.fuente(Font.PLAIN, 12));
        lblTitulo.setForeground(Tema.TEXTO_SECUNDARIO);

        JPanel textos = new JPanel(new BorderLayout());
        textos.setOpaque(false);
        textos.add(lblTitulo, BorderLayout.NORTH);
        textos.add(lblValor, BorderLayout.CENTER);

        add(new Burbuja(tipo, acento), BorderLayout.WEST);
        add(textos, BorderLayout.CENTER);
    }

    /**
     * Cambia el valor mostrado.
     *
     * @param valor el nuevo valor
     */
    public void setValor(String valor) {
        lblValor.setText(valor);
    }

    /**
     * Círculo de color translúcido con el icono del indicador.
     */
    private static final class Burbuja extends JComponent {

        /** Color de acento. */
        private final Color acento;

        /** Icono pintado en el centro. */
        private final Icono icono;

        /**
         * Crea la burbuja.
         *
         * @param tipo   el tipo de icono
         * @param acento el color de acento
         */
        Burbuja(Icono.Tipo tipo, Color acento) {
            this.acento = acento;
            this.icono = new Icono(tipo, 20, acento);
            setBorder(BorderFactory.createEmptyBorder());
        }

        /**
         * Devuelve el tamaño fijo de la burbuja.
         *
         * @return el tamaño preferido
         */
        @Override
        public Dimension getPreferredSize() {
            return new Dimension(44, 44);
        }

        /**
         * Pinta el círculo y el icono centrados verticalmente.
         *
         * @param g el contexto gráfico
         */
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.suavizar(g.create());
            int lado = 44;
            int y = (getHeight() - lado) / 2;
            g2.setColor(Tema.conAlfa(acento, 28));
            g2.fillRoundRect(0, y, lado, lado, 14, 14);
            icono.paintIcon(this, g2, (lado - 20) / 2, y + (lado - 20) / 2);
            g2.dispose();
        }
    }
}
