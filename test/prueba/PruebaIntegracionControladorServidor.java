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
 * Prueba de integracion de extremo a extremo para el controlador cliente contra
 * el servidor central real, cubriendo la secuencia operativa completa de una
 * guia (tarea 11.2).
 *
 * <p>Arnes de ejemplo/integracion dependiente solo de la biblioteca estandar
 * (sin librerias externas), siguiendo la convencion de las demas pruebas en
 * {@code test/prueba/}: un {@code main} que ejecuta aserciones con
 * {@code afirmar} e imprime {@code OK} al terminar.</p>
 *
 * <p>El controlador {@link controlador.ControladorCliente} tiene fijado
 * {@code localhost:5000} y el puerto 5000 es fijo por el Requisito 10.1. Para no
 * tocar jamas el archivo real {@code datos_servientrega.txt}, la prueba levanta
 * una instancia real del bucle de aceptacion del servidor en el puerto 5000
 * (igual que {@link servidor.ServidorCentral}, un {@link ServerSocket} que
 * lanza un hilo {@link servidor.ManejadorCliente} por conexion compartiendo un
 * unico {@link modelo.GestorLogistica}) pero apuntando ese gestor a un archivo
 * de persistencia TEMPORAL que se borra al final. No se invoca
 * {@code ServidorCentral.main} porque ese codifica el archivo de produccion.</p>
 *
 * <p>Verifica (Requisitos 10, 11, 12, 13.2, 13.3):</p>
 * <ul>
 *   <li>que {@code conectar()} sin servidor en marcha reporta no disponible
 *       (devuelve {@code false}) sin lanzar excepcion, y deja la aplicacion
 *       viva (Requisitos 13.2, 13.3);</li>
 *   <li>la secuencia {@code REGISTRAR_PAQUETE} -&gt; {@code LISTAR_GUIAS} -&gt;
 *       {@code DESPACHAR_RUTA} -&gt; {@code ENTREGADO} -&gt;
 *       {@code CONSULTAR_GUIA}, afirmando cada respuesta del servidor
 *       (Requisitos 11, 12);</li>
 *   <li>el contenido resultante del archivo de persistencia temporal: la guia
 *       quedo {@code ENTREGADO} y existe la linea {@code RUTA} (Requisitos 11.8,
 *       11.9).</li>
 * </ul>
 */
// Feature: servientrega-logistica, Task 11.2: Integration test register/dispatch/deliver/consult
public final class PruebaIntegracionControladorServidor {

    /** Puerto fijo del servidor central (Requisito 10.1); el controlador lo codifica. */
    private static final int PUERTO = 5000;

    /** Separador de nivel superior de las tramas del protocolo. */
    private static final String SEP = "|";

    private PruebaIntegracionControladorServidor() {
        // Clase de prueba: no instanciable.
    }

    public static void main(String[] args) throws Exception {
        // === Parte 1: conectar() sin servidor reporta no disponible (Req 13.2, 13.3) ===
        comprobarConectarSinServidor();

        // === Parte 2: secuencia completa contra el servidor real ===
        Path archivoTemporal = Files.createTempFile("datos_servientrega_prueba_", ".txt");
        // El gestor siembra y guarda cuando el archivo no existe; borramos el
        // temporal recien creado para forzar la siembra determinista.
        Files.deleteIfExists(archivoTemporal);

        ServidorPrueba servidor = null;
        ControladorCliente controlador = new ControladorCliente();
        try {
            servidor = ServidorPrueba.iniciar(archivoTemporal.toString());

            afirmar(controlador.conectar(),
                    "conectar() debe devolver true con el servidor en marcha",
                    controlador.getUltimoMensaje());
            afirmar(controlador.isConectado(),
                    "isConectado() debe ser true tras conectar con exito", null);

            // --- REGISTRAR_PAQUETE ---
            String tramaRegistrar = String.join(SEP,
                    "REGISTRAR_PAQUETE",
                    "20000099",                       // cliCedula
                    "Cliente Prueba",                 // cliNombre
                    "3009998877",                     // cliTelefono
                    "cliente.prueba@correo.co",       // cliCorreo
                    "Calle 1 #2-3, Bogota",           // cliDireccion
                    "Receptor Prueba",                // desNombre
                    "Carrera 9 #10-11",               // desDireccion
                    "Centro",                         // desBarrio
                    "Medellin",                       // desCiudad
                    "3158887766",                     // desTelefono
                    "2.0",                            // pesoKg
                    "10.0",                           // altoCm
                    "20.0",                           // anchoCm
                    "30.0",                           // largoCm
                    "100000.0",                       // valorDeclarado
                    "Caja de prueba");                // descripcion
            String respRegistrar = controlador.enviar(tramaRegistrar);
            afirmar(respRegistrar.startsWith("OK" + SEP),
                    "REGISTRAR_PAQUETE debe responder OK|...", respRegistrar);
            String[] partesRegistrar = respRegistrar.split("\\|", -1);
            afirmar(partesRegistrar.length >= 3,
                    "REGISTRAR_PAQUETE debe devolver OK|numeroGuia|valorFlete", respRegistrar);
            String numeroGuia = partesRegistrar[1];
            afirmar(!numeroGuia.isEmpty(),
                    "El numero de guia devuelto no debe ser vacio", respRegistrar);
            double valorFlete = Double.parseDouble(partesRegistrar[2]);
            // Flete esperado = 8500 + 1200*peso + 0.01*valorDeclarado (Req 5.2).
            double fleteEsperado = 8500.0 + 1200.0 * 2.0 + 0.01 * 100000.0;
            afirmar(Math.abs(valorFlete - fleteEsperado) < 0.001,
                    "El flete devuelto no coincide con la formula esperada",
                    "esperado=" + fleteEsperado + " recibido=" + valorFlete);

            // --- LISTAR_GUIAS: la nueva guia aparece EN_BODEGA ---
            String respListar = controlador.enviar("LISTAR_GUIAS");
            afirmar(respListar.startsWith("OK" + SEP),
                    "LISTAR_GUIAS debe responder OK|...", respListar);
            afirmar(filaDeGuia(respListar, numeroGuia) != null,
                    "LISTAR_GUIAS debe incluir la guia recien registrada", respListar);
            String[] filaInicial = filaDeGuia(respListar, numeroGuia);
            afirmar("EN_BODEGA".equals(filaInicial[1]),
                    "La guia recien registrada debe estar EN_BODEGA", respListar);

            // --- DESPACHAR_RUTA: la guia pasa a EN_REPARTO ---
            // Reusamos un mensajero semilla conocido (Carlos Mendez, cedula 10000001).
            String tramaDespachar = String.join(SEP,
                    "DESPACHAR_RUTA",
                    "RT-PRUEBA-1",   // idRuta
                    "Centro",        // zona
                    "10000001",      // cedulaMensajero (semilla)
                    numeroGuia);     // lista de guias (una)
            String respDespachar = controlador.enviar(tramaDespachar);
            afirmar(respDespachar.startsWith("OK" + SEP),
                    "DESPACHAR_RUTA debe responder OK|...", respDespachar);
            String[] partesDespachar = respDespachar.split("\\|", -1);
            afirmar(partesDespachar.length >= 3 && "RT-PRUEBA-1".equals(partesDespachar[1]),
                    "DESPACHAR_RUTA debe devolver OK|idRuta|cantidad", respDespachar);
            afirmar("1".equals(partesDespachar[2]),
                    "La ruta despachada debe contener exactamente una guia", respDespachar);

            String respListarTrasDespacho = controlador.enviar("LISTAR_GUIAS");
            String[] filaTrasDespacho = filaDeGuia(respListarTrasDespacho, numeroGuia);
            afirmar(filaTrasDespacho != null && "EN_REPARTO".equals(filaTrasDespacho[1]),
                    "Tras DESPACHAR_RUTA la guia debe estar EN_REPARTO",
                    respListarTrasDespacho);

            // --- ENTREGADO: la guia pasa a ENTREGADO ---
            String tramaEntregado = String.join(SEP,
                    "ENTREGADO",
                    numeroGuia,
                    "Receptor Final",   // nombreReceptor
                    "CC-55443322");     // documentoReceptor
            String respEntregado = controlador.enviar(tramaEntregado);
            afirmar(respEntregado.startsWith("OK" + SEP),
                    "ENTREGADO debe responder OK|...", respEntregado);
            String[] partesEntregado = respEntregado.split("\\|", -1);
            afirmar(partesEntregado.length >= 3
                            && numeroGuia.equals(partesEntregado[1])
                            && "ENTREGADO".equals(partesEntregado[2]),
                    "ENTREGADO debe devolver OK|numeroGuia|ENTREGADO", respEntregado);

            // --- CONSULTAR_GUIA: el detalle refleja el estado ENTREGADO ---
            String respConsultar = controlador.enviar("CONSULTAR_GUIA" + SEP + numeroGuia);
            afirmar(respConsultar.startsWith("OK" + SEP),
                    "CONSULTAR_GUIA debe responder OK|...", respConsultar);
            String[] partesConsultar = respConsultar.split("\\|", -1);
            afirmar(partesConsultar.length >= 2,
                    "CONSULTAR_GUIA debe devolver OK|detalle|historial", respConsultar);
            String[] detalle = partesConsultar[1].split("\\^", -1);
            afirmar(detalle.length >= 2 && numeroGuia.equals(detalle[0]),
                    "El detalle debe comenzar por el numero de guia consultado", respConsultar);
            afirmar("ENTREGADO".equals(detalle[1]),
                    "CONSULTAR_GUIA debe reportar la guia como ENTREGADO", respConsultar);

            // === Parte 3: contenido del archivo de persistencia resultante ===
            List<String> lineas = Files.readAllLines(archivoTemporal);

            String lineaGuia = buscarLinea(lineas, "GUIA" + SEP + numeroGuia + SEP);
            afirmar(lineaGuia != null,
                    "El archivo debe contener la linea GUIA de la guia registrada",
                    String.join("\\n", lineas));
            String[] camposGuia = lineaGuia.split("\\|", -1);
            // Layout GUIA: GUIA|numero|fecha|estado|intentos|flete|...
            afirmar(camposGuia.length >= 4 && "ENTREGADO".equals(camposGuia[3]),
                    "La guia persistida debe estar en estado ENTREGADO", lineaGuia);

            String lineaRuta = buscarLinea(lineas, "RUTA" + SEP + "RT-PRUEBA-1" + SEP);
            afirmar(lineaRuta != null,
                    "El archivo debe contener la linea RUTA despachada", lineaGuia);
            afirmar(lineaRuta.contains(numeroGuia),
                    "La linea RUTA debe referenciar la guia despachada", lineaRuta);

            controlador.desconectar();
            afirmar(!controlador.isConectado(),
                    "isConectado() debe ser false tras desconectar", null);
        } finally {
            // Limpieza: cierre del controlador, parada del servidor y borrado del
            // archivo temporal. Nunca se toca el datos_servientrega.txt real.
            try {
                controlador.desconectar();
            } catch (RuntimeException ignorado) {
                // Mejor esfuerzo: el servidor pudo haberse detenido ya.
            }
            if (servidor != null) {
                servidor.detener();
            }
            Files.deleteIfExists(archivoTemporal);
        }

        System.out.println("OK: Integracion controlador/servidor (registro/despacho/entrega/consulta)");
        System.out.println("Puerto de prueba: " + PUERTO);
    }

    /**
     * Verifica que {@code conectar()} sin ningun servidor escuchando reporta
     * servidor no disponible devolviendo {@code false} sin lanzar excepcion y
     * sin terminar la aplicacion (Requisitos 13.2, 13.3). Se ejecuta antes de
     * levantar el servidor de prueba.
     */
    private static void comprobarConectarSinServidor() {
        ControladorCliente controlador = new ControladorCliente();
        boolean resultado;
        try {
            resultado = controlador.conectar();
        } catch (RuntimeException e) {
            throw new AssertionError(
                    "conectar() sin servidor no debe lanzar excepcion: " + e.getMessage(), e);
        }
        afirmar(!resultado,
                "conectar() sin servidor debe devolver false (servidor no disponible)",
                String.valueOf(resultado));
        afirmar(!controlador.isConectado(),
                "isConectado() debe ser false cuando el servidor no esta disponible", null);
        afirmar(controlador.getUltimoMensaje() != null
                        && !controlador.getUltimoMensaje().isEmpty(),
                "conectar() fallido debe dejar un mensaje legible para la vista",
                controlador.getUltimoMensaje());
    }

    /**
     * Busca en la respuesta de {@code LISTAR_GUIAS} la fila de la guia indicada
     * y devuelve sus columnas separadas por {@code ^}.
     *
     * @param respuesta  la trama {@code OK|<filas>} devuelta por el servidor
     * @param numeroGuia el numero de guia buscado
     * @return las columnas de la fila, o {@code null} si la guia no aparece
     */
    private static String[] filaDeGuia(String respuesta, String numeroGuia) {
        int corte = respuesta.indexOf('|');
        if (corte < 0) {
            return null;
        }
        String carga = respuesta.substring(corte + 1);
        if (carga.isEmpty()) {
            return null;
        }
        for (String fila : carga.split(";")) {
            String[] columnas = fila.split("\\^", -1);
            if (columnas.length > 0 && numeroGuia.equals(columnas[0])) {
                return columnas;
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

    /** Afirma una condicion; ante el fallo imprime el contraejemplo y aborta. */
    private static void afirmar(boolean condicion, String mensaje, String detalle) {
        if (!condicion) {
            System.err.println("FALLO integracion: " + mensaje);
            if (detalle != null) {
                System.err.println("  Detalle: " + detalle);
            }
            throw new AssertionError("Integracion fallo: " + mensaje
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
            this.hiloAceptacion = new Thread(this::bucleAceptacion, "ServidorPrueba-accept");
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
                        "No se pudo enlazar el puerto " + PUERTO + " para la prueba de integracion."
                                + " Detenga cualquier ServidorCentral en marcha y reintente. Causa: "
                                + e.getMessage(), e);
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
                            "ServidorPrueba-manejador");
                    manejador.setDaemon(true);
                    synchronized (hilosManejadores) {
                        hilosManejadores.add(manejador);
                    }
                    manejador.start();
                } catch (IOException e) {
                    // Al cerrar el ServerSocket, accept() lanza y salimos del bucle.
                    if (activo) {
                        System.err.println("ServidorPrueba: error aceptando conexion: "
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
