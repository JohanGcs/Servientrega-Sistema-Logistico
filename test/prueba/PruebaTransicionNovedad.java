package prueba;

import java.util.Random;

import modelo.Cliente;
import modelo.Destinatario;
import modelo.EstadoGuia;
import modelo.Guia;
import modelo.MotivoNovedad;
import modelo.Paquete;

/**
 * Prueba basada en propiedades para la regla de transicion de estado tras
 * registrar una novedad en una {@link modelo.Guia}.
 *
 * <p>Arnes generador-y-corredor dependiente solo de la biblioteca estandar
 * (sin librerias externas): usa {@link java.util.Random} con una semilla fija y
 * ejecuta al menos 100 iteraciones. Cada iteracion construye una guia nueva y
 * le aplica una secuencia aleatoria de motivos de longitud variable (incluidas
 * secuencias que alcanzan exactamente el tercer intento).</p>
 *
 * <p>Tras cada llamada a {@code registrarNovedad(motivo, obs)} se verifica el
 * {@code getEstadoActual()} resultante segun la regla (Requisitos 6.2, 6.3,
 * 6.4):</p>
 * <ul>
 *   <li>{@link EstadoGuia#EN_CUSTODIA_DEVOLUCION} cuando el motivo es
 *       {@link MotivoNovedad#RECHAZADO}, O cuando el {@code contadorIntentos}
 *       posterior al incremento es mayor o igual a 3;</li>
 *   <li>en caso contrario (motivo ordinario con contador menor a 3),
 *       {@link EstadoGuia#REPROGRAMADO}.</li>
 * </ul>
 *
 * <p>Precedencia: {@code RECHAZADO} fuerza la custodia sin importar el
 * contador.</p>
 */
// Feature: servientrega-logistica, Property 7: Novelty state transition rule
public final class PruebaTransicionNovedad {

    /** Semilla fija para reproducibilidad de la prueba basada en propiedades. */
    private static final long SEMILLA = 20240719L;

    /** Numero de iteraciones generadas (minimo 100 por el diseno). */
    private static final int ITERACIONES = 500;

    /** Catalogo de motivos ordinarios (no fuerzan custodia por si solos). */
    private static final MotivoNovedad[] MOTIVOS_ORDINARIOS = {
            MotivoNovedad.DESTINATARIO_AUSENTE,
            MotivoNovedad.DIRECCION_ERRONEA,
            MotivoNovedad.FUERZA_MAYOR
    };

    /** Todos los motivos posibles, incluyendo {@code RECHAZADO}. */
    private static final MotivoNovedad[] TODOS_LOS_MOTIVOS = MotivoNovedad.values();

    private PruebaTransicionNovedad() {
        // Clase de prueba: no instanciable.
    }

    public static void main(String[] args) {
        Random aleatorio = new Random(SEMILLA);
        int iteracionesEjecutadas = 0;

        for (int i = 0; i < ITERACIONES; i++) {
            Guia guia = nuevaGuia();

            // Longitud de secuencia 1..5: cubre secuencias cortas y aquellas
            // que alcanzan o superan el tercer intento.
            int longitud = 1 + aleatorio.nextInt(5);
            MotivoNovedad[] secuencia = generarSecuencia(aleatorio, longitud);

            for (MotivoNovedad motivo : secuencia) {
                guia.registrarNovedad(motivo, "obs");

                int contadorTrasIncremento = guia.getContadorIntentos();
                EstadoGuia esperado = estadoEsperado(motivo, contadorTrasIncremento);
                EstadoGuia obtenido = guia.getEstadoActual();

                afirmar(obtenido == esperado,
                        "Estado resultante inesperado tras registrarNovedad",
                        motivo, contadorTrasIncremento, esperado, obtenido, secuencia);
            }

            iteracionesEjecutadas++;
        }

        // Casos limite deterministas: el tercer intento exacto con motivo
        // ordinario debe forzar custodia; RECHAZADO en el primer intento
        // tambien; un unico motivo ordinario debe reprogramar.
        comprobarTercerIntentoExacto();
        comprobarRechazoInmediato();
        comprobarReprogramacionSimple();

        System.out.println("OK: Property 7 (Novelty state transition rule)");
        System.out.println("Semilla fija: " + SEMILLA);
        System.out.println("Iteraciones generadas: " + iteracionesEjecutadas);
    }

    /**
     * Regla de transicion esperada (Requisitos 6.2, 6.3, 6.4) con la
     * precedencia de {@code RECHAZADO} sobre el conteo de intentos.
     */
    private static EstadoGuia estadoEsperado(MotivoNovedad motivo, int contadorTrasIncremento) {
        if (motivo == MotivoNovedad.RECHAZADO || contadorTrasIncremento >= 3) {
            return EstadoGuia.EN_CUSTODIA_DEVOLUCION;
        }
        return EstadoGuia.REPROGRAMADO;
    }

    /** Genera una secuencia aleatoria de motivos de la longitud dada. */
    private static MotivoNovedad[] generarSecuencia(Random aleatorio, int longitud) {
        MotivoNovedad[] secuencia = new MotivoNovedad[longitud];
        for (int i = 0; i < longitud; i++) {
            // Mezcla motivos ordinarios y RECHAZADO; sesgo hacia ordinarios
            // para ejercitar tambien la regla del tercer intento.
            if (aleatorio.nextInt(4) == 0) {
                secuencia[i] = MotivoNovedad.RECHAZADO;
            } else {
                secuencia[i] = MOTIVOS_ORDINARIOS[aleatorio.nextInt(MOTIVOS_ORDINARIOS.length)];
            }
        }
        return secuencia;
    }

    /** Construye una guia minima en estado {@code EN_BODEGA}. */
    private static Guia nuevaGuia() {
        Cliente remitente = new Cliente("1001", "Remitente", "300", "r@x.co", "Calle 1");
        Destinatario destinatario =
                new Destinatario("Receptor", "Carrera 2", "Centro", "Bogota", "301");
        Paquete paquete = new Paquete("P-1", 1.0, 10.0, 10.0, 10.0, 50000.0, "desc");
        return new Guia("G-1", "2024-07-19 10:00:00", remitente, destinatario, paquete);
    }

    private static void comprobarTercerIntentoExacto() {
        Guia guia = nuevaGuia();
        guia.registrarNovedad(MotivoNovedad.DESTINATARIO_AUSENTE, "1");
        afirmar(guia.getEstadoActual() == EstadoGuia.REPROGRAMADO,
                "Primer intento ordinario deberia reprogramar",
                MotivoNovedad.DESTINATARIO_AUSENTE, guia.getContadorIntentos(),
                EstadoGuia.REPROGRAMADO, guia.getEstadoActual(), null);
        guia.registrarNovedad(MotivoNovedad.DIRECCION_ERRONEA, "2");
        afirmar(guia.getEstadoActual() == EstadoGuia.REPROGRAMADO,
                "Segundo intento ordinario deberia reprogramar",
                MotivoNovedad.DIRECCION_ERRONEA, guia.getContadorIntentos(),
                EstadoGuia.REPROGRAMADO, guia.getEstadoActual(), null);
        guia.registrarNovedad(MotivoNovedad.FUERZA_MAYOR, "3");
        afirmar(guia.getEstadoActual() == EstadoGuia.EN_CUSTODIA_DEVOLUCION,
                "Tercer intento exacto deberia forzar custodia",
                MotivoNovedad.FUERZA_MAYOR, guia.getContadorIntentos(),
                EstadoGuia.EN_CUSTODIA_DEVOLUCION, guia.getEstadoActual(), null);
    }

    private static void comprobarRechazoInmediato() {
        Guia guia = nuevaGuia();
        guia.registrarNovedad(MotivoNovedad.RECHAZADO, "rechazo");
        afirmar(guia.getEstadoActual() == EstadoGuia.EN_CUSTODIA_DEVOLUCION,
                "RECHAZADO en el primer intento deberia forzar custodia",
                MotivoNovedad.RECHAZADO, guia.getContadorIntentos(),
                EstadoGuia.EN_CUSTODIA_DEVOLUCION, guia.getEstadoActual(), null);
    }

    private static void comprobarReprogramacionSimple() {
        Guia guia = nuevaGuia();
        guia.registrarNovedad(MotivoNovedad.FUERZA_MAYOR, "unico");
        afirmar(guia.getEstadoActual() == EstadoGuia.REPROGRAMADO,
                "Un unico motivo ordinario deberia reprogramar",
                MotivoNovedad.FUERZA_MAYOR, guia.getContadorIntentos(),
                EstadoGuia.REPROGRAMADO, guia.getEstadoActual(), null);
    }

    /** Afirma una condicion; ante el fallo imprime el contraejemplo y aborta. */
    private static void afirmar(boolean condicion, String mensaje, MotivoNovedad motivo,
                                int contador, EstadoGuia esperado, EstadoGuia obtenido,
                                MotivoNovedad[] secuencia) {
        if (!condicion) {
            System.err.println("FALLO Property 7: " + mensaje);
            System.err.println("  Motivo: " + motivo);
            System.err.println("  contadorIntentos (tras incremento): " + contador);
            System.err.println("  Estado esperado: " + esperado);
            System.err.println("  Estado obtenido: " + obtenido);
            System.err.println("  Secuencia: " + describirSecuencia(secuencia));
            System.err.println("  Semilla fija: " + SEMILLA);
            throw new AssertionError("Property 7 fallo: " + mensaje
                    + " | motivo=" + motivo + " contador=" + contador
                    + " esperado=" + esperado + " obtenido=" + obtenido
                    + " secuencia=" + describirSecuencia(secuencia));
        }
    }

    private static String describirSecuencia(MotivoNovedad[] secuencia) {
        if (secuencia == null) {
            return "<n/a>";
        }
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < secuencia.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(secuencia[i]);
        }
        return sb.append(']').toString();
    }
}
