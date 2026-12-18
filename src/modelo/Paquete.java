package modelo;

/**
 * Paquete del envío. Contiene las dimensiones físicas, el peso, el valor
 * declarado y la descripción del bulto transportado por una Guia.
 *
 * <p>Tipo de dominio puro: no depende de nada más que la biblioteca estándar y
 * no usa componentes Swing ni de sockets (Requisito 1.4).</p>
 */
public class Paquete {

    private final String idPaquete;
    private final double pesoKg;
    private final double altoCm;
    private final double anchoCm;
    private final double largoCm;
    private final double valorDeclarado;
    private final String descripcion;

    public Paquete(String idPaquete, double pesoKg, double altoCm, double anchoCm,
                   double largoCm, double valorDeclarado, String descripcion) {
        this.idPaquete = idPaquete;
        this.pesoKg = pesoKg;
        this.altoCm = altoCm;
        this.anchoCm = anchoCm;
        this.largoCm = largoCm;
        this.valorDeclarado = valorDeclarado;
        this.descripcion = descripcion;
    }

    /**
     * @return el volumen del paquete en centímetros cúbicos, calculado como el
     *         producto de {@code altoCm}, {@code anchoCm} y {@code largoCm}
     *         (Requisito 3.5).
     */
    public double calcularVolumen() {
        return altoCm * anchoCm * largoCm;
    }

    /** @return el peso del paquete en kilogramos (Requisito 3.6). */
    public double getPesoKg() {
        return pesoKg;
    }

    public double getValorDeclarado() {
        return valorDeclarado;
    }

    public double getAltoCm() {
        return altoCm;
    }

    public double getAnchoCm() {
        return anchoCm;
    }

    public double getLargoCm() {
        return largoCm;
    }

    public String getIdPaquete() {
        return idPaquete;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
