package modelo;

/**
 * Abstracción de persona del dominio Servientrega. Reúne los datos de
 * identidad compartidos por los roles concretos (Cliente, Mensajero).
 *
 * <p>Pertenece al paquete {@code modelo} y, conforme a los requisitos 1.3 y
 * 1.4, no depende de componentes Swing ni de tipos de comunicación por sockets.
 */
public abstract class Persona {

    protected String cedula;
    protected String nombreCompleto;
    protected String telefono;
    protected String correo;

    /**
     * Inicializa los cuatro campos de identidad compartidos.
     *
     * @param cedula         documento de identidad de la persona
     * @param nombreCompleto nombre completo de la persona
     * @param telefono       teléfono de contacto
     * @param correo         correo electrónico
     */
    public Persona(String cedula, String nombreCompleto, String telefono, String correo) {
        this.cedula = cedula;
        this.nombreCompleto = nombreCompleto;
        this.telefono = telefono;
        this.correo = correo;
    }

    public String getCedula() {
        return cedula;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getCorreo() {
        return correo;
    }
}
