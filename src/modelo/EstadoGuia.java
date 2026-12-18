package modelo;

/**
 * Estado del ciclo de vida enumerado de una {@code Guia} dentro del sistema de
 * logística de última milla de Servientrega.
 *
 * <p>Los valores modelan el vocabulario controlado de estados del envío, desde
 * la recepción en bodega, pasando por el despacho de ruta, hasta la entrega
 * final o la custodia para devolución (Requisito 4.1).</p>
 *
 * <p>Tipo de dominio puro: no depende de nada más que la biblioteca estándar y
 * no usa componentes Swing ni de sockets (Requisito 1.4).</p>
 */
public enum EstadoGuia {
    EN_BODEGA,
    EN_REPARTO,
    REPROGRAMADO,
    ENTREGADO,
    EN_CUSTODIA_DEVOLUCION
}
