package modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import util.UtilTexto;

/**
 * Guía de envío. Agrega las partes ({@link Cliente} remitente y
 * {@link Destinatario}), el {@link Paquete}, el estado del ciclo de vida
 * {@link EstadoGuia}, el valor de flete calculado o sobrescrito, y el historial
 * cronológico de novedades de entrega.
 *
 * <p>Tipo de dominio puro: no depende de nada más que la biblioteca estándar y
 * no usa componentes Swing ni de sockets (Requisito 1.4).</p>
 *
 * <p>Esta clase lleva los campos, constructores, cálculo del flete y los
 * accesores (Requisitos 5.1, 5.2, 5.3). El marcado de entrega y el
 * comportamiento de transición de novedades ({@code marcarEntregado},
 * {@code registrarNovedad}, {@code validarLimiteIntentos}) se implementan en la
 * misma clase (Requisitos 5.4, 6.1-6.4).</p>
 */
public class Guia {

    private final String numeroGuia;
    private final String fechaRegistro;
    private EstadoGuia estadoActual;
    private int contadorIntentos;
    private final double valorFlete;
    private final Paquete paquete;
    private final Destinatario destinatario;
    private final Cliente remitente;
    private final List<Novedad> historialNovedades;
    private String receptorNombre;
    private String receptorDocumento;

    /**
     * Crea una guía cuyo valor de flete se calcula a partir del paquete mediante
     * {@link #calcularFlete()} (Requisito 5.2).
     *
     * <p>Inicializa {@code estadoActual} en {@link EstadoGuia#EN_BODEGA},
     * {@code contadorIntentos} en 0, el historial de novedades como una lista
     * vacía y los campos del receptor como cadenas vacías (Requisito 5.1).</p>
     *
     * @param numeroGuia    identificador único de la guía
     * @param fechaRegistro marca de tiempo de registro con formato
     * @param remitente     el cliente de facturación / remitente
     * @param destinatario  el destinatario del envío
     * @param paquete       el paquete que se envía
     */
    public Guia(String numeroGuia, String fechaRegistro, Cliente remitente,
                Destinatario destinatario, Paquete paquete) {
        this.numeroGuia = numeroGuia;
        this.fechaRegistro = fechaRegistro;
        this.remitente = remitente;
        this.destinatario = destinatario;
        this.paquete = paquete;
        this.estadoActual = EstadoGuia.EN_BODEGA;
        this.contadorIntentos = 0;
        this.historialNovedades = new ArrayList<>();
        this.receptorNombre = "";
        this.receptorDocumento = "";
        this.valorFlete = calcularFlete();
    }

    /**
     * Crea una guía con un valor de flete explícito, omitiendo la fórmula
     * (Requisito 5.3). La usa el cargador de persistencia para restaurar el
     * flete almacenado de forma exacta.
     *
     * <p>Inicializa {@code estadoActual} en {@link EstadoGuia#EN_BODEGA},
     * {@code contadorIntentos} en 0, el historial de novedades como una lista
     * vacía y los campos del receptor como cadenas vacías (Requisito 5.1).</p>
     *
     * @param numeroGuia    identificador único de la guía
     * @param fechaRegistro marca de tiempo de registro con formato
     * @param remitente     el cliente de facturación / remitente
     * @param destinatario  el destinatario del envío
     * @param paquete       el paquete que se envía
     * @param valorFlete    el valor de flete explícito a usar tal cual
     */
    public Guia(String numeroGuia, String fechaRegistro, Cliente remitente,
                Destinatario destinatario, Paquete paquete, double valorFlete) {
        this.numeroGuia = numeroGuia;
        this.fechaRegistro = fechaRegistro;
        this.remitente = remitente;
        this.destinatario = destinatario;
        this.paquete = paquete;
        this.estadoActual = EstadoGuia.EN_BODEGA;
        this.contadorIntentos = 0;
        this.historialNovedades = new ArrayList<>();
        this.receptorNombre = "";
        this.receptorDocumento = "";
        this.valorFlete = valorFlete;
    }

    /**
     * Calcula el valor del flete a partir del peso del paquete y el valor
     * declarado (Requisito 5.2):
     * <pre>
     * valorFlete = 8500.0 + 1200.0 * pesoKg + 0.01 * valorDeclarado
     * </pre>
     *
     * @return el valor de flete calculado
     */
    public double calcularFlete() {
        return 8500.0
                + 1200.0 * paquete.getPesoKg()
                + 0.01 * paquete.getValorDeclarado();
    }

    public String getNumeroGuia() {
        return numeroGuia;
    }

    public EstadoGuia getEstadoActual() {
        return estadoActual;
    }

    public int getContadorIntentos() {
        return contadorIntentos;
    }

    public double getValorFlete() {
        return valorFlete;
    }

    public List<Novedad> getHistorialNovedades() {
        return historialNovedades;
    }

    public void setEstadoActual(EstadoGuia estadoActual) {
        this.estadoActual = estadoActual;
    }

    public String getFechaRegistro() {
        return fechaRegistro;
    }

    public Paquete getPaquete() {
        return paquete;
    }

    public Destinatario getDestinatario() {
        return destinatario;
    }

    public Cliente getRemitente() {
        return remitente;
    }

    public String getReceptorNombre() {
        return receptorNombre;
    }

    public String getReceptorDocumento() {
        return receptorDocumento;
    }

    /** Formato de marca de tiempo compartido por los ids de novedad y las marcas generadas. */
    private static final DateTimeFormatter FORMATO_FECHA_HORA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Marca esta guía como entregada, registrando la confirmación del receptor
     * (Requisito 5.4).
     *
     * <p>Establece {@code estadoActual} en {@link EstadoGuia#ENTREGADO} y guarda
     * el nombre y el documento del receptor.</p>
     *
     * @param nombreReceptor    el nombre de la persona que recibió el envío
     * @param documentoReceptor el documento de identidad del receptor
     */
    public void marcarEntregado(String nombreReceptor, String documentoReceptor) {
        this.estadoActual = EstadoGuia.ENTREGADO;
        this.receptorNombre = nombreReceptor;
        this.receptorDocumento = documentoReceptor;
    }

    /**
     * Registra un evento de entrega fallida (novedad) sobre esta guía
     * (Requisito 6.1).
     *
     * <p>Incrementa {@code contadorIntentos} en uno, añade una nueva
     * {@link Novedad} a {@code historialNovedades} con un id generado, la marca
     * de tiempo actual, el motivo dado y las observaciones saneadas, y luego
     * aplica las reglas de reprogramación / devolución mediante
     * {@link #validarLimiteIntentos(MotivoNovedad)}.</p>
     *
     * @param motivo        el motivo que clasifica la entrega fallida
     * @param observaciones observaciones de texto libre que describen el evento
     */
    public void registrarNovedad(MotivoNovedad motivo, String observaciones) {
        this.contadorIntentos++;
        String fechaHora = LocalDateTime.now().format(FORMATO_FECHA_HORA);
        String idNovedad = "NV-" + fechaHora + "-" + contadorIntentos;
        String observacionesSaneadas = UtilTexto.sanitizarNovedad(observaciones);
        historialNovedades.add(new Novedad(idNovedad, fechaHora, motivo, observacionesSaneadas));
        validarLimiteIntentos(motivo);
    }

    /**
     * Aplica las reglas de reprogramación y devolución después de registrar una
     * novedad (Requisitos 6.2, 6.3, 6.4), en la precedencia diseñada: un motivo
     * {@link MotivoNovedad#RECHAZADO} fuerza la custodia para devolución; de lo
     * contrario, alcanzar tres o más intentos fuerza la custodia para
     * devolución; en cualquier otro caso la guía se reprograma.
     *
     * @param motivo el motivo de la novedad recién registrada
     */
    private void validarLimiteIntentos(MotivoNovedad motivo) {
        if (motivo == MotivoNovedad.RECHAZADO) {
            this.estadoActual = EstadoGuia.EN_CUSTODIA_DEVOLUCION;
        } else if (contadorIntentos >= 3) {
            this.estadoActual = EstadoGuia.EN_CUSTODIA_DEVOLUCION;
        } else {
            this.estadoActual = EstadoGuia.REPROGRAMADO;
        }
    }

    void setContadorIntentos(int contadorIntentos) {
        this.contadorIntentos = contadorIntentos;
    }

    void setReceptorNombre(String receptorNombre) {
        this.receptorNombre = receptorNombre;
    }

    void setReceptorDocumento(String receptorDocumento) {
        this.receptorDocumento = receptorDocumento;
    }
}
