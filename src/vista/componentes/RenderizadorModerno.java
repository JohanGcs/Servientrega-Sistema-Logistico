package vista.componentes;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

import util.PaletaColores;

/**
 * Renderizador de celdas moderno para las tablas de guías: filas alternas,
 * selección verde suave con acento lateral, la columna de estado como chip de
 * color y la columna monetaria con formato de pesos colombianos.
 *
 * <p>Solo cambia la presentación: el modelo de la tabla conserva los valores
 * originales del protocolo, de modo que filtros y acciones siguen leyendo los
 * nombres técnicos de estado.</p>
 */
public class RenderizadorModerno extends DefaultTableCellRenderer {

    /** Índice de la columna de estado, o {@code -1} si la tabla no tiene. */
    private final int columnaEstado;

    /** Índice de la columna monetaria, o {@code -1} si la tabla no tiene. */
    private final int columnaMoneda;

    /** Componente reutilizable que pinta el chip de estado. */
    private final CeldaChip celdaChip = new CeldaChip();

    /**
     * Crea el renderizador indicando qué columnas reciben tratamiento especial.
     *
     * @param columnaEstado índice de la columna de estado, o {@code -1}
     * @param columnaMoneda índice de la columna monetaria, o {@code -1}
     */
    public RenderizadorModerno(int columnaEstado, int columnaMoneda) {
        this.columnaEstado = columnaEstado;
        this.columnaMoneda = columnaMoneda;
    }

    /**
     * Devuelve el componente de la celda con el estilo correspondiente.
     *
     * @param tabla        la tabla
     * @param valor        el valor de la celda
     * @param seleccionada si la fila está seleccionada
     * @param enfocada     si la celda tiene el foco
     * @param fila         la fila en coordenadas de vista
     * @param columna      la columna en coordenadas de vista
     * @return el componente que pinta la celda
     */
    @Override
    public Component getTableCellRendererComponent(JTable tabla, Object valor,
            boolean seleccionada, boolean enfocada, int fila, int columna) {
        Color fondo = seleccionada ? Tema.VERDE_SUAVE
                : (fila % 2 == 0 ? Tema.SUPERFICIE : Tema.FILA_ALTERNA);
        int columnaModelo = tabla.convertColumnIndexToModel(columna);
        boolean primera = columna == 0;

        if (columnaModelo == columnaEstado) {
            celdaChip.configurar(valor == null ? "" : valor.toString(), fondo,
                    seleccionada && primera);
            return celdaChip;
        }

        JLabel etiqueta = (JLabel) super.getTableCellRendererComponent(
                tabla, valor, seleccionada, false, fila, columna);
        etiqueta.setBackground(fondo);
        etiqueta.setForeground(Tema.TEXTO);
        etiqueta.setFont(Tema.fuente(primera ? Font.BOLD : Font.PLAIN, 13));
        if (columnaModelo == columnaMoneda) {
            etiqueta.setText(Tema.moneda(valor == null ? "" : valor.toString()));
        }
        int izquierda = 14;
        if (seleccionada && primera) {
            etiqueta.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 3, 0, 0, PaletaColores.VERDE_PRINCIPAL),
                    BorderFactory.createEmptyBorder(0, izquierda - 3, 0, 14)));
        } else {
            etiqueta.setBorder(BorderFactory.createEmptyBorder(0, izquierda, 0, 14));
        }
        return etiqueta;
    }

    /**
     * Celda que pinta un chip redondeado con la etiqueta legible del estado.
     */
    private static final class CeldaChip extends JComponent {

        /** Nombre técnico del estado a pintar. */
        private String estado = "";

        /** Fondo de la fila. */
        private Color fondoFila = Tema.SUPERFICIE;

        /** Si debe pintarse el acento lateral de selección. */
        private boolean acento;

        /**
         * Actualiza los datos de la celda antes de pintarla.
         *
         * @param estado    nombre técnico del estado
         * @param fondoFila fondo de la fila
         * @param acento    si debe pintarse el acento lateral
         */
        void configurar(String estado, Color fondoFila, boolean acento) {
            this.estado = estado;
            this.fondoFila = fondoFila;
            this.acento = acento;
        }

        /**
         * Pinta el fondo de la fila y el chip del estado.
         *
         * @param g el contexto gráfico
         */
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.suavizar(g.create());
            g2.setColor(fondoFila);
            g2.fillRect(0, 0, getWidth(), getHeight());
            if (acento) {
                g2.setColor(PaletaColores.VERDE_PRINCIPAL);
                g2.fillRect(0, 0, 3, getHeight());
            }
            String texto = Tema.etiquetaEstado(estado);
            if (!texto.isEmpty()) {
                Font fuente = Tema.fuente(Font.BOLD, 12);
                g2.setFont(fuente);
                FontMetrics fm = g2.getFontMetrics();
                int anchoTexto = fm.stringWidth(texto);
                int altoChip = 24;
                int anchoChip = anchoTexto + 30;
                int x = 12;
                int y = (getHeight() - altoChip) / 2;
                Color colorTexto = Tema.textoEstado(estado);
                g2.setColor(Tema.fondoEstado(estado));
                g2.fillRoundRect(x, y, anchoChip, altoChip, altoChip, altoChip);
                g2.setColor(colorTexto);
                g2.fillOval(x + 10, y + altoChip / 2 - 3, 6, 6);
                g2.drawString(texto, x + 21, y + (altoChip - fm.getHeight()) / 2 + fm.getAscent());
            }
            g2.dispose();
        }
    }
}
