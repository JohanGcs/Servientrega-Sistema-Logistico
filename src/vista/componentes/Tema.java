package vista.componentes;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.text.NumberFormat;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.InsetsUIResource;
import javax.swing.table.JTableHeader;
import javax.swing.text.JTextComponent;

import util.PaletaColores;

/**
 * Sistema de diseño de la interfaz moderna de Servientrega.
 *
 * <p>Reúne la paleta extendida (neutros, superficies y colores de estado), la
 * instalación de valores globales de {@link UIManager} y las fábricas que dan
 * estilo uniforme a tablas, campos de texto, combos y paneles con
 * desplazamiento. Se apoya en {@link PaletaColores} para los colores
 * corporativos y la tipografía, sin modificar sus constantes.</p>
 */
public final class Tema {

    /** Fondo general de la aplicación. */
    public static final Color FONDO = new Color(0xF3, 0xF5, 0xF8);

    /** Superficie de tarjetas y paneles de trabajo. */
    public static final Color SUPERFICIE = Color.WHITE;

    /** Color de bordes y divisores sutiles. */
    public static final Color BORDE = new Color(0xE2, 0xE7, 0xED);

    /** Color de texto principal. */
    public static final Color TEXTO = new Color(0x1F, 0x29, 0x37);

    /** Color de texto secundario para subtítulos y etiquetas. */
    public static final Color TEXTO_SECUNDARIO = new Color(0x5B, 0x67, 0x78);

    /** Color de texto tenue para pistas y créditos. */
    public static final Color TEXTO_TENUE = new Color(0x9A, 0xA3, 0xAF);

    /** Verde muy suave usado en selecciones y realces. */
    public static final Color VERDE_SUAVE = new Color(0xE6, 0xF5, 0xEC);

    /** Verde brillante usado como final del degradado del encabezado. */
    public static final Color VERDE_BRILLANTE = new Color(0x1F, 0xB8, 0x6A);

    /** Fondo de filas alternas en las tablas. */
    public static final Color FILA_ALTERNA = new Color(0xF9, 0xFA, 0xFB);

    /** Fondo de la cabecera de las tablas. */
    public static final Color CABECERA_TABLA = new Color(0xF6, 0xF8, 0xFA);

    /** Azul de acento para el estado en reparto. */
    public static final Color AZUL = new Color(0x25, 0x63, 0xEB);

    /** Radio de esquina estándar de tarjetas. */
    public static final int RADIO_TARJETA = 16;

    /** Radio de esquina estándar de botones y campos. */
    public static final int RADIO_CONTROL = 10;

    /** Indica si los valores globales ya fueron instalados. */
    private static boolean instalado;

    private Tema() {
    }

    /**
     * Instala una sola vez los valores globales de la interfaz: apariencia del
     * sistema operativo, tipografías, colores de selección y de diálogos. Es
     * idempotente y seguro de invocar desde cualquier vista antes de crear sus
     * componentes.
     */
    public static synchronized void instalar() {
        if (instalado) {
            return;
        }
        instalado = true;
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            return;
        }

        FontUIResource base = new FontUIResource(fuente(Font.PLAIN, 13));
        String[] clavesFuente = {
            "Label.font", "Button.font", "TextField.font", "TextArea.font",
            "PasswordField.font", "ComboBox.font", "List.font", "Table.font",
            "TableHeader.font", "TabbedPane.font", "OptionPane.messageFont",
            "OptionPane.buttonFont", "ToolTip.font", "CheckBox.font",
            "RadioButton.font", "TitledBorder.font"
        };
        for (String clave : clavesFuente) {
            UIManager.put(clave, base);
        }

        UIManager.put("OptionPane.background", new ColorUIResource(SUPERFICIE));
        UIManager.put("Panel.background", new ColorUIResource(SUPERFICIE));
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(TEXTO));
        UIManager.put("TextField.selectionBackground", new ColorUIResource(new Color(0xC6, 0xEB, 0xD5)));
        UIManager.put("TextArea.selectionBackground", new ColorUIResource(new Color(0xC6, 0xEB, 0xD5)));
        UIManager.put("TextField.selectionForeground", new ColorUIResource(TEXTO));
        UIManager.put("TextArea.selectionForeground", new ColorUIResource(TEXTO));
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(VERDE_SUAVE));
        UIManager.put("ComboBox.selectionForeground", new ColorUIResource(TEXTO));
        UIManager.put("List.selectionBackground", new ColorUIResource(VERDE_SUAVE));
        UIManager.put("List.selectionForeground", new ColorUIResource(TEXTO));
        UIManager.put("ToolTip.background", new ColorUIResource(TEXTO));
        UIManager.put("ToolTip.foreground", new ColorUIResource(Color.WHITE));
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(6, 10, 6, 10));
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
        UIManager.put("TabbedPane.contentBorderInsets", new InsetsUIResource(0, 0, 0, 0));
    }

    /**
     * Construye una fuente de la interfaz delegando en {@link PaletaColores}.
     *
     * @param estilo estilo de la fuente, por ejemplo {@link Font#BOLD}
     * @param tamano tamaño en puntos
     * @return la fuente solicitada con la familia corporativa o su respaldo
     */
    public static Font fuente(int estilo, int tamano) {
        return PaletaColores.fuente(estilo, tamano);
    }

    /**
     * Activa el suavizado de bordes y de texto sobre un contexto gráfico.
     *
     * @param g el contexto gráfico a configurar
     * @return el mismo contexto convertido a {@link Graphics2D}
     */
    public static Graphics2D suavizar(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g2;
    }

    /**
     * Devuelve un color con la opacidad indicada.
     *
     * @param color color base
     * @param alfa  opacidad entre 0 y 255
     * @return un nuevo color con la opacidad aplicada
     */
    public static Color conAlfa(Color color, int alfa) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alfa);
    }

    /**
     * Devuelve el color de fondo del chip de un estado de guía.
     *
     * @param estado nombre del estado tal como viaja en el protocolo
     * @return el color de fondo del chip
     */
    public static Color fondoEstado(String estado) {
        if (estado == null) {
            return BORDE;
        }
        switch (estado) {
            case "EN_BODEGA":
                return new Color(0xEE, 0xF0, 0xF4);
            case "EN_REPARTO":
                return new Color(0xDD, 0xE8, 0xFD);
            case "ENTREGADO":
                return new Color(0xDB, 0xF5, 0xE4);
            case "REPROGRAMADO":
                return new Color(0xFD, 0xF0, 0xD5);
            case "EN_CUSTODIA_DEVOLUCION":
                return new Color(0xFB, 0xE1, 0xDE);
            default:
                return BORDE;
        }
    }

    /**
     * Devuelve el color de texto del chip de un estado de guía.
     *
     * @param estado nombre del estado tal como viaja en el protocolo
     * @return el color de texto del chip
     */
    public static Color textoEstado(String estado) {
        if (estado == null) {
            return TEXTO_SECUNDARIO;
        }
        switch (estado) {
            case "EN_BODEGA":
                return new Color(0x47, 0x55, 0x69);
            case "EN_REPARTO":
                return new Color(0x1D, 0x4E, 0xD8);
            case "ENTREGADO":
                return PaletaColores.VERDE_OSCURO;
            case "REPROGRAMADO":
                return new Color(0xB4, 0x5F, 0x06);
            case "EN_CUSTODIA_DEVOLUCION":
                return PaletaColores.ROJO;
            default:
                return TEXTO_SECUNDARIO;
        }
    }

    /**
     * Convierte el nombre técnico de un estado en una etiqueta legible.
     *
     * @param estado nombre del estado tal como viaja en el protocolo
     * @return la etiqueta legible, o el texto original si no es un estado conocido
     */
    public static String etiquetaEstado(String estado) {
        if (estado == null) {
            return "";
        }
        switch (estado) {
            case "EN_BODEGA":
                return "En bodega";
            case "EN_REPARTO":
                return "En reparto";
            case "ENTREGADO":
                return "Entregado";
            case "REPROGRAMADO":
                return "Reprogramado";
            case "EN_CUSTODIA_DEVOLUCION":
                return "En custodia";
            default:
                return estado;
        }
    }

    /**
     * Convierte un identificador en mayúsculas con guiones bajos, como un motivo
     * de novedad, en un texto legible con mayúscula inicial.
     *
     * @param nombre identificador técnico, por ejemplo {@code DESTINATARIO_AUSENTE}
     * @return el texto legible, por ejemplo {@code Destinatario ausente}
     */
    public static String legible(String nombre) {
        if (nombre == null || nombre.isEmpty()) {
            return "";
        }
        String texto = nombre.replace('_', ' ').toLowerCase(Locale.ROOT);
        return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }

    /**
     * Da formato de moneda colombiana a un valor numérico expresado como texto.
     *
     * @param valor texto numérico, por ejemplo {@code 23400.0}
     * @return el valor con formato {@code $ 23.400}, o el texto original si no es numérico
     */
    public static String moneda(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            return "";
        }
        try {
            return moneda(Double.parseDouble(valor.trim()));
        } catch (NumberFormatException e) {
            return valor;
        }
    }

    /**
     * Da formato de moneda colombiana a un valor numérico.
     *
     * @param valor el valor a formatear
     * @return el valor con formato {@code $ 23.400}
     */
    public static String moneda(double valor) {
        NumberFormat formato = NumberFormat.getNumberInstance(new Locale("es", "CO"));
        formato.setMaximumFractionDigits(0);
        return "$ " + formato.format(valor);
    }

    /**
     * Da formato de miles a un número decimal con hasta dos decimales.
     *
     * @param valor el valor a formatear
     * @return el valor con separadores de miles
     */
    public static String numero(double valor) {
        NumberFormat formato = NumberFormat.getNumberInstance(new Locale("es", "CO"));
        formato.setMaximumFractionDigits(2);
        return formato.format(valor);
    }

    /**
     * Aplica el estilo moderno a una tabla: filas altas sin rejilla, selección
     * verde suave, cabecera plana y renderizador con chips de estado.
     *
     * @param tabla         la tabla a estilizar
     * @param columnaEstado índice de la columna de estado, o {@code -1} si no tiene
     * @param columnaMoneda índice de la columna de valores monetarios, o {@code -1} si no tiene
     */
    public static void estilizarTabla(JTable tabla, int columnaEstado, int columnaMoneda) {
        tabla.setRowHeight(38);
        tabla.setShowGrid(false);
        tabla.setShowHorizontalLines(false);
        tabla.setShowVerticalLines(false);
        tabla.setIntercellSpacing(new java.awt.Dimension(0, 0));
        tabla.setFillsViewportHeight(true);
        tabla.setBackground(SUPERFICIE);
        tabla.setForeground(TEXTO);
        tabla.setSelectionBackground(VERDE_SUAVE);
        tabla.setSelectionForeground(TEXTO);
        tabla.setFont(fuente(Font.PLAIN, 13));
        tabla.setBorder(BorderFactory.createEmptyBorder());

        JTableHeader cabecera = tabla.getTableHeader();
        cabecera.setReorderingAllowed(false);
        cabecera.setDefaultRenderer(new RenderizadorCabecera());
        cabecera.setPreferredSize(new java.awt.Dimension(0, 40));
        cabecera.setBackground(CABECERA_TABLA);

        RenderizadorModerno renderizador = new RenderizadorModerno(columnaEstado, columnaMoneda);
        for (int i = 0; i < tabla.getColumnCount(); i++) {
            tabla.getColumnModel().getColumn(i).setCellRenderer(renderizador);
            tabla.getColumnModel().getColumn(i).setPreferredWidth(i == 0 ? 190 : 120);
        }
    }

    /**
     * Envuelve un componente en un panel con desplazamiento sin bordes y con
     * barras de desplazamiento delgadas.
     *
     * @param vista el componente a envolver, normalmente una tabla
     * @return el panel con desplazamiento configurado
     */
    public static JScrollPane desplazable(java.awt.Component vista) {
        JScrollPane scroll = new JScrollPane(vista);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setViewportBorder(null);
        scroll.getViewport().setBackground(SUPERFICIE);
        scroll.setOpaque(false);
        scroll.getVerticalScrollBar().setUI(new BarraDesplazamientoUI());
        scroll.getHorizontalScrollBar().setUI(new BarraDesplazamientoUI());
        scroll.getVerticalScrollBar().setPreferredSize(new java.awt.Dimension(10, 0));
        scroll.getHorizontalScrollBar().setPreferredSize(new java.awt.Dimension(0, 10));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        if (vista instanceof JTable) {
            JLabel esquina = new JLabel();
            esquina.setOpaque(true);
            esquina.setBackground(CABECERA_TABLA);
            scroll.setCorner(JScrollPane.UPPER_RIGHT_CORNER, esquina);
        }
        return scroll;
    }

    /**
     * Aplica el estilo moderno a un campo de texto: fondo blanco, esquinas
     * redondeadas, relleno interno y borde verde cuando tiene el foco.
     *
     * @param campo el campo a estilizar
     */
    public static void estilizarCampo(JTextComponent campo) {
        campo.setFont(fuente(Font.PLAIN, 13));
        campo.setForeground(TEXTO);
        campo.setBackground(SUPERFICIE);
        campo.setCaretColor(PaletaColores.VERDE_PRINCIPAL);
        campo.setBorder(BorderFactory.createCompoundBorder(
                new BordeCampo(campo), BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        campo.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                campo.repaint();
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                campo.repaint();
            }
        });
    }

    /**
     * Crea el borde redondeado de un área con desplazamiento cuyo contenido es
     * un área de texto, resaltándolo cuando el área tiene el foco.
     *
     * @param scroll el panel con desplazamiento que contiene el área
     * @param area   el área de texto cuyo foco se vigila
     */
    public static void estilizarAreaDesplazable(JScrollPane scroll, JTextComponent area) {
        area.setFont(fuente(Font.PLAIN, 13));
        area.setForeground(TEXTO);
        area.setBackground(SUPERFICIE);
        area.setCaretColor(PaletaColores.VERDE_PRINCIPAL);
        area.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        scroll.setBorder(BorderFactory.createCompoundBorder(
                new BordeCampo(area), BorderFactory.createEmptyBorder(2, 2, 2, 2)));
        scroll.setViewportBorder(null);
        scroll.setBackground(SUPERFICIE);
        scroll.setOpaque(true);
        scroll.getViewport().setBackground(SUPERFICIE);
        scroll.getVerticalScrollBar().setUI(new BarraDesplazamientoUI());
        scroll.getVerticalScrollBar().setPreferredSize(new java.awt.Dimension(8, 0));
        area.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                scroll.repaint();
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                scroll.repaint();
            }
        });
    }

    /**
     * Aplica el estilo moderno a un combo: interfaz plana con flecha propia,
     * borde redondeado y elementos con relleno cómodo.
     *
     * @param combo el combo a estilizar
     */
    public static void estilizarCombo(JComboBox<?> combo) {
        combo.setUI(new ComboModernoUI());
        combo.setFont(fuente(Font.PLAIN, 13));
        combo.setForeground(TEXTO);
        combo.setBackground(SUPERFICIE);
        combo.setBorder(BorderFactory.createCompoundBorder(
                new BordeCampo(combo), BorderFactory.createEmptyBorder(3, 4, 3, 2)));
        combo.setPreferredSize(new java.awt.Dimension(combo.getPreferredSize().width, 36));
    }

    /**
     * Crea una etiqueta de formulario pequeña en texto secundario.
     *
     * @param texto el texto de la etiqueta
     * @return la etiqueta configurada
     */
    public static JLabel etiqueta(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(fuente(Font.BOLD, 12));
        etiqueta.setForeground(TEXTO_SECUNDARIO);
        return etiqueta;
    }

    /**
     * Crea un título de sección en negrita.
     *
     * @param texto  el texto del título
     * @param tamano tamaño de la fuente en puntos
     * @return la etiqueta configurada
     */
    public static JLabel titulo(String texto, int tamano) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(fuente(Font.BOLD, tamano));
        etiqueta.setForeground(TEXTO);
        return etiqueta;
    }

    /**
     * Crea un subtítulo descriptivo en texto secundario.
     *
     * @param texto el texto del subtítulo
     * @return la etiqueta configurada
     */
    public static JLabel subtitulo(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(fuente(Font.PLAIN, 12));
        etiqueta.setForeground(TEXTO_SECUNDARIO);
        return etiqueta;
    }

    /**
     * Crea un borde vacío con el mismo relleno en los cuatro lados.
     *
     * @param relleno el relleno en píxeles
     * @return el borde configurado
     */
    public static Border relleno(int relleno) {
        return BorderFactory.createEmptyBorder(relleno, relleno, relleno, relleno);
    }

    /**
     * Configura un renderizador de lista con relleno cómodo y texto legible para
     * combos cuyos elementos son constantes de enumeración.
     *
     * @param combo el combo cuyo renderizador se reemplaza
     */
    public static void renderizarEnumLegible(JComboBox<?> combo) {
        combo.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> lista, Object valor,
                    int indice, boolean seleccionado, boolean enfocado) {
                JLabel etiqueta = (JLabel) super.getListCellRendererComponent(
                        lista, valor, indice, seleccionado, enfocado);
                etiqueta.setText(valor == null ? "" : legible(valor.toString()));
                etiqueta.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
                return etiqueta;
            }
        });
    }

    /**
     * Configura un renderizador de lista que solo añade relleno cómodo a los
     * elementos, conservando su texto original.
     *
     * @param combo el combo cuyo renderizador se reemplaza
     */
    public static void renderizarConRelleno(JComboBox<?> combo) {
        combo.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> lista, Object valor,
                    int indice, boolean seleccionado, boolean enfocado) {
                JLabel etiqueta = (JLabel) super.getListCellRendererComponent(
                        lista, valor, indice, seleccionado, enfocado);
                etiqueta.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
                return etiqueta;
            }
        });
    }

    /**
     * Escapa los caracteres especiales de HTML de un texto proveniente de datos
     * del usuario para mostrarlo con seguridad en una etiqueta HTML.
     *
     * @param texto el texto a escapar
     * @return el texto escapado, nunca {@code null}
     */
    public static String html(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /**
     * Devuelve el relleno interno estándar de las tarjetas.
     *
     * @return los márgenes internos de una tarjeta
     */
    public static Insets rellenoTarjeta() {
        return new Insets(18, 20, 18, 20);
    }
}
