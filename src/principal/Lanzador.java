package principal;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import servidor.ServidorCentral;
import util.PaletaColores;
import util.UtilImagen;
import vista.VistaBodega;
import vista.VistaMensajero;
import vista.componentes.BotonModerno;
import vista.componentes.EncabezadoApp;
import vista.componentes.Icono;
import vista.componentes.PanelTarjeta;
import vista.componentes.PiePagina;
import vista.componentes.Tema;

/**
 * Lanzador único del sistema Servientrega: una ventana con un menú que permite
 * iniciar el Servidor Central, abrir la estación de bodega o abrir la terminal
 * del mensajero, sin necesidad de ejecutar cada punto de entrada por separado.
 *
 * <p>Es la clase principal del JAR ejecutable. No reemplaza ni modifica los
 * puntos de entrada individuales {@link ServidorCentral},
 * {@link principal.MainBodega} y {@link principal.MainMensajero}, que siguen
 * siendo ejecutables de forma independiente; este lanzador solo ofrece un acceso
 * cómodo a los tres.</p>
 *
 * <p>El Servidor Central se arranca en un hilo demonio dentro del mismo proceso
 * del lanzador (reutilizando {@link ServidorCentral#main(String[])}); las vistas
 * se abren en el Event Dispatch Thread mediante
 * {@link SwingUtilities#invokeLater(Runnable)} y cada una crea su propio
 * controlador de cliente y gestiona su propia conexión.</p>
 */
public final class Lanzador {

    /** Indica si ya se solicitó arrancar el Servidor Central en este proceso. */
    private boolean servidorIniciado;

    /** Etiqueta de estado del servidor mostrada en el menú. */
    private JLabel estadoServidor;

    /**
     * Clase con punto de entrada: se instancia internamente desde {@link #main}.
     */
    private Lanzador() {
    }

    /**
     * Punto de entrada del JAR ejecutable. Construye y muestra la ventana del
     * lanzador sobre el Event Dispatch Thread.
     *
     * @param args argumentos de línea de comandos (no utilizados)
     */
    public static void main(String[] args) {
        Tema.instalar();
        SwingUtilities.invokeLater(() -> new Lanzador().mostrar());
    }

    /**
     * Construye y muestra la ventana del menú lanzador.
     */
    private void mostrar() {
        JFrame ventana = new JFrame("Servientrega - Centro de Control");
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.setSize(760, 560);
        ventana.setMinimumSize(new Dimension(680, 520));
        ventana.setLocationRelativeTo(null);

        java.awt.Image icono = UtilImagen.cargarImagen("recursos/logo_servientrega.png", 64, 64);
        if (icono != null) {
            ventana.setIconImage(icono);
        }

        ventana.getContentPane().setBackground(Tema.FONDO);
        ventana.setLayout(new BorderLayout());
        ventana.add(new EncabezadoApp(
                "Centro de Control Servientrega",
                "Elija que componente del sistema desea iniciar",
                "recursos/logo_servientrega.png"), BorderLayout.NORTH);

        JPanel cuerpo = new JPanel(new BorderLayout(0, 16));
        cuerpo.setBackground(Tema.FONDO);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(22, 26, 18, 26));

        JPanel introPanel = new JPanel(new BorderLayout(0, 4));
        introPanel.setOpaque(false);
        introPanel.add(Tema.titulo("Como iniciar el sistema", 18), BorderLayout.NORTH);
        introPanel.add(Tema.subtitulo("Primero inicie el Servidor Central. Luego abra las estaciones de "
                + "bodega o del mensajero, que se conectaran automaticamente."), BorderLayout.CENTER);
        cuerpo.add(introPanel, BorderLayout.NORTH);

        JPanel tarjetas = new JPanel(new GridLayout(1, 3, 16, 0));
        tarjetas.setOpaque(false);
        tarjetas.add(construirTarjeta("1", "Servidor Central", Icono.Tipo.CAJA,
                "Inicia el nucleo que coordina todo el sistema en el puerto 5000.",
                "Iniciar servidor", BotonModerno.Variante.PRIMARIO, this::iniciarServidor));
        tarjetas.add(construirTarjeta("2", "Estacion de Bodega", Icono.Tipo.CAMION,
                "Registro de guias, despacho de rutas y trazabilidad del inventario.",
                "Abrir bodega", BotonModerno.Variante.SECUNDARIO, this::abrirBodega));
        tarjetas.add(construirTarjeta("3", "Terminal de Mensajero", Icono.Tipo.UBICACION,
                "Ruta asignada, confirmacion de entregas y registro de novedades.",
                "Abrir mensajero", BotonModerno.Variante.SECUNDARIO, this::abrirMensajero));
        cuerpo.add(tarjetas, BorderLayout.CENTER);

        estadoServidor = new JLabel("Servidor Central: detenido");
        estadoServidor.setFont(Tema.fuente(Font.BOLD, 12));
        estadoServidor.setForeground(Tema.TEXTO_SECUNDARIO);
        estadoServidor.setHorizontalAlignment(SwingConstants.CENTER);
        cuerpo.add(estadoServidor, BorderLayout.SOUTH);

        ventana.add(cuerpo, BorderLayout.CENTER);
        ventana.add(new PiePagina("Servientrega  \u00B7  Centro de control del sistema"), BorderLayout.SOUTH);
        ventana.setVisible(true);
    }

    /**
     * Construye una tarjeta del menú con número de paso, icono, título,
     * descripción y un botón de acción.
     *
     * @param numero      número del paso
     * @param titulo      título de la tarjeta
     * @param icono       icono de la tarjeta
     * @param descripcion descripción breve del componente
     * @param textoBoton  texto del botón de acción
     * @param variante    variante visual del botón
     * @param accion      acción a ejecutar al pulsar el botón
     * @return la tarjeta construida
     */
    private PanelTarjeta construirTarjeta(String numero, String titulo, Icono.Tipo icono,
            String descripcion, String textoBoton, BotonModerno.Variante variante, Runnable accion) {
        PanelTarjeta tarjeta = new PanelTarjeta(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        JLabel insignia = new JLabel(new Icono(icono, 22, PaletaColores.VERDE_PRINCIPAL)) {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = Tema.suavizar(g.create());
                g2.setColor(Tema.VERDE_SUAVE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        insignia.setPreferredSize(new Dimension(48, 48));
        insignia.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel lblPaso = new JLabel("PASO " + numero);
        lblPaso.setFont(Tema.fuente(Font.BOLD, 10));
        lblPaso.setForeground(PaletaColores.VERDE_PRINCIPAL);

        JLabel lblTitulo = Tema.titulo(titulo, 15);

        JLabel lblDesc = new JLabel("<html><div style='width:150px'>" + descripcion + "</div></html>");
        lblDesc.setFont(Tema.fuente(Font.PLAIN, 12));
        lblDesc.setForeground(Tema.TEXTO_SECUNDARIO);

        BotonModerno boton = new BotonModerno(textoBoton, variante);
        boton.addActionListener(e -> accion.run());

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 10, 0);
        tarjeta.add(insignia, gbc);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        tarjeta.add(lblPaso, gbc);
        gbc.gridy = 2;
        gbc.insets = new Insets(2, 0, 6, 0);
        tarjeta.add(lblTitulo, gbc);
        gbc.gridy = 3;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 14, 0);
        tarjeta.add(lblDesc, gbc);
        gbc.gridy = 4;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        tarjeta.add(boton, gbc);
        return tarjeta;
    }

    /**
     * Arranca el Servidor Central en un hilo demonio dentro de este proceso,
     * reutilizando {@link ServidorCentral#main(String[])}. Si ya se solicitó,
     * no lo vuelve a arrancar.
     */
    private void iniciarServidor() {
        if (servidorIniciado) {
            return;
        }
        servidorIniciado = true;
        Thread hilo = new Thread(() -> ServidorCentral.main(new String[0]), "ServidorCentral");
        hilo.setDaemon(true);
        hilo.start();
        estadoServidor.setText("Servidor Central: iniciado en el puerto 5000");
        estadoServidor.setForeground(PaletaColores.VERDE_OSCURO);
    }

    /**
     * Abre la estación de bodega en el Event Dispatch Thread.
     */
    private void abrirBodega() {
        SwingUtilities.invokeLater(() -> new VistaBodega().setVisible(true));
    }

    /**
     * Abre la terminal del mensajero en el Event Dispatch Thread.
     */
    private void abrirMensajero() {
        SwingUtilities.invokeLater(() -> new VistaMensajero().setVisible(true));
    }
}
