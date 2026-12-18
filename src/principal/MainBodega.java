package principal;

import javax.swing.SwingUtilities;

import vista.VistaBodega;

/**
 * Punto de entrada ejecutable de la estación de trabajo de bodega y despacho
 * (Requisitos 15.10, 17.2).
 *
 * <p>Abre {@link VistaBodega} sobre el Event Dispatch Thread mediante
 * {@link SwingUtilities#invokeLater(Runnable)}. La vista crea su propio
 * {@code ControladorCliente}, intenta conectar con el Servidor Central y muestra
 * el mensaje amigable si la conexión falla, por lo que aquí no se duplica ninguna
 * lógica de conexión.</p>
 */
public final class MainBodega {

    private MainBodega() {
    }

    /**
     * Lanza la estación de bodega en el Event Dispatch Thread.
     *
     * @param args argumentos de línea de comandos (no utilizados)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VistaBodega().setVisible(true));
    }
}
