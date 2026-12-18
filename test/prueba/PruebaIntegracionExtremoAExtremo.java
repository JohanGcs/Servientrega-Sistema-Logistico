package prueba;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import controlador.ControladorCliente;
import modelo.GestorLogistica;
import servidor.ManejadorCliente;

/**
 * Prueba de integracion de extremo a extremo que ejercita ambos conjuntos de
 * comandos, el de la vista de bodega y el de la vista de mensajero, a traves de
 * dos {@link controlador.ControladorCliente} independientes contra un servidor
 * central real (tarea 15.2).
 *
 * <p>Arnes de integracion dependiente solo de la biblioteca estandar (sin
 * librerias externas), siguiendo la convencion de las demas pruebas de
 * {@code test/prueba/}: un {@code main} que ejecuta aserciones con
 * {@code afirmar} e imprime {@code OK} al terminar.</p>
 *
 * <p>El controlador {@link controlador.ControladorCliente} tiene fijado
 * {@code localhost:5000} y el puerto 5000 es fijo por el Requisito 10.1. Para no
 * tocar jamas el archivo real {@code datos_servientrega.txt}, la prueba levanta
 * una instancia real del bucle de aceptacion del servidor en el puerto 5000
 * (igual que {@link servidor.ServidorCentral}: un {@link ServerSocket} que
 * lanza un hilo {@link servidor.ManejadorCliente} por conexion compartiendo un
 * unico {@link modelo.GestorLogistica}) pero apuntando ese gestor a un archivo
 * de persistencia TEMPORAL que se borra al final. No se invoca
 * {@code ServidorCentral.main} porque ese codifica el archivo de produccion.</p>
 *
 * <p>Simula dos clientes separados compartiendo el mismo estado del servidor
 * (Requisitos 10, 11, 12):</p>
 * <ul>
 *   <li><b>Cliente de bodega</b>: registra dos guias con
 *       {@code REGISTRAR_PAQUETE}, lista mensajeros disponibles con
 *       {@code LISTAR_MENSAJEROS}, lista guias con {@code LISTAR_GUIAS},
 *       despacha una ruta de dos guias con {@code DESPACHAR_RUTA} y consulta el
 *       detalle con {@code CONSULTAR_GUIA}.</li>
 *   <li><b>Cliente de mensajero</b>: lista las guias en {@code EN_REPARTO} con
 *       {@code LISTAR_GUIAS}, confirma una entrega con {@code ENTREGADO} y
 *       registra una {@code NOVEDAD} sobre la otra guia, afirmando que el
 *       estado resultante reportado respeta la regla de transicion
 *       (REPROGRAMADO antes del tercer intento, EN_CUSTODIA_DEVOLUCION al
 *       alcanzar tres intentos o ante RECHAZADO).</li>
 * </ul>
 *
 * <p>Verifica la progresion de estados de extremo a extremo
 * (EN_BODEGA -&gt; EN_REPARTO -&gt; ENTREGADO; y la ruta de novedad -&gt;
 * REPROGRAMADO y luego EN_CUSTODIA_DEVOLUCION) y que el archivo de persistencia
 * temporal refleje los estados finales y la linea de ruta.</p>
 */
// Feature: servientrega-logistica, Task 15.2: End-to-end integration across both command sets
public final class PruebaIntegracionExtremoAExtremo {

    /** Puerto fijo del servidor central (Requisito 10.1); el controlador lo codifica. */
    private static final int PUERTO = 5000;

    /** Separador de nivel superior de las tramas del protocolo. */
    private static final String SEP = "|";

    private PruebaIntegracionExtremoAExtremo() {
        // Clase de prueba: no instanciable.
    }

    public static void main(String[] args) throws Exception {
        Path archivoTemporal = Files.createTempFile("datos_servientrega_e2e_", ".txt");
        // El gestor siembra y guarda cuando el archivo no existe; borramos el
        // temporal recien creado para forzar la siembra determinista.
        Files.deleteIfExists(archivoTemporal);

        ServidorPrueba servidor = null;
        ControladorCliente bodega = new ControladorCliente();
        ControladorCliente mensajero = new ControladorCliente();
        try {
            servidor = ServidorPrueba.iniciar(archivoTemporal.toString());

            // === Conexion de los dos clientes independientes ===
            afirmar(bodega.conectar(),
                    "El cliente de bodega debe conectar con el servidor en marcha",
                    bodega.getUltimoMensaje());
            afirmar(mensajero.conectar(),
                    "El cliente de mensajero debe conectar con el servidor en marcha",
                    mensajero.getUltimoMensaje());
            afirmar(bodega.isConectado() && mensajero.isConectado(),
                    "Ambos controladores deben reportarse conectados", null);

            // ============================================================
            // CONJUNTO DE COMANDOS DE LA VISTA DE BODEGA
            // ============================================================

            // --- LISTAR_MENSAJEROS: deben aparecer los tres mensajeros semilla ---
            String respMensajeros = bodega.enviar("LISTAR_MENSAJEROS");
            afirmar(respMensajeros.startsWith("OK" + SEP),
                    "LISTAR_MENSAJEROS debe responder OK|...", respMensajeros);
            String[] filasMensajero = cargaDe(respMensajeros).split(";");
            afirmar(filasMensajero.length == 3,
                    "LISTAR_MENSAJEROS debe devolver los tres mensajeros semilla disponibles",
                    respMensajeros);
            afirmar(columna(filasMensajero, "10000001") != null,
                    "LISTAR_MENSAJEROS debe incluir al mensajero semilla 10000001",
                    respMensajeros);
            String[] carlos = columna(filasMensajero, "10000001");
            afirmar(carlos.length >= 3 && "KLO-452".equals(carlos[2]),
                    "El mensajero 10000001 debe reportar la placa semilla KLO-452",
                    respMensajeros);

            // --- REGISTRAR_PAQUETE: primera guia (ruta de entrega exitosa) ---
            String guiaEntrega = registrarGuia(bodega,
                    "30000001", "Remitente Uno", "3009990001", "remitente.uno@correo.co",
                    "Calle 1 #1-1, Bogota",
                    "Receptor Uno", "Carrera 1 #1-1", "Centro", "Cali", "3150000001",
                    2.0, 10.0, 20.0, 30.0, 100000.0, "Paquete entrega");

            // --- REGISTRAR_PAQUETE: segunda guia (ruta de novedad/reprogramacion) ---
            String guiaNovedad = registrarGuia(bodega,
                    "30000002", "Remitente Dos", "3009990002", "remitente.dos@correo.co",
                    "Calle 2 #2-2, Bogota",
                    "Receptor Dos", "Carrera 2 #2-2", "Norte", "Pasto", "3150000002",
                    1.5, 5.0, 5.0, 5.0, 50000.0, "Paquete novedad");

            afirmar(!guiaEntrega.equals(guiaNovedad),
                    "Las dos guias registradas deben tener numeros distintos",
                    guiaEntrega + " / " + guiaNovedad);

            // --- LISTAR_GUIAS: ambas guias aparecen EN_BODEGA ---
            String respListar = bodega.enviar("LISTAR_GUIAS");
            afirmar(respListar.startsWith("OK" + SEP),
                    "LISTAR_GUIAS debe responder OK|...", respListar);
            afirmar("EN_BODEGA".equals(estadoEnLista(respListar, guiaEntrega)),
                    "La guia de entrega debe iniciar EN_BODEGA", respListar);
            afirmar("EN_BODEGA".equals(estadoEnLista(respListar, guiaNovedad)),
                    "La guia de novedad debe iniciar EN_BODEGA", respListar);

            // --- DESPACHAR_RUTA: ambas guias pasan a EN_REPARTO ---
            String tramaDespachar = String.join(SEP,
                    "DESPACHAR_RUTA",
                    "RT-E2E-1",                       // idRuta
                    "Centro",                         // zona
                    "10000001",                       // cedulaMensajero semilla (Carlos)
                    guiaEntrega + "," + guiaNovedad); // dos guias
            String respDespachar = bodega.enviar(tramaDespachar);
            afirmar(respDespachar.startsWith("OK" + SEP),
                    "DESPACHAR_RUTA debe responder OK|...", respDespachar);
            String[] partesDespachar = respDespachar.split("\\|", -1);
            afirmar(partesDespachar.length >= 3
                            && "RT-E2E-1".equals(partesDespachar[1])
                            && "2".equals(partesDespachar[2]),
                    "DESPACHAR_RUTA debe devolver OK|RT-E2E-1|2", respDespachar);

            String respTrasDespacho = bodega.enviar("LISTAR_GUIAS");
            afirmar("EN_REPARTO".equals(estadoEnLista(respTrasDespacho, guiaEntrega)),
                    "Tras DESPACHAR_RUTA la guia de entrega debe estar EN_REPARTO",
                    respTrasDespacho);
            afirmar("EN_REPARTO".equals(estadoEnLista(respTrasDespacho, guiaNovedad)),
                    "Tras DESPACHAR_RUTA la guia de novedad debe estar EN_REPARTO",
                    respTrasDespacho);

            // ============================================================
            // CONJUNTO DE COMANDOS DE LA VISTA DE MENSAJERO
            // El mensajero observa el mismo estado compartido del servidor.
            // ============================================================

            // --- LISTAR_GUIAS desde el mensajero: ve las dos guias EN_REPARTO ---
            String respMensajeroLista = mensajero.enviar("LISTAR_GUIAS");
            afirmar("EN_REPARTO".equals(estadoEnLista(respMensajeroLista, guiaEntrega))
                            && "EN_REPARTO".equals(estadoEnLista(respMensajeroLista, guiaNovedad)),
                    "El mensajero debe ver ambas guias EN_REPARTO (estado compartido)",
                    respMensajeroLista);

            // --- ENTREGADO: la primera guia pasa a ENTREGADO ---
            String tramaEntregado = String.join(SEP,
                    "ENTREGADO",
                    guiaEntrega,
                    "Receptor Final Uno",   // nombreReceptor
                    "CC-10000001");         // documentoReceptor
            String respEntregado = mensajero.enviar(tramaEntregado);
            afirmar(respEntregado.startsWith("OK" + SEP),
                    "ENTREGADO debe responder OK|...", respEntregado);
            String[] partesEntregado = respEntregado.split("\\|", -1);
            afirmar(partesEntregado.length >= 3
                            && guiaEntrega.equals(partesEntregado[1])
                            && "ENTREGADO".equals(partesEntregado[2]),
                    "ENTREGADO debe devolver OK|numeroGuia|ENTREGADO", respEntregado);

            // --- NOVEDAD (1): primer intento fallido -> REPROGRAMADO ---
            String respNovedad1 = mensajero.enviar(String.join(SEP,
                    "NOVEDAD", guiaNovedad, "DESTINATARIO_AUSENTE", "No estaba el receptor"));
            afirmar(respNovedad1.startsWith("OK" + SEP),
                    "NOVEDAD debe responder OK|...", respNovedad1);
            String[] partesNovedad1 = respNovedad1.split("\\|", -1);
            // Protocolo NOVEDAD: OK|numeroGuia|estadoResultante|contadorIntentos
            afirmar(partesNovedad1.length >= 4 && guiaNovedad.equals(partesNovedad1[1]),
                    "NOVEDAD debe devolver OK|numeroGuia|estado|intentos", respNovedad1);
            afirmar("REPROGRAMADO".equals(partesNovedad1[2]) && "1".equals(partesNovedad1[3]),
                    "El primer intento fallido debe dejar la guia REPROGRAMADO con 1 intento",
                    respNovedad1);

            // --- NOVEDAD (2): segundo intento fallido -> sigue REPROGRAMADO ---
            String respNovedad2 = mensajero.enviar(String.join(SEP,
                    "NOVEDAD", guiaNovedad, "FUERZA_MAYOR", "Via cerrada"));
            String[] partesNovedad2 = respNovedad2.split("\\|", -1);
            afirmar(partesNovedad2.length >= 4
                            && "REPROGRAMADO".equals(partesNovedad2[2])
                            && "2".equals(partesNovedad2[3]),
                    "El segundo intento fallido debe seguir REPROGRAMADO con 2 intentos",
                    respNovedad2);

            // --- NOVEDAD (3): tercer intento fallido -> EN_CUSTODIA_DEVOLUCION (Req 6.3) ---
            String respNovedad3 = mensajero.enviar(String.join(SEP,
                    "NOVEDAD", guiaNovedad, "DESTINATARIO_AUSENTE", "Tercer intento sin exito"));
            String[] partesNovedad3 = respNovedad3.split("\\|", -1);
            afirmar(partesNovedad3.length >= 4
                            && "EN_CUSTODIA_DEVOLUCION".equals(partesNovedad3[2])
                            && "3".equals(partesNovedad3[3]),
                    "El tercer intento fallido debe dejar la guia EN_CUSTODIA_DEVOLUCION",
                    respNovedad3);

            // ============================================================
            // CONSULTA FINAL DESDE BODEGA (CONSULTAR_GUIA) Y PROGRESION
            // ============================================================

            // --- CONSULTAR_GUIA de la guia entregada: refleja ENTREGADO ---
            String respConsultarEntrega =
                    bodega.enviar("CONSULTAR_GUIA" + SEP + guiaEntrega);
            afirmar(respConsultarEntrega.startsWith("OK" + SEP),
                    "CONSULTAR_GUIA debe responder OK|...", respConsultarEntrega);
            String[] detalleEntrega = cargaDe(respConsultarEntrega).split("\\^", -1);
            afirmar(detalleEntrega.length >= 2
                            && guiaEntrega.equals(detalleEntrega[0])
                            && "ENTREGADO".equals(detalleEntrega[1]),
                    "CONSULTAR_GUIA debe reportar la guia de entrega como ENTREGADO",
                    respConsultarEntrega);

            // --- CONSULTAR_GUIA de la guia con novedades: EN_CUSTODIA_DEVOLUCION + historial ---
            String respConsultarNovedad =
                    bodega.enviar("CONSULTAR_GUIA" + SEP + guiaNovedad);
            String[] partesConsultarNovedad = respConsultarNovedad.split("\\|", -1);
            afirmar(partesConsultarNovedad.length >= 3,
                    "CONSULTAR_GUIA debe devolver OK|detalle|historial", respConsultarNovedad);
            String[] detalleNovedad = partesConsultarNovedad[1].split("\\^", -1);
            afirmar(detalleNovedad.length >= 3
                            && guiaNovedad.equals(detalleNovedad[0])
                            && "EN_CUSTODIA_DEVOLUCION".equals(detalleNovedad[1])
                            && "3".equals(detalleNovedad[2]),
                    "CONSULTAR_GUIA debe reportar la guia de novedad en EN_CUSTODIA_DEVOLUCION"
                            + " con 3 intentos", respConsultarNovedad);
            // El historial trae las tres novedades separadas por ';'.
            String[] historial = partesConsultarNovedad[2].split(";");
            afirmar(historial.length == 3,
                    "El historial de la guia de novedad debe contener tres eventos",
                    respConsultarNovedad);

            // ============================================================
            // CONTENIDO DEL ARCHIVO DE PERSISTENCIA RESULTANTE
            // ============================================================
            List<String> lineas = Files.readAllLines(archivoTemporal);

            String lineaEntrega = buscarLinea(lineas, "GUIA" + SEP + guiaEntrega + SEP);
            afirmar(lineaEntrega != null,
                    "El archivo debe contener la linea GUIA de la guia de entrega",
                    String.join("\\n", lineas));
            // Layout GUIA: GUIA|numero|fecha|estado|intentos|flete|...
            String[] camposEntrega = lineaEntrega.split("\\|", -1);
            afirmar(camposEntrega.length >= 5 && "ENTREGADO".equals(camposEntrega[3]),
                    "La guia de entrega persistida debe quedar ENTREGADO", lineaEntrega);

            String lineaNovedad = buscarLinea(lineas, "GUIA" + SEP + guiaNovedad + SEP);
            afirmar(lineaNovedad != null,
                    "El archivo debe contener la linea GUIA de la guia de novedad", lineaNovedad);
            String[] camposNovedad = lineaNovedad.split("\\|", -1);
            afirmar(camposNovedad.length >= 5
                            && "EN_CUSTODIA_DEVOLUCION".equals(camposNovedad[3])
                            && "3".equals(camposNovedad[4]),
                    "La guia de novedad persistida debe quedar EN_CUSTODIA_DEVOLUCION con 3 intentos",
                    lineaNovedad);

            String lineaRuta = buscarLinea(lineas, "RUTA" + SEP + "RT-E2E-1" + SEP);
            afirmar(lineaRuta != null,
                    "El archivo debe contener la linea RUTA despachada", String.join("\\n", lineas));
            afirmar(lineaRuta.contains(guiaEntrega) && lineaRuta.contains(guiaNovedad),
                    "La linea RUTA debe referenciar ambas guias despachadas", lineaRuta);

            // === Desconexion limpia de ambos clientes ===
            bodega.desconectar();
            mensajero.desconectar();
            afirmar(!bodega.isConectado() && !mensajero.isConectado(),
                    "Ambos controladores deben reportarse desconectados tras desconectar", null);
        } finally {
            // Limpieza: cierre de ambos controladores, parada del servidor y
            // borrado del archivo temporal. Nunca se toca el datos_servientrega.txt real.
            cerrarControlador(bodega);
            cerrarControlador(mensajero);
            if (servidor != null) {
                servidor.detener();
            }
            Files.deleteIfExists(archivoTemporal);
        }

        System.out.println("OK: Integracion extremo a extremo de ambos conjuntos de comandos"
                + " (bodega + mensajero)");
        System.out.println("Puerto de prueba: " + PUERTO);
    }

    /**
     * Registra una guia con {@code REGISTRAR_PAQUETE}, afirma la respuesta y el
     * flete calculado, y devuelve el numero de guia asignado.
     *
     * @return el numero de guia devuelto por el servidor
     */
    private static String registrarGuia(ControladorCliente controlador,
                                         String cliCedula, String cliNombre, String cliTelefono,
                                         String cliCorreo, String cliDireccion,
                                         String desNombre, String desDireccion, String desBarrio,
                                         String desCiudad, String desTelefono,
                                         double pesoKg, double altoCm, double anchoCm,
                                         double largoCm, double valorDeclarado, String descripcion) {
        String trama = String.join(SEP,
                "REGISTRAR_PAQUETE",
                cliCedula, cliNombre, cliTelefono, cliCorreo, cliDireccion,
                desNombre, desDireccion, desBarrio, desCiudad, desTelefono,
                String.valueOf(pesoKg), String.valueOf(altoCm), String.valueOf(anchoCm),
                String.valueOf(largoCm), String.valueOf(valorDeclarado), descripcion);
        String respuesta = controlador.enviar(trama);
        afirmar(respuesta.startsWith("OK" + SEP),
                "REGISTRAR_PAQUETE debe responder OK|...", respuesta);
        String[] partes = respuesta.split("\\|", -1);
        afirmar(partes.length >= 3,
                "REGISTRAR_PAQUETE debe devolver OK|numeroGuia|valorFlete", respuesta);
        String numeroGuia = partes[1];
        afirmar(!numeroGuia.isEmpty(),
                "El numero de guia devuelto no debe ser vacio", respuesta);
        // Flete esperado = 8500 + 1200*peso + 0.01*valorDeclarado (Req 5.2).
        double fleteEsperado = 8500.0 + 1200.0 * pesoKg + 0.01 * valorDeclarado;
        double fleteRecibido = Double.parseDouble(partes[2]);
        afirmar(Math.abs(fleteRecibido - fleteEsperado) < 0.001,
                "El flete devuelto no coincide con la formula esperada",
                "esperado=" + fleteEsperado + " recibido=" + fleteRecibido);
        return numeroGuia;
    }

    /** Devuelve la carga (todo lo que sigue al primer {@code |}) de una trama. */
    private static String cargaDe(String respuesta) {
        int corte = respuesta.indexOf('|');
        return corte < 0 ? "" : respuesta.substring(corte + 1);
    }

    /**
     * Busca en las filas {@code ^}-delimitadas la que empieza por la clave dada
     * (por ejemplo, la cedula de un mensajero) y devuelve sus columnas.
     *
     * @return las columnas de la fila, o {@code null} si no aparece
     */
    private static String[] columna(String[] filas, String clave) {
        for (String fila : filas) {
            String[] columnas = fila.split("\\^", -1);
            if (columnas.length > 0 && clave.equals(columnas[0])) {
                return columnas;
            }
        }
        return null;
    }

    /**
     * Extrae el estado de una guia de la respuesta de {@code LISTAR_GUIAS}.
     * El layout de fila es {@code numero^estado^intentos^receptor^ciudad^flete}.
     *
     * @return el nombre del estado, o {@code null} si la guia no aparece
     */
    private static String estadoEnLista(String respuesta, String numeroGuia) {
        String carga = cargaDe(respuesta);
        if (carga.isEmpty()) {
            return null;
        }
        for (String fila : carga.split(";")) {
            String[] columnas = fila.split("\\^", -1);
            if (columnas.length >= 2 && numeroGuia.equals(columnas[0])) {
                return columnas[1];
            }
        }
        return null;
    }

    /** Devuelve la primera linea que empieza por el prefijo dado, o {@code null}. */
    private static String buscarLinea(List<String> lineas, String prefijo) {
        for (String linea : lineas) {
            if (linea.startsWith(prefijo)) {
                return linea;
            }
        }
        return null;
    }

    /** Cierra un controlador en la limpieza, tolerando que el servidor ya no este. */
    private static void cerrarControlador(ControladorCliente controlador) {
        try {
            controlador.desconectar();
        } catch (RuntimeException ignorado) {
            // Mejor esfuerzo: el servidor pudo haberse detenido ya.
        }
    }

    /** Afirma una condicion; ante el fallo imprime el contraejemplo y aborta. */
    private static void afirmar(boolean condicion, String mensaje, String detalle) {
        if (!condicion) {
            System.err.println("FALLO integracion e2e: " + mensaje);
            if (detalle != null) {
                System.err.println("  Detalle: " + detalle);
            }
            throw new AssertionError("Integracion e2e fallo: " + mensaje
                    + (detalle != null ? " | detalle=" + detalle : ""));
        }
    }

    /**
     * Replica embebida del bucle de aceptacion de {@link servidor.ServidorCentral}
     * para la prueba: abre un {@link ServerSocket} en el puerto 5000, inicializa
     * un {@link GestorLogistica} apuntado a un archivo de persistencia inyectado
     * (temporal) y lanza un hilo {@link ManejadorCliente} por conexion,
     * compartiendo el unico gestor. Permite un apagado limpio y no codifica el
     * archivo de produccion.
     */
    private static final class ServidorPrueba {

        private final ServerSocket serverSocket;
        private final GestorLogistica gestor;
        private final Thread hiloAceptacion;
        private final List<Thread> hilosManejadores = new ArrayList<>();
        private volatile boolean activo = true;

        private ServidorPrueba(ServerSocket serverSocket, GestorLogistica gestor) {
            this.serverSocket = serverSocket;
            this.gestor = gestor;
            this.hiloAceptacion = new Thread(this::bucleAceptacion, "ServidorPruebaE2E-accept");
            this.hiloAceptacion.setDaemon(true);
        }

        /**
         * Inicia el servidor de prueba en el puerto 5000 con el archivo de
         * persistencia indicado.
         *
         * @param rutaArchivo ruta del archivo de persistencia temporal a usar
         * @return la instancia iniciada, lista para aceptar conexiones
         * @throws IllegalStateException si el puerto 5000 ya esta en uso (por
         *         ejemplo, un ServidorCentral real en marcha), con un mensaje claro
         */
        static ServidorPrueba iniciar(String rutaArchivo) {
            GestorLogistica gestor = new GestorLogistica(rutaArchivo);
            gestor.inicializar();
            ServerSocket serverSocket;
            try {
                serverSocket = new ServerSocket(PUERTO);
            } catch (IOException e) {
                throw new IllegalStateException(
                        "No se pudo enlazar el puerto " + PUERTO + " para la prueba de integracion"
                                + " de extremo a extremo. Detenga cualquier ServidorCentral en"
                                + " marcha y reintente. Causa: " + e.getMessage(), e);
            }
            ServidorPrueba servidor = new ServidorPrueba(serverSocket, gestor);
            servidor.hiloAceptacion.start();
            return servidor;
        }

        private void bucleAceptacion() {
            while (activo) {
                try {
                    Socket cliente = serverSocket.accept();
                    Thread manejador = new Thread(new ManejadorCliente(cliente, gestor),
                            "ServidorPruebaE2E-manejador");
                    manejador.setDaemon(true);
                    synchronized (hilosManejadores) {
                        hilosManejadores.add(manejador);
                    }
                    manejador.start();
                } catch (IOException e) {
                    // Al cerrar el ServerSocket, accept() lanza y salimos del bucle.
                    if (activo) {
                        System.err.println("ServidorPruebaE2E: error aceptando conexion: "
                                + e.getMessage());
                    }
                    return;
                }
            }
        }

        /** Detiene el bucle de aceptacion y cierra el socket servidor quieto. */
        void detener() {
            activo = false;
            try {
                serverSocket.close();
            } catch (IOException ignorado) {
                // Cierre silencioso en la limpieza.
            }
            try {
                hiloAceptacion.join(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
