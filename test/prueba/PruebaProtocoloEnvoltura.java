package prueba;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

import modelo.GestorLogistica;
import servidor.ManejadorCliente;

/**
 * Prueba de ejemplo/integracion para el manejo de la envoltura del protocolo de
 * frames de {@link servidor.ManejadorCliente} (Requisitos 11.3, 11.4).
 *
 * <p>Arnes de ejemplo dependiente solo de la biblioteca estandar (sin librerias
 * externas), siguiendo la convencion del directorio {@code test/prueba}: un
 * {@code main} que ejecuta aserciones y aborta con {@link AssertionError} ante
 * el primer fallo.</p>
 *
 * <p>En lugar de simular el socket, conduce un {@link ManejadorCliente} real
 * sobre un par de sockets de bucle local: abre un {@link ServerSocket} en un
 * puerto efimero, acepta una conexion en un hilo y arranca alli el manejador,
 * mientras el lado cliente de la prueba envia frames con
 * {@link DataOutputStream#writeUTF(String)} y lee las respuestas con
 * {@link DataInputStream#readUTF()}. El {@link GestorLogistica} apunta a un
 * archivo de persistencia temporal (constructor con ruta), de modo que nunca se
 * toca el archivo real {@code datos_servientrega.txt}.</p>
 *
 * <p>Verifica tres invariantes de la envoltura:</p>
 * <ul>
 *   <li>cada comando procesado con exito devuelve un frame que empieza por
 *       {@code OK|} (Requisito 11.3);</li>
 *   <li>un comando que falla en el dominio devuelve un frame que empieza por
 *       {@code ERROR|} (Requisito 11.4);</li>
 *   <li>un frame estructuralmente malformado devuelve un frame que empieza por
 *       {@code ERROR|Trama malformada} (Requisito 11.4).</li>
 * </ul>
 */
public final class PruebaProtocoloEnvoltura {

    /** Separador de nivel superior de los frames, igual que en el manejador. */
    private static final String SEP = "|";

    private PruebaProtocoloEnvoltura() {
        // Clase de prueba: no instanciable.
    }

    public static void main(String[] args) throws Exception {
        File archivoTemporal = File.createTempFile("servientrega-protocolo-", ".txt");
        // inicializar() siembra datos solo cuando el archivo NO existe; lo
        // borramos para forzar la siembra determinista (GU-SEED-1, mensajero
        // con cedula 10000001).
        if (!archivoTemporal.delete()) {
            throw new IllegalStateException(
                    "No se pudo preparar el archivo temporal de prueba");
        }

        GestorLogistica gestor = new GestorLogistica(archivoTemporal.getAbsolutePath());
        gestor.inicializar();

        ServerSocket servidor = null;
        Socket cliente = null;
        Thread hiloManejador = null;
        try {
            servidor = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"));
            final ServerSocket servidorFinal = servidor;
            final GestorLogistica gestorFinal = gestor;

            // Hilo que acepta una conexion y la sirve con el manejador real.
            hiloManejador = new Thread(() -> {
                try {
                    Socket aceptado = servidorFinal.accept();
                    new ManejadorCliente(aceptado, gestorFinal).run();
                } catch (IOException e) {
                    // El cierre del ServerSocket al final puede interrumpir
                    // accept(); se ignora porque es parte del apagado normal.
                }
            }, "manejador-prueba");
            hiloManejador.setDaemon(true);
            hiloManejador.start();

            cliente = new Socket(InetAddress.getByName("127.0.0.1"),
                    servidor.getLocalPort());
            DataOutputStream salida = new DataOutputStream(cliente.getOutputStream());
            DataInputStream entrada = new DataInputStream(cliente.getInputStream());

            // --- EXITO: LISTAR_GUIAS devuelve OK| ---
            String rListar = intercambiar(salida, entrada, "LISTAR_GUIAS");
            afirmar(rListar.startsWith("OK" + SEP),
                    "LISTAR_GUIAS debe devolver un frame que empiece por 'OK|'",
                    rListar);

            // --- EXITO: LISTAR_MENSAJEROS devuelve OK| ---
            String rMensajeros = intercambiar(salida, entrada, "LISTAR_MENSAJEROS");
            afirmar(rMensajeros.startsWith("OK" + SEP),
                    "LISTAR_MENSAJEROS debe devolver un frame que empiece por 'OK|'",
                    rMensajeros);

            // --- EXITO: REGISTRAR_PAQUETE (17 campos) devuelve OK| ---
            String registrar = String.join(SEP,
                    "REGISTRAR_PAQUETE",
                    "20000099", "Remitente Prueba", "3000000000",
                    "remitente@correo.co", "Calle 1 #2-3, Bogota",
                    "Receptor Prueba", "Carrera 9 #10-11", "Centro", "Cali",
                    "3111111111",
                    "2.0", "10.0", "10.0", "10.0", "100000.0", "Caja de prueba");
            String rRegistrar = intercambiar(salida, entrada, registrar);
            afirmar(rRegistrar.startsWith("OK" + SEP),
                    "REGISTRAR_PAQUETE valido debe devolver un frame que empiece por 'OK|'",
                    rRegistrar);

            // --- EXITO: ENTREGADO sobre una guia sembrada devuelve OK| ---
            String entregado = String.join(SEP,
                    "ENTREGADO", "GU-SEED-1", "Pedro Nieto", "CC-999");
            String rEntregado = intercambiar(salida, entrada, entregado);
            afirmar(rEntregado.startsWith("OK" + SEP),
                    "ENTREGADO sobre una guia existente debe empezar por 'OK|'",
                    rEntregado);

            // --- EXITO: CONSULTAR_GUIA sobre una guia sembrada devuelve OK| ---
            String rConsulta = intercambiar(salida, entrada,
                    "CONSULTAR_GUIA" + SEP + "GU-SEED-2");
            afirmar(rConsulta.startsWith("OK" + SEP),
                    "CONSULTAR_GUIA sobre una guia existente debe empezar por 'OK|'",
                    rConsulta);

            // --- FALLO DE DOMINIO: ENTREGADO sobre guia inexistente -> ERROR| ---
            String entregadoInexistente = String.join(SEP,
                    "ENTREGADO", "GU-NO-EXISTE", "Alguien", "CC-000");
            String rEntregadoFallo = intercambiar(salida, entrada, entregadoInexistente);
            afirmar(rEntregadoFallo.startsWith("ERROR" + SEP),
                    "ENTREGADO sobre una guia inexistente debe empezar por 'ERROR|'",
                    rEntregadoFallo);
            afirmar(!rEntregadoFallo.startsWith("ERROR" + SEP + "Trama malformada"),
                    "Un fallo de dominio no debe reportarse como 'Trama malformada'",
                    rEntregadoFallo);

            // --- FALLO DE DOMINIO: CONSULTAR_GUIA de guia inexistente -> ERROR| ---
            String rConsultaFallo = intercambiar(salida, entrada,
                    "CONSULTAR_GUIA" + SEP + "GU-NO-EXISTE");
            afirmar(rConsultaFallo.startsWith("ERROR" + SEP),
                    "CONSULTAR_GUIA de una guia inexistente debe empezar por 'ERROR|'",
                    rConsultaFallo);

            // --- MALFORMADO: comando desconocido -> ERROR| (comando no reconocido) ---
            String rComandoDesconocido = intercambiar(salida, entrada, "COMANDO_INVENTADO");
            afirmar(rComandoDesconocido.startsWith("ERROR" + SEP),
                    "Un comando desconocido debe empezar por 'ERROR|'",
                    rComandoDesconocido);

            // --- MALFORMADO: faltan campos -> ERROR|Trama malformada ---
            // ENTREGADO exige 4 campos; enviamos solo 2.
            String rPocosCampos = intercambiar(salida, entrada,
                    "ENTREGADO" + SEP + "GU-SEED-3");
            afirmar(rPocosCampos.startsWith("ERROR" + SEP + "Trama malformada"),
                    "Un frame con pocos campos debe empezar por 'ERROR|Trama malformada'",
                    rPocosCampos);

            // --- MALFORMADO: motivo de novedad invalido -> ERROR|Trama malformada ---
            String novedadMala = String.join(SEP,
                    "NOVEDAD", "GU-SEED-3", "MOTIVO_QUE_NO_EXISTE", "obs");
            String rNovedadMala = intercambiar(salida, entrada, novedadMala);
            afirmar(rNovedadMala.startsWith("ERROR" + SEP + "Trama malformada"),
                    "Un motivo de novedad invalido debe empezar por 'ERROR|Trama malformada'",
                    rNovedadMala);

            // --- MALFORMADO: numero no numerico donde se espera numero ---
            // REGISTRAR_PAQUETE con peso no numerico (campo 11).
            String registrarMalo = String.join(SEP,
                    "REGISTRAR_PAQUETE",
                    "20000099", "Remitente Prueba", "3000000000",
                    "remitente@correo.co", "Calle 1 #2-3, Bogota",
                    "Receptor Prueba", "Carrera 9 #10-11", "Centro", "Cali",
                    "3111111111",
                    "no-es-numero", "10.0", "10.0", "10.0", "100000.0", "Caja");
            String rRegistrarMalo = intercambiar(salida, entrada, registrarMalo);
            afirmar(rRegistrarMalo.startsWith("ERROR" + SEP + "Trama malformada"),
                    "Un numero invalido debe empezar por 'ERROR|Trama malformada'",
                    rRegistrarMalo);

            // Cierre ordenado de la sesion del protocolo.
            salida.writeUTF("SALIR");
            salida.flush();

            cliente.close();
            cliente = null;

            hiloManejador.join(2000);
        } finally {
            cerrarSilencioso(cliente);
            cerrarSilencioso(servidor);
            if (hiloManejador != null && hiloManejador.isAlive()) {
                hiloManejador.interrupt();
            }
            // Nunca se toca datos_servientrega.txt: solo el archivo temporal.
            File temporal = new File(archivoTemporal.getAbsolutePath());
            if (temporal.exists() && !temporal.delete()) {
                temporal.deleteOnExit();
            }
        }

        System.out.println("OK: Prueba de envoltura del protocolo (Requisitos 11.3, 11.4)");
    }

    /**
     * Envia un frame de solicitud y devuelve el frame de respuesta leido.
     *
     * @param salida  flujo de salida hacia el manejador
     * @param entrada flujo de entrada desde el manejador
     * @param frame   el frame de solicitud a enviar
     * @return el frame de respuesta recibido
     * @throws IOException si falla el intercambio de E/S
     */
    private static String intercambiar(DataOutputStream salida, DataInputStream entrada,
                                       String frame) throws IOException {
        salida.writeUTF(frame);
        salida.flush();
        return entrada.readUTF();
    }

    /** Afirma una condicion; ante el fallo imprime el contraejemplo y aborta. */
    private static void afirmar(boolean condicion, String mensaje, String respuesta) {
        if (!condicion) {
            System.err.println("FALLO: " + mensaje);
            System.err.println("  Respuesta recibida: " + respuesta);
            throw new AssertionError(mensaje + " | respuesta=" + respuesta);
        }
    }

    /** Cierra un recurso ignorando cualquier fallo durante el apagado. */
    private static void cerrarSilencioso(AutoCloseable recurso) {
        if (recurso == null) {
            return;
        }
        try {
            recurso.close();
        } catch (Exception e) {
            // Ignorado durante el apagado de la prueba.
        }
    }
}
