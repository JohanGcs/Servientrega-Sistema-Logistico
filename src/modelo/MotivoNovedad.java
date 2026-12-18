package modelo;

/**
 * Motivo enumerado de una {@code Novedad} (evento de entrega fallida) dentro del
 * sistema de logística de última milla de Servientrega.
 *
 * <p>Los valores modelan el vocabulario controlado de motivos de fallo que
 * determinan las decisiones de reprogramación y custodia para devolución
 * (Requisito 4.2).</p>
 *
 * <p>Tipo de dominio puro: no depende de nada más que la biblioteca estándar y
 * no usa componentes Swing ni de sockets (Requisito 1.4).</p>
 */
public enum MotivoNovedad {
    DIRECCION_ERRONEA,
    DESTINATARIO_AUSENTE,
    FUERZA_MAYOR,
    RECHAZADO
}
