package servidor;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import modelo.GestorLogistica;

/**
 * Punto de entrada ejecutable del servidor central de Servientrega (Requisitos
 * 10.5, 17.2). Es dueño de la única instancia compartida de
 * {@link GestorLogistica}, escucha a las estaciones de trabajo cliente en el
 * puerto TCP 5000 y lanza un hilo {@link ManejadorCliente} por cada conexión
 * aceptada.
 *
 * <p>Todos los hilos de manejo comparten el único {@code GestorLogistica} para
 * que cada registro, despacho, entrega y novedad se aplique sobre el mismo
 * estado en memoria y se persista en el mismo archivo (Requisito 10.4). El
 * gestor se inicializa una vez al arrancar mediante
 * {@link GestorLogistica#inicializar()}, cargando los datos persistidos cuando
 * existen o sembrando y guardando en caso contrario (Requisito 10.1).</p>
 *
 * <p>El bucle de aceptación es resiliente (Requisito 10.3): una
 * {@link IOException} en un único {@code accept()} o arranque de hilo se registra
 * en {@code System.err} y el bucle continúa, de modo que una conexión defectuosa
 * nunca derriba el servidor. El try-with-resources externo es dueño del
 * {@link ServerSocket}; un fallo al enlazar el puerto (por ejemplo, el puerto ya
 * está en uso) se reporta con un mensaje claro y termina el proceso de forma
 * limpia en vez de lanzar fuera de {@code main}.</p>
 */
public class ServidorCentral {

    /** Puerto TCP en el que escucha el servidor central (Requisito 10.2). */
    private static final int PUERTO = 5000;

    /** Clase utilitaria: no instanciable. */
    private ServidorCentral() {
    }

    /**
     * Arranca el servidor central: inicializa el estado logístico compartido,
     * enlaza el socket de escucha y atiende conexiones hasta que se termina el
     * proceso.
     *
     * @param args ignorados; el servidor no recibe argumentos de línea de comandos
     */
    public static void main(String[] args) {
        GestorLogistica gestor = new GestorLogistica();
        gestor.inicializar();

        System.out.println("Servidor Central Servientrega en puerto " + PUERTO + "...");

        try (ServerSocket servidor = new ServerSocket(PUERTO)) {
            while (true) {
                try {
                    Socket cliente = servidor.accept();
                    System.out.println("Conexion entrante: " + cliente.getInetAddress());
                    new Thread(new ManejadorCliente(cliente, gestor)).start();
                } catch (IOException e) {

                    System.err.println("Error aceptando conexion: " + e.getMessage());
                }
            }
        } catch (IOException e) {

            System.err.println("No se pudo iniciar el servidor en el puerto "
                    + PUERTO + ": " + e.getMessage());
        }
    }
}
