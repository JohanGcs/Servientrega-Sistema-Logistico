package controlador;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ConnectException;
import java.net.Socket;

/**
 * Controlador del lado del cliente que encapsula el socket TCP y el manejo de
 * flujos entre una vista y el Servidor Central (Requisitos 12, 13).
 *
 * <p>Este controlador conoce únicamente el protocolo de comunicación: intercambia
 * tramas {@code String} en crudo sobre {@link DataInputStream}/{@link DataOutputStream}.
 * Depende solo de {@code java.net} y {@code java.io}; no importa las clases de
 * dominio de {@code modelo} ni tipos de Swing. El mensaje hacia el usuario queda a
 * cargo de la capa {@code vista}, que lee {@link #getUltimoMensaje()} y los
 * resultados booleanos o de excepción.
 *
 * <p>El controlador nunca llama a {@code System.exit}: todos los fallos de red se
 * exponen como valores de retorno o mensajes para que la vista activa siga en
 * ejecución (Requisito 13.3).
 */
public class ControladorCliente {

    /** Host destino del Servidor Central (Requisito 12.1). */
    private static final String HOST = "localhost";
    /** Puerto destino del Servidor Central (Requisito 12.1). */
    private static final int PUERTO = 5000;
    /** Trama enviada para solicitar una desconexión ordenada del servidor. */
    private static final String FRAME_SALIR = "SALIR";

    private Socket socket;
    private DataInputStream entrada;
    private DataOutputStream salida;
    private boolean conectado;

    /** Último mensaje de estado/error, leído por la vista para informar al usuario. */
    private String ultimoMensaje;

    /**
     * Abre un socket a {@code localhost:5000} y envuelve sus flujos
     * (Requisitos 12.1, 12.2).
     *
     * @return {@code true} cuando la conexión y los flujos quedan establecidos;
     *         {@code false} cuando el servidor no está disponible o la conexión
     *         falla por otra causa, en cuyo caso {@link #getUltimoMensaje()}
     *         contiene una explicación legible para el usuario (Requisito 13.2).
     */
    public boolean conectar() {
        try {
            socket = new Socket(HOST, PUERTO);
            entrada = new DataInputStream(socket.getInputStream());
            salida = new DataOutputStream(socket.getOutputStream());
            conectado = true;
            ultimoMensaje = "Conectado :" + PUERTO;
            return true;
        } catch (ConnectException ce) {
            conectado = false;
            ultimoMensaje = "Servidor no disponible (:" + PUERTO
                    + "). Inicie ServidorCentral.";
            return false;
        } catch (IOException ioe) {
            conectado = false;
            ultimoMensaje = "No se pudo conectar: " + ioe.getMessage();
            return false;
        }
    }

    /**
     * Envía una trama de solicitud y devuelve la trama de respuesta recibida del
     * Servidor Central (Requisito 12.3).
     *
     * @param frame la trama de solicitud a transmitir
     * @return la trama de respuesta leída del servidor
     * @throws RuntimeException si ocurre una {@link IOException} durante el
     *         intercambio; el mensaje describe el fallo de comunicación para que
     *         la vista activa pueda presentarlo (por ejemplo, con un
     *         {@code JOptionPane}). El controlador nunca llama a
     *         {@code System.exit} (Requisitos 13.1, 13.3).
     */
    public String enviar(String frame) {
        try {
            salida.writeUTF(frame);
            salida.flush();
            return entrada.readUTF();
        } catch (IOException ioe) {
            conectado = false;
            ultimoMensaje = "Fallo de comunicacion con el servidor: " + ioe.getMessage();
            throw new RuntimeException(ultimoMensaje, ioe);
        }
    }

    /**
     * Envía la trama {@code SALIR} y cierra los flujos y el socket de forma
     * silenciosa. Cualquier {@link IOException} lanzada al cerrar se ignora para
     * que el cierre nunca lance una excepción. Tras esta llamada el controlador
     * se reporta como desconectado.
     */
    public void desconectar() {
        try {
            if (salida != null) {
                salida.writeUTF(FRAME_SALIR);
                salida.flush();
            }
        } catch (IOException ignored) {

        }
        try {
            if (entrada != null) {
                entrada.close();
            }
        } catch (IOException ignored) {

        }
        try {
            if (salida != null) {
                salida.close();
            }
        } catch (IOException ignored) {

        }
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (IOException ignored) {

        }
        conectado = false;
    }

    /**
     * @return {@code true} mientras se mantenga una conexión activa con el servidor.
     */
    public boolean isConectado() {
        return conectado;
    }

    /**
     * @return el último mensaje de estado o error producido por
     *         {@link #conectar()} o {@link #enviar(String)}, para que la vista lo
     *         muestre; puede ser {@code null} antes de ejecutar cualquier operación.
     */
    public String getUltimoMensaje() {
        return ultimoMensaje;
    }
}
