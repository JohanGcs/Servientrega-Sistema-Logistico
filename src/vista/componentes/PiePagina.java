package vista.componentes;

import java.awt.BorderLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Barra inferior de la aplicación con el nombre del producto a la izquierda y
 * el crédito de autoría en gris pequeño en la esquina inferior derecha.
 */
public class PiePagina extends JPanel {

    /** Texto del crédito de autoría. */
    public static final String CREDITO = "Hecho por Johan Garavito";

    /** Etiqueta informativa del lado izquierdo. */
    private final JLabel informacion;

    /**
     * Crea el pie de página con el texto informativo indicado.
     *
     * @param textoIzquierda el texto mostrado a la izquierda
     */
    public PiePagina(String textoIzquierda) {
        super(new BorderLayout());
        setBackground(Tema.SUPERFICIE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDE),
                BorderFactory.createEmptyBorder(7, 24, 7, 24)));

        informacion = new JLabel(textoIzquierda);
        informacion.setFont(Tema.fuente(Font.PLAIN, 11));
        informacion.setForeground(Tema.TEXTO_TENUE);

        JLabel credito = new JLabel(CREDITO);
        credito.setFont(Tema.fuente(Font.PLAIN, 11));
        credito.setForeground(Tema.TEXTO_TENUE);

        add(informacion, BorderLayout.WEST);
        add(credito, BorderLayout.EAST);
    }

    /**
     * Cambia el texto informativo del lado izquierdo.
     *
     * @param texto el nuevo texto
     */
    public void setInformacion(String texto) {
        informacion.setText(texto);
    }
}
