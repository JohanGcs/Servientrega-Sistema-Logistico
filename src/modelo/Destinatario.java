package modelo;

/**
 * Destinatario del envío. Contiene los datos de direccionamiento del destino de
 * una Guia.
 *
 * <p>Tipo de dominio puro: no depende de nada más que la biblioteca estándar y
 * no usa componentes Swing ni de sockets (Requisito 1.4).</p>
 */
public class Destinatario {

    private final String nombreReceptor;
    private final String direccion;
    private final String barrio;
    private final String ciudad;
    private final String telefonoContacto;

    public Destinatario(String nombreReceptor, String direccion, String barrio,
                        String ciudad, String telefonoContacto) {
        this.nombreReceptor = nombreReceptor;
        this.direccion = direccion;
        this.barrio = barrio;
        this.ciudad = ciudad;
        this.telefonoContacto = telefonoContacto;
    }

    /** @return el nombre del receptor (Requisito 3.2). */
    public String getNombreReceptor() {
        return nombreReceptor;
    }

    /**
     * @return la dirección combinada compuesta por {@code direccion},
     *         {@code barrio} y {@code ciudad} (Requisito 3.3).
     */
    public String getDireccionCompleta() {
        return direccion + ", " + barrio + ", " + ciudad;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getBarrio() {
        return barrio;
    }

    public String getCiudad() {
        return ciudad;
    }

    public String getTelefonoContacto() {
        return telefonoContacto;
    }
}
