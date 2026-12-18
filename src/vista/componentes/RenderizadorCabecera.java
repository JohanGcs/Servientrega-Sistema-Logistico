package vista.componentes;

import java.awt.Component;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Renderizador de cabecera de tabla plano: fondo gris muy claro, texto
 * secundario en mayúsculas y una línea inferior sutil.
 */
public class RenderizadorCabecera extends DefaultTableCellRenderer {

    /**
     * Devuelve la celda de cabecera estilizada.
     *
     * @param tabla        la tabla
     * @param valor        el título de la columna
     * @param seleccionada si la celda está seleccionada
     * @param enfocada     si la celda tiene el foco
     * @param fila         la fila
     * @param columna      la columna
     * @return el componente de la cabecera
     */
    @Override
    public Component getTableCellRendererComponent(JTable tabla, Object valor,
            boolean seleccionada, boolean enfocada, int fila, int columna) {
        JLabel etiqueta = (JLabel) super.getTableCellRendererComponent(
                tabla, valor, false, false, fila, columna);
        etiqueta.setText(valor == null ? "" : valor.toString().toUpperCase());
        etiqueta.setFont(Tema.fuente(Font.BOLD, 11));
        etiqueta.setForeground(Tema.TEXTO_SECUNDARIO);
        etiqueta.setBackground(Tema.CABECERA_TABLA);
        etiqueta.setOpaque(true);
        etiqueta.setHorizontalAlignment(SwingConstants.LEFT);
        etiqueta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDE),
                BorderFactory.createEmptyBorder(0, 14, 0, 14)));
        return etiqueta;
    }
}
