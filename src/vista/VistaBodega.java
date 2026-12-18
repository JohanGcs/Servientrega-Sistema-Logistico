package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import controlador.ControladorCliente;
import util.PaletaColores;
import util.UtilImagen;
import vista.componentes.BotonModerno;
import vista.componentes.EncabezadoApp;
import vista.componentes.Icono;
import vista.componentes.Insignia;
import vista.componentes.PanelAjustable;
import vista.componentes.PanelTarjeta;
import vista.componentes.PestanasModernasUI;
import vista.componentes.PiePagina;
import vista.componentes.TarjetaIndicador;
import vista.componentes.Tema;

/**
 * Estación de trabajo de bodega y despacho (Requisito 15).
 *
 * <p>Esta vista Swing se lanza desde {@code principal.MainBodega} (Requisitos 15.10,
 * 17.2). Presenta un encabezado con degradado corporativo, el logo, el título
 * {@code Portal Operativo de Bodega y Despacho} y un indicador de conexión
 * {@code Conectado :5000} cuando {@link ControladorCliente#conectar()} tiene éxito
 * (Requisito 15.1), y aloja un {@link JTabbedPane} con las tres pestañas
 * operativas: recepción ({@code construirTabRecepcion()}, Requisitos 15.2–15.5),
 * despacho ({@code construirTabDespacho()}, Requisitos 15.6, 15.7) y trazabilidad
 * ({@code construirTabTrazabilidad()}, Requisitos 15.8, 15.9).</p>
 *
 * <p>La interfaz sigue el sistema de diseño de {@link Tema}: tarjetas
 * redondeadas, tablas con chips de estado, indicadores clave, búsqueda en vivo
 * y un pie de página con el crédito de autoría.</p>
 *
 * <p>La vista posee su propio {@link ControladorCliente} y nunca termina la JVM
 * ante un fallo de red: si {@code conectar()} falla al abrir, muestra un
 * {@link JOptionPane} y mantiene la ventana en uso; los botones {@code Actualizar}
 * reintentan la conexión, permitiendo iniciar el servidor después de la ventana
 * (Requisitos 13.1, 13.2, 13.3, 17.1).</p>
 */
public class VistaBodega extends JFrame {

    /** Puerto del Servidor Central, mostrado en el indicador de conexión. */
    private static final int PUERTO = 5000;

    /** Índice de la columna de estado en las tablas de guías. */
    private static final int COLUMNA_ESTADO = 1;

    /** Índice de la columna de flete en las tablas de guías. */
    private static final int COLUMNA_FLETE = 5;

    /** Títulos de columna de las tablas de guías. */
    private static final String[] COLUMNAS_GUIAS = {
        "Numero Guia", "Estado", "Intentos", "Receptor", "Ciudad", "Flete"
    };

    /** Controlador de comunicación con el Servidor Central (Requisitos 12, 13). */
    private final ControladorCliente controlador = new ControladorCliente();

    /** Contenedor de las tres pestañas operativas. */
    private JTabbedPane pestanas;

    /** Encabezado con el indicador de conexión (Requisito 15.1). */
    private EncabezadoApp encabezado;

    /** Pie de página con información de la última actualización. */
    private PiePagina piePagina;

    /** Sección Remitente (Cliente). */
    private JTextField txtCliCedula;
    private JTextField txtCliNombre;
    private JTextField txtCliTelefono;
    private JTextField txtCliCorreo;
    private JTextField txtCliDireccion;

    /** Sección Destinatario. */
    private JTextField txtDesNombre;
    private JTextField txtDesDireccion;
    private JTextField txtDesBarrio;
    private JTextField txtDesCiudad;
    private JTextField txtDesTelefono;

    /** Sección Paquete. */
    private JTextField txtPesoKg;
    private JTextField txtAltoCm;
    private JTextField txtAnchoCm;
    private JTextField txtLargoCm;
    private JTextField txtValorDeclarado;
    private JTextField txtDescripcion;

    /** Previsualización en vivo de volumen y flete (Requisito 15.3). */
    private JLabel lblPreviewVolumen;
    private JLabel lblPreviewFlete;

    /** Tabla multiselección de guías en EN_BODEGA/REPROGRAMADO (Requisito 15.6). */
    private JTable tablaDespacho;
    /** Modelo de respaldo, no editable, de {@link #tablaDespacho}. */
    private DefaultTableModel modeloDespacho;
    /** Combo de mensajeros disponibles para asignar a la ruta (Requisito 15.6). */
    private JComboBox<ItemMensajero> cmbMensajeros;
    /** Zona urbana de la ruta a despachar (Requisito 15.6). */
    private JTextField txtZona;
    /** Contador de guías listas para despacho. */
    private Insignia insigniaDespacho;
    /** Número de guías seleccionadas para la ruta. */
    private JLabel lblSeleccionadas;

    /** Tabla maestra con todas las guías del inventario, coloreada por estado (Requisito 15.8). */
    private JTable tablaTrazabilidad;
    /** Modelo de respaldo, no editable, de {@link #tablaTrazabilidad}. */
    private DefaultTableModel modeloTrazabilidad;
    /** Ordenador y filtro de la tabla maestra. */
    private TableRowSorter<DefaultTableModel> ordenadorTrazabilidad;
    /** Campo de búsqueda en vivo del inventario. */
    private JTextField txtBuscar;
    /** Tabla inferior con el historial cronológico de novedades (Requisito 15.9). */
    private JTable tablaHistorial;
    /** Modelo de respaldo, no editable, de {@link #tablaHistorial}. */
    private DefaultTableModel modeloHistorial;
    /** Resumen de la guía seleccionada: estado, intentos, flete, destinatario y dirección. */
    private JLabel lblDetalleGuia;

    /** Indicadores clave del inventario. */
    private TarjetaIndicador kpiTotal;
    private TarjetaIndicador kpiBodega;
    private TarjetaIndicador kpiReparto;
    private TarjetaIndicador kpiEntregadas;
    private TarjetaIndicador kpiNovedad;

    /**
     * Construye la ventana de la estación de bodega: título, dimensiones, operación
     * de cierre y la interfaz completa. Intenta conectar con el Servidor Central y
     * refleja el resultado en el indicador de conexión. Si la conexión falla, informa
     * mediante un {@link JOptionPane} pero mantiene la ventana en ejecución para no
     * interrumpir al operador: el operador puede iniciar el Servidor Central y volver
     * a conectar con los botones {@code Actualizar} (Requisitos 13.2, 13.3).
     */
    public VistaBodega() {
        Tema.instalar();
        setTitle("Portal Operativo de Bodega y Despacho - Servientrega");
        setSize(1280, 820);
        setMinimumSize(new Dimension(1040, 680));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        java.awt.Image iconoVentana = UtilImagen.cargarImagen("recursos/logo_servientrega.png", 64, 64);
        if (iconoVentana != null) {
            setIconImage(iconoVentana);
        }

        construirInterfaz();

        boolean conectado = controlador.conectar();
        actualizarIndicadorConexion();
        if (conectado) {
            cargarDespacho();
            refrescarInventario();
        }
        if (!conectado) {
            JOptionPane.showMessageDialog(
                    this,
                    controlador.getUltimoMensaje(),
                    "Servidor no disponible",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Ensambla el encabezado en la zona norte, el {@link JTabbedPane} en el centro
     * y el pie de página en la zona sur.
     */
    private void construirInterfaz() {
        getContentPane().setBackground(Tema.FONDO);
        setLayout(new BorderLayout());

        add(construirEncabezado(), BorderLayout.NORTH);

        pestanas = new JTabbedPane();
        pestanas.setUI(new PestanasModernasUI());
        pestanas.setFont(Tema.fuente(Font.PLAIN, 13));
        pestanas.addTab("Recepcion y registro", construirTabRecepcion());
        pestanas.addTab("Asignacion y despacho", construirTabDespacho());
        pestanas.addTab("Trazabilidad e inventario", construirTabTrazabilidad());
        add(pestanas, BorderLayout.CENTER);

        piePagina = new PiePagina("Servientrega  ·  Portal de bodega y despacho");
        add(piePagina, BorderLayout.SOUTH);
    }

    /**
     * Construye el encabezado corporativo con degradado: a la izquierda el logo y
     * el icono de bodega en mosaicos blancos junto al título y su subtítulo; a la
     * derecha el indicador de conexión (Requisitos 14.6, 15.1).
     *
     * @return el panel de encabezado completamente construido
     */
    private JPanel construirEncabezado() {
        encabezado = new EncabezadoApp(
                "Portal Operativo de Bodega y Despacho",
                "Recepcion de paquetes, despacho de rutas y trazabilidad de guias",
                "recursos/icono_bodega.png");
        return encabezado;
    }

    /**
     * Actualiza el indicador de conexión según el estado del controlador:
     * {@code Conectado :5000} cuando hay conexión activa, o {@code Sin conexion}
     * cuando no la hay (Requisito 15.1).
     */
    private void actualizarIndicadorConexion() {
        boolean conectado = controlador.isConectado();
        encabezado.setConexion(conectado, conectado ? "Conectado :" + PUERTO : "Sin conexion");
    }

    /**
     * Crea el panel base de una pestaña con el fondo general y su margen.
     *
     * @param distribucion el gestor de distribución del panel
     * @return el panel base
     */
    private JPanel panelPestana(java.awt.LayoutManager distribucion) {
        JPanel panel = new JPanel(distribucion);
        panel.setBackground(Tema.FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));
        return panel;
    }

    /**
     * Crea la cabecera de una tarjeta con título, subtítulo y un componente
     * opcional alineado a la derecha.
     *
     * @param titulo    el título de la tarjeta
     * @param subtitulo la descripción breve
     * @param derecha   el componente de la derecha, o {@code null}
     * @return el panel de cabecera
     */
    private JPanel cabeceraTarjeta(String titulo, String subtitulo, JComponent derecha) {
        JPanel cabecera = new JPanel(new BorderLayout(12, 0));
        cabecera.setOpaque(false);
        JPanel textos = new JPanel(new BorderLayout(0, 2));
        textos.setOpaque(false);
        textos.add(Tema.titulo(titulo, 16), BorderLayout.NORTH);
        textos.add(Tema.subtitulo(subtitulo), BorderLayout.CENTER);
        cabecera.add(textos, BorderLayout.CENTER);
        if (derecha != null) {
            cabecera.add(derecha, BorderLayout.EAST);
        }
        return cabecera;
    }

    /**
     * Crea un campo de texto con el estilo moderno.
     *
     * @return el campo de texto configurado
     */
    private JTextField nuevoCampo() {
        JTextField campo = new JTextField(12);
        Tema.estilizarCampo(campo);
        return campo;
    }

    /**
     * Construye la pestaña de recepción y registro de guías (Requisitos 15.2–15.5).
     *
     * <p>Presenta un formulario dividido en tres tarjetas —Remitente, Destinatario y
     * Paquete—. Los campos numéricos del paquete llevan un {@link DocumentListener}
     * que recalcula en vivo el volumen ({@code alto*ancho*largo}) y el flete
     * estimado ({@code 8500 + 1200*peso + 0.01*valorDeclarado}) y los muestra en la
     * tarjeta de resumen antes de enviar (Requisito 15.3). El botón
     * {@code Registrar guia en bodega} valida los campos obligatorios, muestra un
     * {@link JOptionPane} y no envía nada cuando faltan (Requisito 15.5), y en caso
     * contrario envía {@code REGISTRAR_PAQUETE} y refresca el inventario
     * (Requisito 15.4).</p>
     *
     * @return el panel completo de la pestaña de recepción
     */
    private JComponent construirTabRecepcion() {
        txtCliCedula = nuevoCampo();
        txtCliNombre = nuevoCampo();
        txtCliTelefono = nuevoCampo();
        txtCliCorreo = nuevoCampo();
        txtCliDireccion = nuevoCampo();

        txtDesNombre = nuevoCampo();
        txtDesDireccion = nuevoCampo();
        txtDesBarrio = nuevoCampo();
        txtDesCiudad = nuevoCampo();
        txtDesTelefono = nuevoCampo();

        txtPesoKg = nuevoCampo();
        txtAltoCm = nuevoCampo();
        txtAnchoCm = nuevoCampo();
        txtLargoCm = nuevoCampo();
        txtValorDeclarado = nuevoCampo();
        txtDescripcion = nuevoCampo();

        PanelAjustable panel = new PanelAjustable(new BorderLayout(0, 12));
        panel.setBackground(Tema.FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 24, 12, 24));

        JPanel cabecera = new JPanel(new BorderLayout(0, 2));
        cabecera.setOpaque(false);
        cabecera.add(Tema.titulo("Registrar nueva guia", 19), BorderLayout.NORTH);
        cabecera.add(Tema.subtitulo("Complete los datos del remitente, el destinatario y el paquete. "
                + "El volumen y el flete se calculan en tiempo real."), BorderLayout.CENTER);
        panel.add(cabecera, BorderLayout.NORTH);

        JPanel secciones = new JPanel(new GridLayout(1, 3, 16, 0));
        secciones.setOpaque(false);

        secciones.add(construirSeccionFormulario("1", "Remitente", "Cliente que envia el paquete",
                Icono.Tipo.USUARIO, new String[] {
                    "Cedula", "Nombre completo", "Telefono", "Correo electronico", "Direccion de facturacion"
                }, new JComponent[] {
                    txtCliCedula, txtCliNombre, txtCliTelefono, txtCliCorreo, txtCliDireccion
                }));

        secciones.add(construirSeccionFormulario("2", "Destinatario", "Quien recibe el paquete",
                Icono.Tipo.UBICACION, new String[] {
                    "Nombre del receptor", "Direccion", "Barrio", "Ciudad", "Telefono"
                }, new JComponent[] {
                    txtDesNombre, txtDesDireccion, txtDesBarrio, txtDesCiudad, txtDesTelefono
                }));

        JPanel dimensiones = new JPanel(new GridLayout(1, 3, 8, 0));
        dimensiones.setOpaque(false);
        dimensiones.add(campoConEtiquetaInterna("Alto", txtAltoCm));
        dimensiones.add(campoConEtiquetaInterna("Ancho", txtAnchoCm));
        dimensiones.add(campoConEtiquetaInterna("Largo", txtLargoCm));

        secciones.add(construirSeccionFormulario("3", "Paquete", "Peso, medidas y valor declarado",
                Icono.Tipo.CAJA, new String[] {
                    "Peso (Kg)", "Dimensiones (cm)", "Valor declarado (COP)", "Descripcion del contenido"
                }, new JComponent[] {
                    txtPesoKg, dimensiones, txtValorDeclarado, txtDescripcion
                }));

        panel.add(secciones, BorderLayout.CENTER);
        panel.add(construirResumenRecepcion(), BorderLayout.SOUTH);

        DocumentListener oyente = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                actualizarPrevisualizacion();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                actualizarPrevisualizacion();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                actualizarPrevisualizacion();
            }
        };
        txtPesoKg.getDocument().addDocumentListener(oyente);
        txtAltoCm.getDocument().addDocumentListener(oyente);
        txtAnchoCm.getDocument().addDocumentListener(oyente);
        txtLargoCm.getDocument().addDocumentListener(oyente);
        txtValorDeclarado.getDocument().addDocumentListener(oyente);
        actualizarPrevisualizacion();

        JScrollPane scroll = Tema.desplazable(panel);
        scroll.getViewport().setBackground(Tema.FONDO);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        return scroll;
    }

    /**
     * Construye la tarjeta de resumen con la previsualización del volumen y el
     * flete estimado y los botones de limpiar y registrar.
     *
     * @return la tarjeta de resumen
     */
    private JPanel construirResumenRecepcion() {
        PanelTarjeta resumen = new PanelTarjeta(new BorderLayout(24, 0), new Insets(12, 22, 12, 22));

        lblPreviewVolumen = new JLabel();
        lblPreviewVolumen.setFont(Tema.fuente(Font.BOLD, 20));
        lblPreviewVolumen.setForeground(Tema.TEXTO);
        lblPreviewFlete = new JLabel();
        lblPreviewFlete.setFont(Tema.fuente(Font.BOLD, 20));
        lblPreviewFlete.setForeground(PaletaColores.VERDE_OSCURO);

        JPanel metricas = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        metricas.setOpaque(false);
        metricas.add(bloqueMetrica("VOLUMEN", lblPreviewVolumen));
        JPanel separador = new JPanel();
        separador.setBackground(Tema.BORDE);
        separador.setPreferredSize(new Dimension(1, 44));
        JPanel margenSeparador = new JPanel(new FlowLayout(FlowLayout.CENTER, 28, 0));
        margenSeparador.setOpaque(false);
        margenSeparador.add(separador);
        metricas.add(margenSeparador);
        metricas.add(bloqueMetrica("FLETE ESTIMADO", lblPreviewFlete));

        JLabel tarifa = Tema.subtitulo("Tarifa: $ 8.500 base + $ 1.200 por kg + 1% del valor declarado");
        tarifa.setForeground(Tema.TEXTO_TENUE);
        JPanel izquierda = new JPanel(new BorderLayout(0, 8));
        izquierda.setOpaque(false);
        izquierda.add(metricas, BorderLayout.CENTER);
        izquierda.add(tarifa, BorderLayout.SOUTH);

        BotonModerno botonLimpiar = new BotonModerno("Limpiar", BotonModerno.Variante.SECUNDARIO);
        botonLimpiar.setToolTipText("Vaciar todos los campos del formulario");
        botonLimpiar.addActionListener(e -> limpiarFormularioRecepcion());
        BotonModerno botonRegistrar = new BotonModerno("Registrar guia en bodega",
                BotonModerno.Variante.PRIMARIO, Icono.Tipo.MAS);
        botonRegistrar.setToolTipText("Validar y registrar la guia en el servidor");
        botonRegistrar.addActionListener(e -> registrarGuiaEnBodega());

        JPanel botones = new JPanel(new GridBagLayout());
        botones.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 10, 0, 0);
        botones.add(botonLimpiar, gbc);
        botones.add(botonRegistrar, gbc);

        resumen.add(izquierda, BorderLayout.CENTER);
        resumen.add(botones, BorderLayout.EAST);
        return resumen;
    }

    /**
     * Crea un bloque de métrica con una etiqueta pequeña sobre un valor grande.
     *
     * @param titulo la etiqueta de la métrica
     * @param valor  la etiqueta del valor
     * @return el bloque de métrica
     */
    private JPanel bloqueMetrica(String titulo, JLabel valor) {
        JPanel bloque = new JPanel(new BorderLayout(0, 2));
        bloque.setOpaque(false);
        bloque.add(Tema.etiqueta(titulo), BorderLayout.NORTH);
        bloque.add(valor, BorderLayout.CENTER);
        return bloque;
    }

    /**
     * Agrupa un campo con una etiqueta diminuta encima, usado para las tres
     * dimensiones del paquete en una sola fila.
     *
     * @param texto la etiqueta del campo
     * @param campo el campo de texto
     * @return el panel con la etiqueta y el campo
     */
    private JPanel campoConEtiquetaInterna(String texto, JTextField campo) {
        JPanel panel = new JPanel(new BorderLayout(0, 3));
        panel.setOpaque(false);
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(Tema.fuente(Font.PLAIN, 11));
        etiqueta.setForeground(Tema.TEXTO_TENUE);
        panel.add(etiqueta, BorderLayout.NORTH);
        panel.add(campo, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Construye una tarjeta del formulario con un encabezado numerado, una
     * etiqueta por campo y su componente de entrada debajo.
     *
     * @param numero    el número del paso mostrado en el encabezado
     * @param titulo    el título de la sección
     * @param subtitulo la descripción breve de la sección
     * @param icono     el icono de la sección
     * @param etiquetas los textos de las etiquetas, en orden
     * @param campos    los componentes de entrada asociados, en el mismo orden
     * @return la tarjeta de la sección
     */
    private JPanel construirSeccionFormulario(String numero, String titulo, String subtitulo,
            Icono.Tipo icono, String[] etiquetas, JComponent[] campos) {
        PanelTarjeta seccion = new PanelTarjeta(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        JPanel cabecera = new JPanel(new BorderLayout(12, 0));
        cabecera.setOpaque(false);
        JLabel burbuja = new JLabel(new Icono(icono, 18, PaletaColores.VERDE_PRINCIPAL)) {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = Tema.suavizar(g.create());
                g2.setColor(Tema.VERDE_SUAVE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        burbuja.setPreferredSize(new Dimension(40, 40));
        burbuja.setHorizontalAlignment(JLabel.CENTER);
        JPanel textos = new JPanel(new BorderLayout(0, 1));
        textos.setOpaque(false);
        JLabel lblTitulo = Tema.titulo(titulo, 15);
        JLabel lblPaso = new JLabel("PASO " + numero);
        lblPaso.setFont(Tema.fuente(Font.BOLD, 10));
        lblPaso.setForeground(PaletaColores.VERDE_PRINCIPAL);
        textos.add(lblPaso, BorderLayout.NORTH);
        textos.add(lblTitulo, BorderLayout.CENTER);
        textos.add(Tema.subtitulo(subtitulo), BorderLayout.SOUTH);
        cabecera.add(burbuja, BorderLayout.WEST);
        cabecera.add(textos, BorderLayout.CENTER);

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 4, 0);
        seccion.add(cabecera, gbc);

        int fila = 1;
        for (int i = 0; i < campos.length; i++) {
            gbc.gridy = fila++;
            gbc.insets = new Insets(8, 0, 4, 0);
            seccion.add(Tema.etiqueta(etiquetas[i].toUpperCase(Locale.ROOT)), gbc);
            gbc.gridy = fila++;
            gbc.insets = new Insets(0, 0, 0, 0);
            seccion.add(campos[i], gbc);
        }

        gbc.gridy = fila;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        seccion.add(new JLabel(), gbc);
        return seccion;
    }

    /**
     * Recalcula y muestra la previsualización en vivo del volumen y el flete
     * estimado a partir de los campos numéricos del paquete (Requisito 15.3).
     *
     * <p>El volumen es {@code alto*ancho*largo} y el flete estimado es
     * {@code 8500 + 1200*peso + 0.01*valorDeclarado}, la misma fórmula que aplica
     * el modelo {@code Guia}. Los campos se interpretan de forma defensiva con
     * {@link #parseOrZero(JTextField)}, de modo que un campo vacío o no numérico
     * cuenta como {@code 0.0} y nunca lanza una excepción mientras se escribe.</p>
     */
    private void actualizarPrevisualizacion() {
        double peso = parseOrZero(txtPesoKg);
        double alto = parseOrZero(txtAltoCm);
        double ancho = parseOrZero(txtAnchoCm);
        double largo = parseOrZero(txtLargoCm);
        double valorDeclarado = parseOrZero(txtValorDeclarado);

        double volumen = alto * ancho * largo;
        double flete = 8500.0 + 1200.0 * peso + 0.01 * valorDeclarado;

        lblPreviewVolumen.setText(Tema.numero(volumen) + " cm\u00B3");
        lblPreviewFlete.setText(Tema.moneda(flete) + " COP");
    }

    /**
     * Interpreta de forma defensiva el contenido de un campo como {@code double},
     * devolviendo {@code 0.0} cuando el campo está vacío o no es numérico, para que
     * la previsualización en vivo nunca lance una excepción (Requisito 15.3).
     *
     * @param campo el campo de texto a interpretar
     * @return el valor numérico del campo, o {@code 0.0} si no puede interpretarse
     */
    private double parseOrZero(JTextField campo) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        if (texto.isEmpty()) {
            return 0.0;
        }
        try {
            return Double.parseDouble(texto);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    /**
     * Valida y envía el registro de la guía al Servidor Central
     * (Requisitos 15.4, 15.5).
     *
     * <p>Primero verifica que los campos obligatorios no estén vacíos y que los
     * cinco campos numéricos se interpreten como {@code double}; ante cualquier
     * fallo muestra un {@link JOptionPane} de validación y no envía nada
     * (Requisito 15.5). Si la conexión no está activa también avisa y regresa. En
     * caso válido arma la trama {@code REGISTRAR_PAQUETE} con los 16 campos en el
     * orden exacto que espera el servidor, la envía dentro de un bloque
     * {@code try/catch} (mostrando un error de comunicación si falla), e interpreta
     * la respuesta: {@code OK|numeroGuia|flete} confirma el registro, limpia el
     * formulario y refresca el inventario; {@code ERROR|mensaje} muestra el error.</p>
     */
    private void registrarGuiaEnBodega() {

        if (!validarDigitos(txtCliCedula, "La cedula del remitente")) {
            return;
        }
        if (!validarTexto(txtCliNombre, "El nombre del remitente")) {
            return;
        }
        if (!validarDigitos(txtCliTelefono, "El telefono del remitente")) {
            return;
        }
        if (!validarCorreo(txtCliCorreo, "El correo del remitente")) {
            return;
        }
        if (!validarTexto(txtDesNombre, "El nombre del receptor")) {
            return;
        }
        if (vacio(txtDesDireccion)) {
            advertirCampo(txtDesDireccion, "La direccion del destinatario es obligatoria");
            return;
        }
        if (!validarTexto(txtDesCiudad, "La ciudad del destinatario")) {
            return;
        }
        if (!validarDigitos(txtDesTelefono, "El telefono del destinatario")) {
            return;
        }

        if (!validarPositivo(txtPesoKg, "El peso (Kg)")) {
            return;
        }
        if (!validarPositivo(txtAltoCm, "El alto (cm)")) {
            return;
        }
        if (!validarPositivo(txtAnchoCm, "El ancho (cm)")) {
            return;
        }
        if (!validarPositivo(txtLargoCm, "El largo (cm)")) {
            return;
        }
        if (!validarNoNegativo(txtValorDeclarado, "El valor declarado")) {
            return;
        }

        if (!controlador.isConectado()) {
            actualizarIndicadorConexion();
            JOptionPane.showMessageDialog(this,
                    "Sin conexion con el servidor. No se puede registrar.",
                    "Servidor no disponible", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String frame = "REGISTRAR_PAQUETE"
                + "|" + limpiar(txtCliCedula)
                + "|" + limpiar(txtCliNombre)
                + "|" + limpiar(txtCliTelefono)
                + "|" + limpiar(txtCliCorreo)
                + "|" + limpiar(txtCliDireccion)
                + "|" + limpiar(txtDesNombre)
                + "|" + limpiar(txtDesDireccion)
                + "|" + limpiar(txtDesBarrio)
                + "|" + limpiar(txtDesCiudad)
                + "|" + limpiar(txtDesTelefono)
                + "|" + limpiar(txtPesoKg)
                + "|" + limpiar(txtAltoCm)
                + "|" + limpiar(txtAnchoCm)
                + "|" + limpiar(txtLargoCm)
                + "|" + limpiar(txtValorDeclarado)
                + "|" + limpiar(txtDescripcion);

        String respuesta;
        try {
            respuesta = controlador.enviar(frame);
        } catch (RuntimeException ex) {
            actualizarIndicadorConexion();
            JOptionPane.showMessageDialog(this,
                    "Error de comunicacion con el servidor:\n" + ex.getMessage(),
                    "Error de comunicacion", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (respuesta != null && respuesta.startsWith("OK|")) {
            String[] partes = respuesta.split("\\|", -1);
            String numeroGuia = partes.length > 1 ? partes[1] : "";
            String flete = partes.length > 2 ? partes[2] : "";
            JOptionPane.showMessageDialog(this,
                    "Guia registrada: " + numeroGuia + "\nFlete: " + Tema.moneda(flete) + " COP",
                    "Registro exitoso", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormularioRecepcion();
            refrescarInventario();
            cargarDespacho();
        } else if (respuesta != null && respuesta.startsWith("ERROR|")) {
            String mensaje = respuesta.substring("ERROR|".length());
            JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Respuesta inesperada del servidor: " + respuesta,
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Limpia todos los campos del formulario de recepción y restablece la
     * previsualización en vivo a sus valores iniciales.
     */
    private void limpiarFormularioRecepcion() {
        txtCliCedula.setText("");
        txtCliNombre.setText("");
        txtCliTelefono.setText("");
        txtCliCorreo.setText("");
        txtCliDireccion.setText("");
        txtDesNombre.setText("");
        txtDesDireccion.setText("");
        txtDesBarrio.setText("");
        txtDesCiudad.setText("");
        txtDesTelefono.setText("");
        txtPesoKg.setText("");
        txtAltoCm.setText("");
        txtAnchoCm.setText("");
        txtLargoCm.setText("");
        txtValorDeclarado.setText("");
        txtDescripcion.setText("");
        actualizarPrevisualizacion();
    }

    /**
     * Refresca el inventario tras un cambio de estado (Requisitos 15.4, 15.8).
     *
     * <p>Si {@link #modeloTrazabilidad} aún no se ha construido regresa sin hacer
     * nada. Cuando hay conexión, emite {@code LISTAR_GUIAS}, interpreta todas las
     * filas, repuebla la tabla maestra de trazabilidad sin filtro alguno y
     * recalcula los indicadores clave. El envío se protege con {@code try/catch}:
     * cualquier fallo de comunicación se ignora para no interrumpir al operador tras
     * un registro o despacho exitoso.</p>
     */
    void refrescarInventario() {

        if (modeloTrazabilidad == null) {
            return;
        }

        if (!controlador.isConectado()) {
            controlador.conectar();
            actualizarIndicadorConexion();
        }
        if (!controlador.isConectado()) {
            return;
        }
        try {
            String respuesta = controlador.enviar("LISTAR_GUIAS");
            modeloTrazabilidad.setRowCount(0);
            if (respuesta != null && respuesta.startsWith("OK|")) {
                String cuerpo = respuesta.substring("OK|".length());
                if (!cuerpo.isEmpty()) {
                    String[] filas = cuerpo.split(";");
                    for (String fila : filas) {
                        if (fila.isEmpty()) {
                            continue;
                        }
                        String[] cols = fila.split("\\^", -1);
                        modeloTrazabilidad.addRow(new Object[] {
                                cols.length > 0 ? cols[0] : "",
                                cols.length > 1 ? cols[1] : "",
                                cols.length > 2 ? cols[2] : "",
                                cols.length > 3 ? cols[3] : "",
                                cols.length > 4 ? cols[4] : "",
                                cols.length > 5 ? cols[5] : ""
                        });
                    }
                }
            }
            actualizarIndicadores();
            piePagina.setInformacion("Servientrega  ·  Portal de bodega y despacho  ·  Inventario actualizado a las "
                    + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        } catch (RuntimeException ex) {
            actualizarIndicadorConexion();
        }
    }

    /**
     * Recalcula los indicadores clave a partir de las filas de la tabla maestra:
     * total de guías, en bodega, en reparto, entregadas y con novedad
     * (reprogramadas o en custodia).
     */
    private void actualizarIndicadores() {
        int total = modeloTrazabilidad.getRowCount();
        int bodega = 0;
        int reparto = 0;
        int entregadas = 0;
        int novedad = 0;
        for (int i = 0; i < total; i++) {
            Object valor = modeloTrazabilidad.getValueAt(i, COLUMNA_ESTADO);
            String estado = valor == null ? "" : valor.toString();
            switch (estado) {
                case "EN_BODEGA":
                    bodega++;
                    break;
                case "EN_REPARTO":
                    reparto++;
                    break;
                case "ENTREGADO":
                    entregadas++;
                    break;
                case "REPROGRAMADO":
                case "EN_CUSTODIA_DEVOLUCION":
                    novedad++;
                    break;
                default:
                    break;
            }
        }
        kpiTotal.setValor(String.valueOf(total));
        kpiBodega.setValor(String.valueOf(bodega));
        kpiReparto.setValor(String.valueOf(reparto));
        kpiEntregadas.setValor(String.valueOf(entregadas));
        kpiNovedad.setValor(String.valueOf(novedad));
    }

    /**
     * Indica si un campo de texto está vacío (nulo o solo espacios en blanco).
     *
     * @param campo el campo a evaluar
     * @return {@code true} cuando el campo no contiene texto significativo
     */
    private boolean vacio(JTextField campo) {
        String texto = campo.getText();
        return texto == null || texto.trim().isEmpty();
    }

    /**
     * Indica si el contenido de un campo puede interpretarse como {@code double}.
     *
     * @param campo el campo a evaluar
     * @return {@code true} cuando el texto es un número válido
     */
    private boolean esNumerico(JTextField campo) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        if (texto.isEmpty()) {
            return false;
        }
        try {
            Double.parseDouble(texto);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Devuelve el contenido recortado de un campo con los caracteres de
     * delimitación ({@code |}) reemplazados por espacios, protegiendo así la
     * integridad de la trama ante texto que el usuario pudiera incluir.
     *
     * @param campo el campo cuyo texto se va a sanear
     * @return el texto saneado, nunca {@code null}
     */
    private String limpiar(JTextField campo) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        return texto.replace('|', ' ');
    }

    /**
     * Muestra una advertencia de validación, enfoca el campo inválido y no
     * envía la trama. Centraliza el mensaje y el {@code requestFocus()} usados
     * por las validaciones de la pestaña de recepción (Requisito 15.5).
     *
     * @param campo   el campo inválido a enfocar
     * @param mensaje el texto exacto que explica por qué es inválido
     */
    private void advertirCampo(JTextField campo, String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Validacion",
                JOptionPane.WARNING_MESSAGE);
        campo.requestFocus();
    }

    /**
     * Valida que un campo contenga únicamente dígitos numéricos y al menos seis
     * de ellos ({@code \d{6,15}}), como exigen cédula y teléfonos. En caso
     * contrario advierte, enfoca el campo y devuelve {@code false}.
     *
     * @param campo   el campo a validar
     * @param nombre  el nombre legible del campo para el mensaje
     * @return {@code true} cuando el valor es válido
     */
    private boolean validarDigitos(JTextField campo, String nombre) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        if (!texto.matches("\\d{6,15}")) {
            advertirCampo(campo, nombre
                    + " debe contener solo digitos (minimo 6, maximo 15).");
            return false;
        }
        return true;
    }

    /**
     * Valida que un campo de texto no esté vacío y no contenga únicamente
     * números ({@code !texto.matches("\d+")}), como exigen nombres y ciudad. En
     * caso contrario advierte, enfoca el campo y devuelve {@code false}.
     *
     * @param campo   el campo a validar
     * @param nombre  el nombre legible del campo para el mensaje
     * @return {@code true} cuando el valor es válido
     */
    private boolean validarTexto(JTextField campo, String nombre) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        if (texto.isEmpty()) {
            advertirCampo(campo, nombre + " es obligatorio.");
            return false;
        }
        if (texto.matches("\\d+")) {
            advertirCampo(campo, nombre + " no puede contener solo numeros.");
            return false;
        }
        return true;
    }

    /**
     * Valida que un campo contenga un correo con formato básico
     * ({@code ^[^@\s]+@[^@\s]+\.[^@\s]+$}, con arroba y punto). En caso
     * contrario advierte, enfoca el campo y devuelve {@code false}.
     *
     * @param campo   el campo a validar
     * @param nombre  el nombre legible del campo para el mensaje
     * @return {@code true} cuando el valor es válido
     */
    private boolean validarCorreo(JTextField campo, String nombre) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        if (!texto.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            advertirCampo(campo, nombre + " no tiene un formato valido.");
            return false;
        }
        return true;
    }

    /**
     * Valida que un campo sea un número estrictamente mayor a 0, como exigen
     * peso y dimensiones. Rechaza vacíos, texto no numérico, 0 y negativos. En
     * caso contrario advierte, enfoca el campo y devuelve {@code false}.
     *
     * @param campo   el campo a validar
     * @param nombre  el nombre legible del campo para el mensaje
     * @return {@code true} cuando el valor es válido
     */
    private boolean validarPositivo(JTextField campo, String nombre) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        try {
            if (Double.parseDouble(texto) > 0) {
                return true;
            }
        } catch (NumberFormatException e) {
            advertirCampo(campo, nombre + " debe ser un numero valido.");
            return false;
        }
        advertirCampo(campo, nombre + " debe ser mayor a 0.");
        return false;
    }

    /**
     * Valida que un campo sea un número mayor o igual a 0, como exige el valor
     * declarado. Rechaza vacíos, texto no numérico y negativos. En caso
     * contrario advierte, enfoca el campo y devuelve {@code false}.
     *
     * @param campo   el campo a validar
     * @param nombre  el nombre legible del campo para el mensaje
     * @return {@code true} cuando el valor es válido
     */
    private boolean validarNoNegativo(JTextField campo, String nombre) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        try {
            if (Double.parseDouble(texto) >= 0) {
                return true;
            }
        } catch (NumberFormatException e) {
            advertirCampo(campo, nombre + " debe ser un numero valido.");
            return false;
        }
        advertirCampo(campo, nombre + " no puede ser negativo.");
        return false;
    }

    /**
     * Construye la pestaña de asignación y despacho de rutas (Requisitos 15.6, 15.7).
     *
     * <p>Al centro, una tarjeta con la tabla de multiselección de las guías listas
     * para despacho —aquellas en estado {@code EN_BODEGA} o {@code REPROGRAMADO},
     * filtradas de {@code LISTAR_GUIAS}— con chips de estado. A la derecha, la
     * tarjeta de asignación con el combo de mensajeros disponibles (cargado de
     * {@code LISTAR_MENSAJEROS}), el campo de zona urbana, el conteo de guías
     * seleccionadas y los botones {@code Crear y despachar ruta}, que envía
     * {@code DESPACHAR_RUTA} con los números de guía seleccionados, la cédula del
     * mensajero y la zona (Requisito 15.7), y {@code Actualizar}.</p>
     *
     * @return el panel completo de la pestaña de despacho
     */
    private JPanel construirTabDespacho() {
        JPanel panel = panelPestana(new BorderLayout(18, 0));

        modeloDespacho = new DefaultTableModel(COLUMNAS_GUIAS, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaDespacho = new JTable(modeloDespacho);
        tablaDespacho.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        tablaDespacho.setAutoCreateRowSorter(true);
        Tema.estilizarTabla(tablaDespacho, COLUMNA_ESTADO, COLUMNA_FLETE);
        tablaDespacho.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                actualizarConteoSeleccion();
            }
        });

        insigniaDespacho = new Insignia("0 guias", Tema.VERDE_SUAVE, PaletaColores.VERDE_OSCURO);
        JPanel contenedorInsignia = new JPanel(new GridBagLayout());
        contenedorInsignia.setOpaque(false);
        contenedorInsignia.add(insigniaDespacho);

        PanelTarjeta centro = new PanelTarjeta(new BorderLayout(0, 14));
        centro.add(cabeceraTarjeta("Guias listas para despacho",
                "En bodega o reprogramadas. Use Ctrl o Shift para seleccionar varias.",
                contenedorInsignia), BorderLayout.NORTH);
        centro.add(Tema.desplazable(tablaDespacho), BorderLayout.CENTER);
        panel.add(centro, BorderLayout.CENTER);

        cmbMensajeros = new JComboBox<>();
        Tema.estilizarCombo(cmbMensajeros);
        Tema.renderizarConRelleno(cmbMensajeros);
        txtZona = nuevoCampo();

        PanelTarjeta control = new PanelTarjeta(new GridBagLayout());
        control.setPreferredSize(new Dimension(340, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        gbc.gridy = 0;
        control.add(Tema.titulo("Asignar ruta", 16), gbc);
        gbc.gridy = 1;
        gbc.insets = new Insets(2, 0, 16, 0);
        control.add(Tema.subtitulo("Elija el mensajero y la zona de reparto."), gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 6, 0);
        control.add(Tema.etiqueta("MENSAJERO"), gbc);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 14, 0);
        control.add(cmbMensajeros, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 6, 0);
        control.add(Tema.etiqueta("ZONA URBANA"), gbc);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 18, 0);
        control.add(txtZona, gbc);

        PanelTarjeta resumen = new PanelTarjeta(new BorderLayout(0, 2), new Insets(12, 14, 12, 14));
        resumen.setRelleno(Tema.FONDO);
        lblSeleccionadas = new JLabel("0");
        lblSeleccionadas.setFont(Tema.fuente(Font.BOLD, 26));
        lblSeleccionadas.setForeground(PaletaColores.VERDE_OSCURO);
        resumen.add(Tema.etiqueta("GUIAS SELECCIONADAS"), BorderLayout.NORTH);
        resumen.add(lblSeleccionadas, BorderLayout.CENTER);
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 18, 0);
        control.add(resumen, gbc);

        BotonModerno botonDespachar = new BotonModerno("Crear y despachar ruta",
                BotonModerno.Variante.PRIMARIO, Icono.Tipo.ENVIAR);
        botonDespachar.setToolTipText("Crear la ruta con las guias seleccionadas");
        botonDespachar.addActionListener(e -> despacharRuta());
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 10, 0);
        control.add(botonDespachar, gbc);

        BotonModerno botonActualizar = new BotonModerno("Actualizar",
                BotonModerno.Variante.SECUNDARIO, Icono.Tipo.REFRESCAR);
        botonActualizar.setToolTipText("Recargar guias y mensajeros desde el servidor");
        botonActualizar.addActionListener(e -> cargarDespacho());
        gbc.gridy = 8;
        gbc.insets = new Insets(0, 0, 0, 0);
        control.add(botonActualizar, gbc);

        gbc.gridy = 9;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        control.add(new JLabel(), gbc);

        panel.add(control, BorderLayout.EAST);
        return panel;
    }

    /**
     * Actualiza el conteo de guías seleccionadas en la tarjeta de asignación.
     */
    private void actualizarConteoSeleccion() {
        if (lblSeleccionadas != null) {
            lblSeleccionadas.setText(String.valueOf(tablaDespacho.getSelectedRowCount()));
        }
    }

    /**
     * Recarga la tabla de guías despachables y el combo de mensajeros desde el
     * Servidor Central (Requisito 15.6).
     *
     * <p>Si no hay conexión, regresa sin tocar los componentes. En caso contrario
     * emite {@code LISTAR_GUIAS}, limpia {@link #modeloDespacho} y agrega únicamente
     * las filas cuyo estado (columna 1 del protocolo) sea {@code EN_BODEGA} o
     * {@code REPROGRAMADO}; luego emite {@code LISTAR_MENSAJEROS}, limpia el combo y
     * agrega un {@link ItemMensajero} por cada mensajero disponible. Ambos envíos se
     * protegen con {@code try/catch}: cualquier fallo de comunicación se informa con
     * un {@link JOptionPane} de error.</p>
     */
    private void cargarDespacho() {

        if (!controlador.isConectado()) {
            controlador.conectar();
            actualizarIndicadorConexion();
        }
        if (!controlador.isConectado()) {
            return;
        }

        try {
            String respuesta = controlador.enviar("LISTAR_GUIAS");
            modeloDespacho.setRowCount(0);
            if (respuesta != null && respuesta.startsWith("OK|")) {
                String cuerpo = respuesta.substring("OK|".length());
                if (!cuerpo.isEmpty()) {
                    String[] filas = cuerpo.split(";");
                    for (String fila : filas) {
                        if (fila.isEmpty()) {
                            continue;
                        }
                        String[] cols = fila.split("\\^", -1);
                        String estado = cols.length > 1 ? cols[1] : "";
                        if (!"EN_BODEGA".equals(estado) && !"REPROGRAMADO".equals(estado)) {
                            continue;
                        }
                        modeloDespacho.addRow(new Object[] {
                                cols.length > 0 ? cols[0] : "",
                                estado,
                                cols.length > 2 ? cols[2] : "",
                                cols.length > 3 ? cols[3] : "",
                                cols.length > 4 ? cols[4] : "",
                                cols.length > 5 ? cols[5] : ""
                        });
                    }
                }
            }
            int total = modeloDespacho.getRowCount();
            insigniaDespacho.setTexto(total + (total == 1 ? " guia" : " guias"));
            actualizarConteoSeleccion();
        } catch (RuntimeException ex) {
            actualizarIndicadorConexion();
            JOptionPane.showMessageDialog(this,
                    "Error de comunicacion al listar guias:\n" + ex.getMessage(),
                    "Error de comunicacion", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            String respuesta = controlador.enviar("LISTAR_MENSAJEROS");
            cmbMensajeros.removeAllItems();
            if (respuesta != null && respuesta.startsWith("OK|")) {
                String cuerpo = respuesta.substring("OK|".length());
                if (!cuerpo.isEmpty()) {
                    String[] filas = cuerpo.split(";");
                    for (String fila : filas) {
                        if (fila.isEmpty()) {
                            continue;
                        }
                        String[] cols = fila.split("\\^", -1);
                        String cedula = cols.length > 0 ? cols[0] : "";
                        String nombre = cols.length > 1 ? cols[1] : "";
                        String placa = cols.length > 2 ? cols[2] : "";
                        cmbMensajeros.addItem(new ItemMensajero(cedula, nombre, placa));
                    }
                }
            }
        } catch (RuntimeException ex) {
            actualizarIndicadorConexion();
            JOptionPane.showMessageDialog(this,
                    "Error de comunicacion al listar mensajeros:\n" + ex.getMessage(),
                    "Error de comunicacion", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Valida la selección y despacha una nueva ruta al Servidor Central
     * (Requisito 15.7).
     *
     * <p>Exige conexión activa, al menos una guía seleccionada en
     * {@link #tablaDespacho}, un mensajero seleccionado en {@link #cmbMensajeros} y
     * una zona urbana no vacía; ante cualquier falta muestra un {@link JOptionPane}
     * de validación y no envía nada. Arma la trama
     * {@code DESPACHAR_RUTA|idRuta|zona|cedulaMensajero|g1,g2,...} dejando el campo
     * {@code idRuta} en blanco para que el servidor lo genere, la envía dentro de un
     * {@code try/catch} e interpreta la respuesta {@code OK|idRuta|count}: informa el
     * identificador de ruta y el número de guías despachadas, recarga la tabla y el
     * combo y refresca el inventario general; ante {@code ERROR|} u otra respuesta
     * muestra el mensaje de error. Los índices de fila seleccionados se convierten
     * de la vista al modelo porque la tabla admite ordenamiento.</p>
     */
    private void despacharRuta() {

        if (!controlador.isConectado()) {
            actualizarIndicadorConexion();
            JOptionPane.showMessageDialog(this,
                    "Sin conexion con el servidor. No se puede despachar.",
                    "Servidor no disponible", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int[] filas = tablaDespacho.getSelectedRows();
        if (filas.length == 0) {
            JOptionPane.showMessageDialog(this, "Seleccione al menos una guia",
                    "Validacion", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ItemMensajero mensajero = (ItemMensajero) cmbMensajeros.getSelectedItem();
        if (mensajero == null) {
            JOptionPane.showMessageDialog(this, "No hay mensajeros disponibles",
                    "Validacion", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String zona = txtZona.getText() == null ? "" : txtZona.getText().trim();
        if (zona.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese la zona urbana",
                    "Validacion", JOptionPane.WARNING_MESSAGE);
            txtZona.requestFocus();
            return;
        }

        StringBuilder guias = new StringBuilder();
        for (int i = 0; i < filas.length; i++) {
            if (i > 0) {
                guias.append(',');
            }
            int filaModelo = tablaDespacho.convertRowIndexToModel(filas[i]);
            Object valor = modeloDespacho.getValueAt(filaModelo, 0);
            guias.append(valor == null ? "" : valor.toString());
        }

        String frame = "DESPACHAR_RUTA|" + "" + "|" + zona.replace('|', ' ')
                + "|" + mensajero.cedula + "|" + guias;

        String respuesta;
        try {
            respuesta = controlador.enviar(frame);
        } catch (RuntimeException ex) {
            actualizarIndicadorConexion();
            JOptionPane.showMessageDialog(this,
                    "Error de comunicacion con el servidor:\n" + ex.getMessage(),
                    "Error de comunicacion", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (respuesta != null && respuesta.startsWith("OK|")) {
            String[] partes = respuesta.split("\\|", -1);
            String idRuta = partes.length > 1 ? partes[1] : "";
            String conteo = partes.length > 2 ? partes[2] : "";
            JOptionPane.showMessageDialog(this,
                    "Ruta " + idRuta + " despachada con " + conteo + " guias",
                    "Despacho exitoso", JOptionPane.INFORMATION_MESSAGE);
            txtZona.setText("");
            cargarDespacho();
            refrescarInventario();
        } else if (respuesta != null && respuesta.startsWith("ERROR|")) {
            String mensaje = respuesta.substring("ERROR|".length());
            JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Respuesta inesperada del servidor: " + respuesta,
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Elemento del combo de mensajeros que conserva la cédula para el envío y
     * muestra una etiqueta legible ({@code nombre (placa)}) en la interfaz
     * (Requisito 15.6).
     */
    private static final class ItemMensajero {

        /** Cédula del mensajero, enviada en la trama {@code DESPACHAR_RUTA}. */
        final String cedula;
        /** Etiqueta visible en el combo: {@code nombre (placa)}. */
        final String etiqueta;

        /**
         * Crea un elemento con la cédula a enviar y arma la etiqueta visible a
         * partir del nombre completo y la placa del vehículo.
         *
         * @param cedula cédula del mensajero
         * @param nombre nombre completo del mensajero
         * @param placa  placa del vehículo asignado
         */
        ItemMensajero(String cedula, String nombre, String placa) {
            this.cedula = cedula;
            this.etiqueta = nombre + "  ·  " + placa;
        }

        /**
         * Devuelve la etiqueta visible del mensajero en el combo.
         *
         * @return la etiqueta visible del mensajero
         */
        @Override
        public String toString() {
            return etiqueta;
        }
    }

    /**
     * Construye la pestaña de trazabilidad e inventario general (Requisitos 15.8, 15.9).
     *
     * <p>En la parte superior muestra indicadores clave del inventario. Al centro,
     * la tabla maestra {@link #tablaTrazabilidad} con todas las guías —sin filtro
     * del servidor—, con el estado como chip, ordenamiento por columna y una
     * búsqueda en vivo local (Requisito 15.8). Abajo, la tarjeta
     * {@code Historial de novedades} con el resumen de la guía seleccionada
     * ({@link #lblDetalleGuia}) y la tabla {@link #tablaHistorial} (Requisito
     * 15.9). Un oyente de selección sobre la tabla maestra emite
     * {@code CONSULTAR_GUIA|numeroGuia} para la fila elegida.</p>
     *
     * @return el panel completo de la pestaña de trazabilidad
     */
    private JPanel construirTabTrazabilidad() {
        JPanel panel = panelPestana(new BorderLayout(0, 16));

        JPanel indicadores = new JPanel(new GridLayout(1, 5, 14, 0));
        indicadores.setOpaque(false);
        kpiTotal = new TarjetaIndicador("Total de guias", Icono.Tipo.CAJA, PaletaColores.VERDE_PRINCIPAL);
        kpiBodega = new TarjetaIndicador("En bodega", Icono.Tipo.CAJA, new Color(0x47, 0x55, 0x69));
        kpiReparto = new TarjetaIndicador("En reparto", Icono.Tipo.CAMION, Tema.AZUL);
        kpiEntregadas = new TarjetaIndicador("Entregadas", Icono.Tipo.CHECK, PaletaColores.VERDE_OSCURO);
        kpiNovedad = new TarjetaIndicador("Con novedad", Icono.Tipo.ALERTA, new Color(0xD9, 0x77, 0x06));
        indicadores.add(kpiTotal);
        indicadores.add(kpiBodega);
        indicadores.add(kpiReparto);
        indicadores.add(kpiEntregadas);
        indicadores.add(kpiNovedad);
        panel.add(indicadores, BorderLayout.NORTH);

        modeloTrazabilidad = new DefaultTableModel(COLUMNAS_GUIAS, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaTrazabilidad = new JTable(modeloTrazabilidad);
        tablaTrazabilidad.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ordenadorTrazabilidad = new TableRowSorter<>(modeloTrazabilidad);
        tablaTrazabilidad.setRowSorter(ordenadorTrazabilidad);
        Tema.estilizarTabla(tablaTrazabilidad, COLUMNA_ESTADO, COLUMNA_FLETE);

        txtBuscar = nuevoCampo();
        txtBuscar.setColumns(16);
        txtBuscar.setToolTipText("Buscar por guia, estado, receptor o ciudad");
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                aplicarBusqueda();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                aplicarBusqueda();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                aplicarBusqueda();
            }
        });

        JPanel busqueda = new JPanel(new BorderLayout(8, 0));
        busqueda.setOpaque(false);
        busqueda.add(new JLabel(new Icono(Icono.Tipo.BUSCAR, 16, Tema.TEXTO_TENUE)), BorderLayout.WEST);
        busqueda.add(txtBuscar, BorderLayout.CENTER);

        BotonModerno botonActualizar = new BotonModerno("Actualizar",
                BotonModerno.Variante.SECUNDARIO, Icono.Tipo.REFRESCAR);
        botonActualizar.setToolTipText("Recargar el inventario desde el servidor");
        botonActualizar.addActionListener(e -> refrescarInventario());

        JPanel herramientas = new JPanel(new GridBagLayout());
        herramientas.setOpaque(false);
        GridBagConstraints hg = new GridBagConstraints();
        hg.insets = new Insets(0, 10, 0, 0);
        herramientas.add(busqueda, hg);
        herramientas.add(botonActualizar, hg);

        PanelTarjeta centro = new PanelTarjeta(new BorderLayout(0, 14));
        centro.add(cabeceraTarjeta("Inventario general",
                "Todas las guias registradas. Seleccione una para ver su historial.",
                herramientas), BorderLayout.NORTH);
        centro.add(Tema.desplazable(tablaTrazabilidad), BorderLayout.CENTER);

        lblDetalleGuia = Tema.subtitulo("Seleccione una guia del inventario para ver su historial.");

        modeloHistorial = new DefaultTableModel(
                new String[] { "Fecha/Hora", "Motivo", "Observaciones" }, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaHistorial = new JTable(modeloHistorial);
        Tema.estilizarTabla(tablaHistorial, -1, -1);
        tablaHistorial.setRowHeight(32);

        JScrollPane scrollHistorial = Tema.desplazable(tablaHistorial);
        scrollHistorial.setPreferredSize(new Dimension(0, 150));

        PanelTarjeta sur = new PanelTarjeta(new BorderLayout(0, 12));
        JPanel cabeceraHistorial = new JPanel(new BorderLayout(0, 4));
        cabeceraHistorial.setOpaque(false);
        cabeceraHistorial.add(Tema.titulo("Historial de novedades", 16), BorderLayout.NORTH);
        cabeceraHistorial.add(lblDetalleGuia, BorderLayout.CENTER);
        sur.add(cabeceraHistorial, BorderLayout.NORTH);
        sur.add(scrollHistorial, BorderLayout.CENTER);

        JPanel contenido = new JPanel(new BorderLayout(0, 16));
        contenido.setOpaque(false);
        contenido.add(centro, BorderLayout.CENTER);
        contenido.add(sur, BorderLayout.SOUTH);
        panel.add(contenido, BorderLayout.CENTER);

        tablaTrazabilidad.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (e.getValueIsAdjusting()) {
                    return;
                }
                consultarGuiaSeleccionada();
            }
        });

        return panel;
    }

    /**
     * Aplica la búsqueda en vivo a la tabla maestra. Compara el texto, sin
     * distinguir mayúsculas, contra cada columna y contra la etiqueta legible del
     * estado; un texto vacío muestra todas las guías.
     */
    private void aplicarBusqueda() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase(Locale.ROOT);
        if (texto.isEmpty()) {
            ordenadorTrazabilidad.setRowFilter(null);
            return;
        }
        ordenadorTrazabilidad.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entrada) {
                for (int i = 0; i < entrada.getValueCount(); i++) {
                    String valor = entrada.getStringValue(i).toLowerCase(Locale.ROOT);
                    if (valor.contains(texto)) {
                        return true;
                    }
                    if (i == COLUMNA_ESTADO
                            && Tema.etiquetaEstado(entrada.getStringValue(i)).toLowerCase(Locale.ROOT).contains(texto)) {
                        return true;
                    }
                }
                return false;
            }
        });
    }

    /**
     * Consulta y muestra el detalle y el historial cronológico de novedades de la
     * guía seleccionada en la tabla maestra (Requisito 15.9).
     *
     * <p>Si no hay fila seleccionada o no hay conexión activa, regresa sin alterar
     * los componentes. En caso contrario convierte la fila de la vista al modelo,
     * toma el número de guía de la columna 0, emite {@code CONSULTAR_GUIA|numeroGuia}
     * dentro de un {@code try/catch} (un fallo de comunicación se informa con un
     * {@link JOptionPane}) y descompone la respuesta {@code OK|detalle|historial}
     * con un {@code split} de nivel superior sobre {@code |} limitado a tres partes:
     * el detalle usa {@code ^} entre sus campos y el historial {@code ~} entre
     * campos y {@code ;} entre novedades. Actualiza {@link #lblDetalleGuia} con el
     * resumen de la guía y repuebla {@link #modeloHistorial} con cada novedad en
     * orden. Ante {@code ERROR|} muestra el motivo en la etiqueta sin borrar la
     * tabla maestra.</p>
     */
    private void consultarGuiaSeleccionada() {
        int fila = tablaTrazabilidad.getSelectedRow();
        if (fila < 0) {
            return;
        }
        if (!controlador.isConectado()) {
            return;
        }

        int filaModelo = tablaTrazabilidad.convertRowIndexToModel(fila);
        Object valor = modeloTrazabilidad.getValueAt(filaModelo, 0);
        String numeroGuia = valor == null ? "" : valor.toString();
        if (numeroGuia.isEmpty()) {
            return;
        }

        String respuesta;
        try {
            respuesta = controlador.enviar("CONSULTAR_GUIA|" + numeroGuia);
        } catch (RuntimeException ex) {
            actualizarIndicadorConexion();
            JOptionPane.showMessageDialog(this,
                    "Error de comunicacion al consultar la guia:\n" + ex.getMessage(),
                    "Error de comunicacion", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (respuesta != null && respuesta.startsWith("OK|")) {

            String[] superior = respuesta.split("\\|", 3);
            String detalle = superior.length > 1 ? superior[1] : "";
            String historialTexto = superior.length > 2 ? superior[2] : "";

            String[] campos = detalle.split("\\^", -1);
            String estado = campos.length > 1 ? campos[1] : "";
            String intentos = campos.length > 2 ? campos[2] : "";
            String flete = campos.length > 3 ? campos[3] : "";
            String destinatario = campos.length > 5 ? campos[5] : "";
            String direccion = campos.length > 6 ? campos[6] : "";

            String separador = "&nbsp;&nbsp;·&nbsp;&nbsp;";
            lblDetalleGuia.setText("<html><b style='color:#1F2937'>Guia " + Tema.html(numeroGuia) + "</b>"
                    + separador + "Estado: <b>" + Tema.html(Tema.etiquetaEstado(estado)) + "</b>"
                    + separador + "Intentos: <b>" + Tema.html(intentos) + "</b>"
                    + separador + "Flete: <b>" + Tema.html(Tema.moneda(flete)) + "</b>"
                    + separador + "Destinatario: " + Tema.html(destinatario)
                    + separador + "Direccion: " + Tema.html(direccion) + "</html>");

            modeloHistorial.setRowCount(0);
            if (!historialTexto.isEmpty()) {
                String[] novedades = historialTexto.split(";");
                for (String novedad : novedades) {
                    if (novedad.isEmpty()) {
                        continue;
                    }
                    String[] partes = novedad.split("~", -1);
                    modeloHistorial.addRow(new Object[] {
                            partes.length > 0 ? partes[0] : "",
                            partes.length > 1 ? Tema.legible(partes[1]) : "",
                            partes.length > 2 ? partes[2] : ""
                    });
                }
            }
        } else if (respuesta != null && respuesta.startsWith("ERROR|")) {
            lblDetalleGuia.setText(respuesta.substring("ERROR|".length()));
            modeloHistorial.setRowCount(0);
        }
    }
}
