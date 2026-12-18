package principal;

import javax.swing.SwingUtilities;

import vista.VistaMensajero;

/**
 * Punto de entrada ejecutable de la terminal de reparto de última milla
 * (Requisitos 16.8, 17.2).
 *
 * <p>Abre {@link VistaMensajero} sobre el Event Dispatch Thread mediante
 * {@link SwingUtilities#invokeLater(Runnable)}. La vista crea su propio
 * {@code ControladorCliente}, intenta conectar con el Servidor Central y muestra
 * el mensaje amigable si la conexión falla, por lo que aquí no se duplica ninguna
 * lógica de conexión.</p>
 */
public final class MainMensajero {

    private MainMensajero() {
    }

    /**
     * Lanza la terminal de reparto en el Event Dispatch Thread.
     *
     * @param args argumentos de línea de comandos (no utilizados)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VistaMensajero().setVisible(true));
    }
}
