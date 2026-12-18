package modelo;

/**
 * Un único evento de entrega fallida registrado sobre una {@code Guia}. Captura
 * el motivo, las observaciones de texto libre y el momento en que ocurrió el
 * evento.
 *
 * <p>El campo {@code fechaHora} contiene una marca de tiempo con formato de
 * cadena (por ejemplo {@code "yyyy-MM-dd HH:mm:ss"}) para que viaje de ida y
 * vuelta por el archivo de persistencia de texto plano y el protocolo de
 * sockets como una copia de cadena pura (Requisitos 4.3, 4.4).</p>
 *
 * <p>Tipo de dominio puro: no depende de nada más que la biblioteca estándar y
 * no usa componentes Swing ni de sockets (Requisito 1.4).</p>
 */
public class Novedad {

    private final String idNovedad;
    private final String fechaHora;
    private final MotivoNovedad motivo;
    private final String observaciones;

    /**
     * Crea un evento de entrega fallida.
     *
     * @param idNovedad     identificador único de la novedad
     * @param fechaHora     marca de tiempo con formato de cuándo ocurrió el evento
     * @param motivo        el motivo que clasifica la entrega fallida
     * @param observaciones observaciones de texto libre que describen el evento
     */
    public Novedad(String idNovedad, String fechaHora, MotivoNovedad motivo, String observaciones) {
        this.idNovedad = idNovedad;
        this.fechaHora = fechaHora;
        this.motivo = motivo;
        this.observaciones = observaciones;
    }

    public String getIdNovedad() {
        return idNovedad;
    }

    public String getFechaHora() {
        return fechaHora;
    }

    /** @return el motivo que clasifica esta entrega fallida (Requisito 4.4). */
    public MotivoNovedad getMotivo() {
        return motivo;
    }

    /** @return las observaciones de texto libre que describen este evento (Requisito 4.4). */
    public String getObservaciones() {
        return observaciones;
    }
}
