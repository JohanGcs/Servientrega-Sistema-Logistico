package prueba;

import java.util.Random;

import modelo.Cliente;
import modelo.Destinatario;
import modelo.EstadoGuia;
import modelo.Guia;
import modelo.Mensajero;
import modelo.Paquete;
import modelo.RutaReparto;

/**
 * Prueba basada en propiedades para el despacho de rutas de
 * {@link modelo.RutaReparto#despacharRuta()}.
 *
 * <p>Arnes generador-y-corredor dependiente solo de la biblioteca estandar
 * (sin librerias externas): usa {@link java.util.Random} con una semilla fija y
 * ejecuta al menos 100 iteraciones. Genera rutas con listas de guias de tamano
 * arbitrario (incluyendo vacias) y con estados iniciales variados.</p>
 *
 * <p>Verifica que, tras invocar {@code despacharRuta()}, toda guia de
 * {@code listaGuias} quede en estado {@link EstadoGuia#EN_REPARTO}
 * (Requisito 7.3).</p>
 */
// Feature: servientrega-logistica, Property 8: Dispatch sets every guía to EN_REPARTO
public final class PruebaDespachoEnReparto {

    /** Semilla fija para reproducibilidad de la prueba basada en propiedades. */
    private static final long SEMILLA = 20240611L;

    /** Numero de iteraciones generadas (minimo 100 por el diseno). */
    private static final int ITERACIONES = 500;

    /** Tamano maximo (exclusivo) de la lista de guias generada por ruta. */
    private static final int MAX_GUIAS = 12;

    /** Estados iniciales candidatos para cada guia antes del despacho. */
    private static final EstadoGuia[] ESTADOS_INICIALES = EstadoGuia.values();

    private PruebaDespachoEnReparto() {
        // Clase de prueba: no instanciable.
    }

    public static void main(String[] args) {
        Random aleatorio = new Random(SEMILLA);
        int iteracionesEjecutadas = 0;

        for (int i = 0; i < ITERACIONES; i++) {
            RutaReparto ruta = generarRuta(aleatorio, i);
            int cantidadGuias = ruta.getListaGuias().size();

            ruta.despacharRuta();

            for (Guia guia : ruta.getListaGuias()) {
                afirmar(guia.getEstadoActual() == EstadoGuia.EN_REPARTO,
                        "Una guia no quedo en estado EN_REPARTO tras despacharRuta()",
                        ruta, guia);
            }

            iteracionesEjecutadas++;

            // Registro ligero del caso con lista vacia para evidenciar que se
            // ejercita el borde de tamano 0.
            if (cantidadGuias == 0) {
                // Sin guias no hay nada que verificar; el despacho debe ser
                // un no-op que no lanza excepciones.
                afirmar(ruta.getListaGuias().isEmpty(),
                        "La ruta vacia no debe contener guias tras el despacho",
                        ruta, null);
            }
        }

        System.out.println("OK: Property 8 (Dispatch sets every guía to EN_REPARTO)");
        System.out.println("Semilla fija: " + SEMILLA);
        System.out.println("Iteraciones generadas: " + iteracionesEjecutadas);
    }

    /** Genera una ruta con una lista de guias de tamano 0..MAX_GUIAS-1. */
    private static RutaReparto generarRuta(Random aleatorio, int indice) {
        Mensajero mensajero = new Mensajero(
                "C-" + indice, "Mensajero " + indice, "3000000000",
                "mensajero" + indice + "@correo.co", "ABC-" + indice);
        RutaReparto ruta = new RutaReparto(
                "R-" + indice, "2024-06-11", "ZONA-" + (indice % 5), mensajero);

        int cantidadGuias = aleatorio.nextInt(MAX_GUIAS);
        for (int g = 0; g < cantidadGuias; g++) {
            Guia guia = generarGuia(aleatorio, indice, g);
            // Estado inicial arbitrario para asegurar que el despacho realiza
            // una transicion efectiva desde cualquier estado.
            guia.setEstadoActual(
                    ESTADOS_INICIALES[aleatorio.nextInt(ESTADOS_INICIALES.length)]);
            ruta.agregarGuia(guia);
        }
        return ruta;
    }

    /** Construye una guia de dominio con datos deterministas. */
    private static Guia generarGuia(Random aleatorio, int indiceRuta, int indiceGuia) {
        Cliente remitente = new Cliente(
                "CL-" + indiceRuta + "-" + indiceGuia, "Cliente", "3011111111",
                "cliente@correo.co", "Calle 1");
        Destinatario destinatario = new Destinatario(
                "Receptor", "Carrera 2", "Barrio", "Ciudad", "3022222222");
        double peso = 0.1 + aleatorio.nextInt(5000) / 100.0;
        double valor = aleatorio.nextInt(1_000_000);
        Paquete paquete = new Paquete(
                "PQ-" + indiceRuta + "-" + indiceGuia, peso, 10.0, 10.0, 10.0,
                valor, "Paquete");
        return new Guia(
                "G-" + indiceRuta + "-" + indiceGuia, "2024-06-11",
                remitente, destinatario, paquete);
    }

    /** Afirma una condicion; ante el fallo imprime el contraejemplo y aborta. */
    private static void afirmar(boolean condicion, String mensaje,
                                RutaReparto ruta, Guia guia) {
        if (!condicion) {
            System.err.println("FALLO Property 8: " + mensaje);
            System.err.println("  Contraejemplo (ruta): " + describir(ruta));
            if (guia != null) {
                System.err.println("  Guia: " + guia.getNumeroGuia()
                        + " estado=" + guia.getEstadoActual());
            }
            System.err.println("  Semilla fija: " + SEMILLA);
            throw new AssertionError("Property 8 fallo: " + mensaje
                    + " | ruta=" + describir(ruta));
        }
    }

    /** Resumen legible de la ruta para el contraejemplo. */
    private static String describir(RutaReparto ruta) {
        if (ruta == null) {
            return "<null>";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(ruta.getIdRuta()).append(" guias=").append(ruta.getListaGuias().size());
        sb.append(" [");
        boolean primero = true;
        for (Guia guia : ruta.getListaGuias()) {
            if (!primero) {
                sb.append(", ");
            }
            sb.append(guia.getNumeroGuia()).append(':').append(guia.getEstadoActual());
            primero = false;
        }
        sb.append(']');
        return sb.toString();
    }
}
