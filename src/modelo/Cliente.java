package modelo;

/**
 * Cliente de facturación y remitente de un envío. Especializa {@link Persona}
 * agregando la dirección a la que se factura el servicio.
 *
 * <p>Pertenece al paquete {@code modelo} y, conforme a los requisitos 1.3 y
 * 1.4, no depende de componentes Swing ni de tipos de comunicación por sockets.
 */
public class Cliente extends Persona {

    private String direccionFacturacion;

    /**
     * Inicializa los datos de identidad heredados y la dirección de facturación.
     *
     * @param cedula               documento de identidad del cliente
     * @param nombreCompleto       nombre completo del cliente
     * @param telefono             teléfono de contacto
     * @param correo               correo electrónico
     * @param direccionFacturacion dirección donde se factura el servicio
     */
    public Cliente(String cedula, String nombreCompleto, String telefono, String correo,
                   String direccionFacturacion) {
        super(cedula, nombreCompleto, telefono, correo);
        this.direccionFacturacion = direccionFacturacion;
    }

    public String getDireccionFacturacion() {
        return direccionFacturacion;
    }
}
