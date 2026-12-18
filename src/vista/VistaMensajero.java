package vista;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import controlador.ControladorCliente;
import modelo.MotivoNovedad;
import util.PaletaColores;
import util.UtilImagen;
import vista.componentes.BotonModerno;
import vista.componentes.EncabezadoApp;
import vista.componentes.Icono;
import vista.componentes.Insignia;
import vista.componentes.PanelTarjeta;
import vista.componentes.PiePagina;
import vista.componentes.Tema;

/**
 * Terminal de reparto del mensajero (Requisito 16). Esta "Terminal de Reparto -
 * Ultima Milla" lista las guías asignadas al mensajero que están actualmente en
 * estado {@code EN_REPARTO} y le permite refrescar esa lista desde el Servidor
 * Central, confirmar entregas y registrar novedades.
 *
 * <p>La interfaz sigue el sistema de diseño de {@link Tema}: encabezado con
 * degradado, la ruta asignada en una tarjeta con tabla moderna y estado vacío,
 * un panel lateral de acciones y un pie de página con el crédito de autoría.</p>
 *
 * <p>La vista es dueña de su propio {@link ControladorCliente} y nunca termina la
 * JVM ante un fallo de red; un {@code conectar()} fallido muestra un mensaje
 * amigable y la ventana sigue en ejecución (Requisitos 13.3, 16.8, 17.2).</p>
 */
public class VistaMensajero extends JFrame {

    /** Trama de solicitud que lista todas las guías conocidas por el Servidor Central. */
    private static final String FRAME_LISTAR_GUIAS = "LISTAR_GUIAS";

    /** Token de comando que marca una guía como entregada (Requisito 16.3). */
    private static final String COMANDO_ENTREGADO = "ENTREGADO";

    /** Token de comando que registra un evento de entrega fallida (Requisito 16.5). */
    private static final String COMANDO_NOVEDAD = "NOVEDAD";

    /** Separador de campos de nivel superior compartido con el protocolo de tramas. */
    private static final String SEPARADOR = "|";

    /** Prefijo de envoltura de éxito devuelto por el Servidor Central. */
    private static final String PREFIJO_OK = "OK";

    /** Prefijo de envoltura de error devuelto por el Servidor Central. */
    private static final String PREFIJO_ERROR = "ERROR";

    /** Estado cuyas guías pertenecen a la ruta asignada del mensajero (Req 16.2). */
    private static final String ESTADO_EN_REPARTO = "EN_REPARTO";

    /** Puerto del Servidor Central, mostrado en el indicador de conexión. */
    private static final int PUERTO = 5000;

    /** Índice de la columna {@code Numero Guia} en {@link #modeloRuta}. */
    private static final int COLUMNA_NUMERO_GUIA = 0;

    /** Índice de la columna {@code Estado} en {@link #modeloRuta}. */
    private static final int COLUMNA_ESTADO = 1;

    /** Índice de la columna {@code Flete} en {@link #modeloRuta}. */
    private static final int COLUMNA_FLETE = 5;

    /** Nombre de la tarjeta que muestra la tabla de ruta. */
    private static final String TARJETA_TABLA = "tabla";

    /** Nombre de la tarjeta que muestra el estado vacío. */
    private static final String TARJETA_VACIA = "vacia";

    /** Títulos de columna de la tabla de ruta asignada. */
    private static final String[] COLUMNAS = {
        "Numero Guia", "Estado", "Intentos", "Receptor", "Ciudad", "Flete"
    };

    /** Controlador de cliente compartido por cada acción de esta vista (Req 16.8). */
    private final ControladorCliente controlador = new ControladorCliente();

    /** Tabla de guías asignadas en estado {@code EN_REPARTO} (Req 16.2). */
    private JTable tablaRuta;

    /** Modelo de respaldo de {@link #tablaRuta}; nunca editable por el mensajero. */
    private DefaultTableModel modeloRuta;

    /** Selector de motivo que respalda el reporte de novedad (Requisito 16.4). */
    private JComboBox<MotivoNovedad> cmbMotivo;

    /** Observaciones de texto libre capturadas con una novedad (Requisito 16.4). */
    private JTextArea txtObservaciones;

    /** Encabezado con el indicador de conexión. */
    private EncabezadoApp encabezado;

    /** Pie de página con la hora de la última actualización. */
    private PiePagina piePagina;

    /** Contador de guías en la ruta. */
    private Insignia insigniaContador;

    /** Contenedor que alterna entre la tabla y el estado vacío. */
    private JPanel contenedorRuta;

    /** Número de la guía seleccionada mostrado en el panel lateral. */
    private JLabel lblSeleccion;

    /** Detalle de la guía seleccionada mostrado en el panel lateral. */
    private JLabel lblDetalleSeleccion;

    /**
     * Construye la terminal del mensajero, intenta conectar con el Servidor
     * Central y puebla la tabla de ruta asignada cuando la conexión tiene éxito.
     * Una conexión fallida muestra la explicación del controlador y deja la
     * ventana usable para que el mensajero pueda reintentar con
     * {@code Actualizar Ruta} (Requisitos 13.3, 16.8).
     */
    public VistaMensajero() {
        Tema.instalar();
        setTitle("Terminal de Reparto - Ultima Milla - Servientrega");
        setSize(1180, 760);
        setMinimumSize(new Dimension(980, 640));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        java.awt.Image iconoVentana = UtilImagen.cargarImagen("recursos/logo_servientrega.png", 64, 64);
        if (iconoVentana != null) {
            setIconImage(iconoVentana);
        }

        getContentPane().setBackground(Tema.FONDO);
        setLayout(new BorderLayout());
        add(construirEncabezado(), BorderLayout.NORTH);

        JPanel cuerpo = new JPanel(new BorderLayout(18, 0));
        cuerpo.setBackground(Tema.FONDO);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));
        cuerpo.add(construirPanelCentral(), BorderLayout.CENTER);
        cuerpo.add(construirPanelAcciones(), BorderLayout.EAST);
        add(cuerpo, BorderLayout.CENTER);

        piePagina = new PiePagina("Servientrega  ·  Terminal de reparto");
        add(piePagina, BorderLayout.SOUTH);

        mostrarEstadoRuta();

        if (!controlador.conectar()) {
            actualizarConexion();
            JOptionPane.showMessageDialog(
                    this,
                    controlador.getUltimoMensaje(),
                    "Conexion con el servidor",
                    JOptionPane.WARNING_MESSAGE);
        } else {
            actualizarRuta();
        }
        actualizarConexion();
    }

    /**
     * Construye el encabezado corporativo con degradado, el logo, el icono del
     * mensajero, el título {@code Terminal de Reparto} y el indicador de conexión
     * (Requisito 16.1). Las imágenes degradan a un respaldo cuando faltan.
     *
     * @return el panel de encabezado configurado
     */
    private JPanel construirEncabezado() {
        encabezado = new EncabezadoApp(
                "Terminal de Reparto",
                "Ultima milla  ·  Confirmacion de entregas y registro de novedades",
                "recursos/icono_mensajero.png");
        return encabezado;
    }

    /**
     * Construye la tarjeta central con la tabla de ruta asignada. La tabla es de
     * solo lectura, admite ordenar por columna, muestra el estado como chip y el
     * flete con formato de moneda. Cuando no hay guías se muestra un estado vacío.
     *
     * @return el panel central configurado
     */
    private JPanel construirPanelCentral() {
        PanelTarjeta tarjeta = new PanelTarjeta(new BorderLayout(0, 14));

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);
        JPanel textos = new JPanel(new BorderLayout(0, 2));
        textos.setOpaque(false);
        textos.add(Tema.titulo("Ruta asignada", 17), BorderLayout.NORTH);
        textos.add(Tema.subtitulo("Guias en reparto listas para entregar. Seleccione una fila para actuar."),
                BorderLayout.CENTER);
        cabecera.add(textos, BorderLayout.WEST);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        derecha.setOpaque(false);
        insigniaContador = new Insignia("0 guias", Tema.VERDE_SUAVE, PaletaColores.VERDE_OSCURO);
        BotonModerno botonActualizar = new BotonModerno("Actualizar ruta",
                BotonModerno.Variante.SECUNDARIO, Icono.Tipo.REFRESCAR);
        botonActualizar.setToolTipText("Volver a consultar la ruta en el servidor");
        botonActualizar.addActionListener(evento -> actualizarRuta());
        derecha.add(insigniaContador);
        derecha.add(botonActualizar);
        cabecera.add(derecha, BorderLayout.EAST);

        modeloRuta = new DefaultTableModel(COLUMNAS, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaRuta = new JTable(modeloRuta);
        tablaRuta.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaRuta.setAutoCreateRowSorter(true);
        Tema.estilizarTabla(tablaRuta, COLUMNA_ESTADO, COLUMNA_FLETE);
        tablaRuta.getSelectionModel().addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                actualizarSeleccion();
            }
        });

        contenedorRuta = new JPanel(new CardLayout());
        contenedorRuta.setOpaque(false);
        contenedorRuta.add(Tema.desplazable(tablaRuta), TARJETA_TABLA);
        contenedorRuta.add(construirEstadoVacio(), TARJETA_VACIA);

        tarjeta.add(cabecera, BorderLayout.NORTH);
        tarjeta.add(contenedorRuta, BorderLayout.CENTER);
        return tarjeta;
    }

    /**
     * Construye el mensaje de estado vacío que se muestra cuando la ruta no tiene
     * guías en reparto.
     *
     * @return el panel de estado vacío
     */
    private JPanel construirEstadoVacio() {
        JPanel vacio = new JPanel(new GridBagLayout());
        vacio.setBackground(Tema.SUPERFICIE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(4, 0, 4, 0);

        JLabel icono = new JLabel(new Icono(Icono.Tipo.CAMION, 54, Tema.TEXTO_TENUE));
        JLabel titulo = Tema.titulo("No hay guias en reparto", 16);
        JLabel texto = Tema.subtitulo("Cuando bodega despache una ruta a su nombre, las guias apareceran aqui.");
        texto.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridy = 0;
        vacio.add(icono, gbc);
        gbc.gridy = 1;
        gbc.insets = new Insets(14, 0, 2, 0);
        vacio.add(titulo, gbc);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 0, 0);
        vacio.add(texto, gbc);
        return vacio;
    }

    /**
     * Construye la columna lateral de acciones con la tarjeta de entrega
     * (Requisito 16.3) y la tarjeta de registro de novedades (Requisito 16.4).
     * Ambas acciones apuntan a la guía devuelta por {@link #guiaSeleccionada()}.
     *
     * @return el panel de acciones configurado
     */
    private JPanel construirPanelAcciones() {
        JPanel columna = new JPanel(new GridBagLayout());
        columna.setOpaque(false);
        columna.setPreferredSize(new Dimension(360, 0));

        PanelTarjeta tarjetaEntrega = new PanelTarjeta(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridy = 0;
        tarjetaEntrega.add(Tema.etiqueta("GUIA SELECCIONADA"), gbc);

        lblSeleccion = new JLabel("Ninguna");
        lblSeleccion.setFont(Tema.fuente(Font.BOLD, 22));
        lblSeleccion.setForeground(Tema.TEXTO);
        gbc.gridy = 1;
        gbc.insets = new Insets(4, 0, 2, 0);
        tarjetaEntrega.add(lblSeleccion, gbc);

        lblDetalleSeleccion = Tema.subtitulo("Seleccione una guia de la ruta");
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 14, 0);
        tarjetaEntrega.add(lblDetalleSeleccion, gbc);

        BotonModerno botonEntrega = new BotonModerno("Confirmar entrega exitosa",
                BotonModerno.Variante.PRIMARIO, Icono.Tipo.CHECK);
        botonEntrega.setToolTipText("Registrar que el paquete fue recibido");
        botonEntrega.addActionListener(evento -> confirmarEntrega());
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 0, 0);
        tarjetaEntrega.add(botonEntrega, gbc);

        GridBagConstraints col = new GridBagConstraints();
        col.gridx = 0;
        col.weightx = 1;
        col.fill = GridBagConstraints.HORIZONTAL;
        col.anchor = GridBagConstraints.NORTH;
        col.gridy = 0;
        columna.add(tarjetaEntrega, col);

        col.gridy = 1;
        col.weighty = 1;
        col.fill = GridBagConstraints.BOTH;
        col.insets = new Insets(16, 0, 0, 0);
        columna.add(construirPanelNovedad(), col);
        return columna;
    }

    /**
     * Construye la tarjeta {@code Registrar novedad} que contiene el selector
     * {@link MotivoNovedad}, el {@link JTextArea} de observaciones y el botón
     * {@code Registrar novedad} (Requisito 16.4). El botón dispara
     * {@link #registrarNovedad()} para la guía seleccionada.
     *
     * @return el panel de novedad configurado
     */
    private JPanel construirPanelNovedad() {
        PanelTarjeta panel = new PanelTarjeta(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridy = 0;
        panel.add(Tema.titulo("Registrar novedad", 15), gbc);
        gbc.gridy = 1;
        gbc.insets = new Insets(2, 0, 14, 0);
        panel.add(Tema.subtitulo("Reporte un intento de entrega fallido."), gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 6, 0);
        panel.add(Tema.etiqueta("MOTIVO"), gbc);

        cmbMotivo = new JComboBox<>(MotivoNovedad.values());
        Tema.estilizarCombo(cmbMotivo);
        Tema.renderizarEnumLegible(cmbMotivo);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 12, 0);
        panel.add(cmbMotivo, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 6, 0);
        panel.add(Tema.etiqueta("OBSERVACIONES"), gbc);

        txtObservaciones = new JTextArea(4, 24);
        txtObservaciones.setLineWrap(true);
        txtObservaciones.setWrapStyleWord(true);
        JScrollPane scrollObs = new JScrollPane(txtObservaciones);
        Tema.estilizarAreaDesplazable(scrollObs, txtObservaciones);
        gbc.gridy = 5;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 14, 0);
        panel.add(scrollObs, gbc);

        BotonModerno botonNovedad = new BotonModerno("Registrar novedad",
                BotonModerno.Variante.ADVERTENCIA, Icono.Tipo.ALERTA);
        botonNovedad.setToolTipText("Guardar la novedad para la guia seleccionada");
        botonNovedad.addActionListener(evento -> registrarNovedad());
        gbc.gridy = 6;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 0);
        panel.add(botonNovedad, gbc);

        return panel;
    }

    /**
     * Confirma una entrega exitosa para la guía seleccionada (Requisitos 16.3,
     * 16.7). Solicita el nombre y el documento del receptor, valida que ninguno
     * esté en blanco y, en caso de éxito, envía una trama {@code ENTREGADO}.
     * Cuando el servidor confirma, la guía abandona {@code EN_REPARTO} y la ruta
     * se refresca para que desaparezca de la tabla. Un diálogo cancelado aborta en
     * silencio; un campo vacío, una conexión perdida, un fallo de comunicación o
     * una envoltura {@code ERROR|...} se reportan mediante un {@link JOptionPane} y
     * no se envía nada (o el estado se deja sin cambios).
     */
    private void confirmarEntrega() {
        String numero = guiaSeleccionada();
        if (numero == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Seleccione una guia de la ruta.",
                    "Confirmar entrega",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextField campoNombre = new JTextField(20);
        JTextField campoDocumento = new JTextField(20);
        Tema.estilizarCampo(campoNombre);
        Tema.estilizarCampo(campoDocumento);
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(Tema.SUPERFICIE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 6, 0);
        formulario.add(Tema.etiqueta("NOMBRE DEL RECEPTOR"), gbc);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 12, 0);
        formulario.add(campoNombre, gbc);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 6, 0);
        formulario.add(Tema.etiqueta("DOCUMENTO DEL RECEPTOR"), gbc);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 0, 0);
        formulario.add(campoDocumento, gbc);

        int opcion = JOptionPane.showConfirmDialog(
                this,
                formulario,
                "Confirmar entrega de " + numero,
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (opcion != JOptionPane.OK_OPTION) {
            return;
        }

        String nombreReceptor = campoNombre.getText().trim();
        String documentoReceptor = campoDocumento.getText().trim();
        if (nombreReceptor.isEmpty() || documentoReceptor.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "El nombre y el documento del receptor son obligatorios.",
                    "Datos incompletos",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (nombreReceptor.matches("\\d+")) {
            JOptionPane.showMessageDialog(
                    this,
                    "El nombre del receptor no puede contener solo numeros.",
                    "Datos invalidos",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!documentoReceptor.matches("\\d{5,15}")) {
            JOptionPane.showMessageDialog(
                    this,
                    "El documento del receptor debe contener solo digitos (minimo 5, maximo 15).",
                    "Datos invalidos",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!controlador.isConectado()) {
            actualizarConexion();
            JOptionPane.showMessageDialog(
                    this,
                    "Sin conexion con el servidor. No es posible confirmar la entrega.",
                    "Conexion con el servidor",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String frame = COMANDO_ENTREGADO + SEPARADOR + numero
                + SEPARADOR + nombreReceptor.replace('|', ' ')
                + SEPARADOR + documentoReceptor.replace('|', ' ');

        String respuesta;
        try {
            respuesta = controlador.enviar(frame);
        } catch (RuntimeException ex) {
            actualizarConexion();
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Error de comunicacion",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (respuesta.startsWith(PREFIJO_OK + SEPARADOR)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Entrega confirmada para " + numero + ".",
                    "Entrega exitosa",
                    JOptionPane.INFORMATION_MESSAGE);
            actualizarRuta();
        } else {
            String detalle = respuesta.startsWith(PREFIJO_ERROR + SEPARADOR)
                    ? respuesta.substring((PREFIJO_ERROR + SEPARADOR).length())
                    : respuesta;
            JOptionPane.showMessageDialog(
                    this,
                    detalle,
                    "Error del servidor",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Registra un evento de entrega fallida para la guía seleccionada (Requisitos
     * 16.5, 16.6, 16.7). Requiere una guía seleccionada y observaciones no vacías;
     * de lo contrario un {@link JOptionPane} advierte y no se envía nada. En caso
     * de éxito envía una trama {@code NOVEDAD}, muestra de inmediato el estado
     * resultante ({@code REPROGRAMADO} o {@code EN_CUSTODIA_DEVOLUCION}) y el
     * conteo de intentos extraídos de la respuesta, y refresca la ruta para que
     * una guía que salió de {@code EN_REPARTO} desaparezca de la tabla. Una
     * conexión perdida, un fallo de comunicación o una envoltura {@code ERROR|...}
     * se reportan y dejan la tabla sin cambios.
     */
    private void registrarNovedad() {
        String numero = guiaSeleccionada();
        if (numero == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Seleccione una guia de la ruta.",
                    "Registrar novedad",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        MotivoNovedad motivo = (MotivoNovedad) cmbMotivo.getSelectedItem();
        String observaciones = txtObservaciones.getText();
        if (motivo == null || observaciones.trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Ingrese observaciones para registrar la novedad.",
                    "Datos incompletos",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (observaciones.replaceAll("\\s", "").length() < 5) {
            JOptionPane.showMessageDialog(
                    this,
                    "Las observaciones deben tener al menos 5 caracteres utiles.",
                    "Datos invalidos",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!controlador.isConectado()) {
            actualizarConexion();
            JOptionPane.showMessageDialog(
                    this,
                    "Sin conexion con el servidor. No es posible registrar la novedad.",
                    "Conexion con el servidor",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String frame = COMANDO_NOVEDAD + SEPARADOR + numero
                + SEPARADOR + motivo.name()
                + SEPARADOR + observaciones.replace('|', ' ');

        String respuesta;
        try {
            respuesta = controlador.enviar(frame);
        } catch (RuntimeException ex) {
            actualizarConexion();
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Error de comunicacion",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (respuesta.startsWith(PREFIJO_OK + SEPARADOR)) {
            String[] campos = respuesta.split("\\|", -1);
            String estado = campos.length > 2 ? campos[2] : "(desconocido)";
            String intentos = campos.length > 3 ? campos[3] : "?";
            JOptionPane.showMessageDialog(
                    this,
                    "Novedad registrada. Estado resultante: " + estado
                            + " (intentos: " + intentos + ").",
                    "Novedad registrada",
                    JOptionPane.INFORMATION_MESSAGE);
            txtObservaciones.setText("");
            actualizarRuta();
        } else {
            String detalle = respuesta.startsWith(PREFIJO_ERROR + SEPARADOR)
                    ? respuesta.substring((PREFIJO_ERROR + SEPARADOR).length())
                    : respuesta;
            JOptionPane.showMessageDialog(
                    this,
                    detalle,
                    "Error del servidor",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Refresca la tabla de ruta asignada desde el Servidor Central (Req 16.2).
     * Emite {@code LISTAR_GUIAS}, conserva solo las filas en estado
     * {@code EN_REPARTO} y reemplaza el contenido de la tabla. Un fallo de
     * comunicación o una envoltura {@code ERROR|...} se reportan mediante un
     * {@link JOptionPane} y dejan la tabla sin cambios.
     */
    private void actualizarRuta() {

        if (!controlador.isConectado() && !controlador.conectar()) {
            actualizarConexion();
            JOptionPane.showMessageDialog(
                    this,
                    "Sin conexion con el servidor. No es posible actualizar la ruta.",
                    "Conexion con el servidor",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        actualizarConexion();

        String respuesta;
        try {
            respuesta = controlador.enviar(FRAME_LISTAR_GUIAS);
        } catch (RuntimeException ex) {
            actualizarConexion();
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Error de comunicacion",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String[] sobre = respuesta.split("\\|", 2);
        if (sobre.length < 1 || !PREFIJO_OK.equals(sobre[0])) {
            String detalle = respuesta.startsWith(PREFIJO_ERROR + "|")
                    ? respuesta.substring((PREFIJO_ERROR + "|").length())
                    : respuesta;
            JOptionPane.showMessageDialog(
                    this,
                    detalle,
                    "Error del servidor",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String carga = sobre.length == 2 ? sobre[1] : "";
        modeloRuta.setRowCount(0);

        if (!carga.isEmpty()) {
            String[] filas = carga.split(";");
            for (String fila : filas) {
                if (fila.isEmpty()) {
                    continue;
                }
                String[] columnas = fila.split("\\^");
                if (columnas.length < 6) {
                    continue;
                }
                if (!ESTADO_EN_REPARTO.equals(columnas[1])) {
                    continue;
                }
                modeloRuta.addRow(new Object[] {
                    columnas[0],
                    columnas[1],
                    columnas[2],
                    columnas[3],
                    columnas[4],
                    columnas[5]
                });
            }
        }

        mostrarEstadoRuta();
        piePagina.setInformacion("Servientrega  ·  Terminal de reparto  ·  Ruta actualizada a las "
                + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    /**
     * Actualiza el contador de guías y alterna entre la tabla y el estado vacío
     * según el número de filas de la ruta.
     */
    private void mostrarEstadoRuta() {
        int total = modeloRuta.getRowCount();
        insigniaContador.setTexto(total + (total == 1 ? " guia" : " guias"));
        CardLayout tarjetas = (CardLayout) contenedorRuta.getLayout();
        tarjetas.show(contenedorRuta, total == 0 ? TARJETA_VACIA : TARJETA_TABLA);
        actualizarSeleccion();
    }

    /**
     * Refleja en el panel lateral la guía actualmente seleccionada, con su
     * receptor y ciudad.
     */
    private void actualizarSeleccion() {
        String numero = guiaSeleccionada();
        if (numero == null) {
            lblSeleccion.setText("Ninguna");
            lblDetalleSeleccion.setText("Seleccione una guia de la ruta");
            return;
        }
        int filaModelo = tablaRuta.convertRowIndexToModel(tablaRuta.getSelectedRow());
        Object receptor = modeloRuta.getValueAt(filaModelo, 3);
        Object ciudad = modeloRuta.getValueAt(filaModelo, 4);
        lblSeleccion.setText(numero);
        lblDetalleSeleccion.setText((receptor == null ? "" : receptor) + "  ·  "
                + (ciudad == null ? "" : ciudad));
    }

    /**
     * Actualiza el indicador de conexión del encabezado según el estado del
     * controlador.
     */
    private void actualizarConexion() {
        if (encabezado == null) {
            return;
        }
        boolean conectado = controlador.isConectado();
        encabezado.setConexion(conectado, conectado ? "Conectado :" + PUERTO : "Sin conexion");
    }

    /**
     * Devuelve el {@code Numero Guia} de la fila de ruta actualmente
     * seleccionada, o {@code null} cuando no hay ninguna fila seleccionada. Se usa
     * para apuntar a la guía en las acciones {@code ENTREGADO} y {@code NOVEDAD}.
     *
     * @return el número de guía seleccionado, o {@code null} cuando no hay selección
     */
    private String guiaSeleccionada() {
        int fila = tablaRuta.getSelectedRow();
        if (fila < 0) {
            return null;
        }
        int filaModelo = tablaRuta.convertRowIndexToModel(fila);
        Object valor = modeloRuta.getValueAt(filaModelo, COLUMNA_NUMERO_GUIA);
        return valor == null ? null : valor.toString();
    }
}
