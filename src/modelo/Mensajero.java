package modelo;

/**
 * Mensajero que ejecuta las entregas de última milla. Especializa
 * {@link Persona} agregando la placa del vehículo y su disponibilidad para ser
 * asignado a rutas de reparto.
 *
 * <p>Pertenece al paquete {@code modelo} y, conforme a los requisitos 1.3 y
 * 1.4, no depende de componentes Swing ni de tipos de comunicación por sockets.
 */
public class Mensajero extends Persona {

    private String placaVehiculo;
    private boolean disponible;

    /**
     * Inicializa los datos de identidad heredados y la placa del vehículo. El
     * mensajero queda disponible por defecto al momento de su construcción.
     *
     * @param cedula         documento de identidad del mensajero
     * @param nombreCompleto nombre completo del mensajero
     * @param telefono       teléfono de contacto
     * @param correo         correo electrónico
     * @param placaVehiculo  placa del vehículo asignado
     */
    public Mensajero(String cedula, String nombreCompleto, String telefono, String correo,
                     String placaVehiculo) {
        super(cedula, nombreCompleto, telefono, correo);
        this.placaVehiculo = placaVehiculo;
        this.disponible = true;
    }

    public String getPlacaVehiculo() {
        return placaVehiculo;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }
}
