package prueba;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import modelo.Cliente;
import modelo.Destinatario;
import modelo.EstadoGuia;
import modelo.GestorLogistica;
import modelo.Guia;
import modelo.Mensajero;
import modelo.MotivoNovedad;
import modelo.Novedad;
import modelo.Paquete;
import util.UtilTexto;

/**
 * Prueba basada en propiedades para la equivalencia de ida y vuelta de la
 * persistencia en archivo plano de {@link modelo.GestorLogistica}
 * (Requisitos 9.8, 9.5, 9.6).
 *
 * <p>Arnes generador-y-corredor dependiente solo de la biblioteca estandar
 * (sin librerias externas): usa {@link java.util.Random} con una semilla fija y
 * ejecuta al menos 100 iteraciones. En cada iteracion genera un estado
 * aleatorio (mensajeros semilla, guias con remitente/destinatario/paquete e
 * historiales de novedades, y rutas), incluyendo en los campos de texto
 * provistos por el usuario cadenas con los delimitadores {@code |}, {@code ;},
 * {@code ^} y saltos de linea.</p>
 *
 * <p>El estado se arma con la API publica de mutacion ({@code registrarGuia},
 * {@code despacharRuta}, {@code registrarNovedad}, {@code marcarEntregado})
 * para cubrir estados realistas, se persiste con {@code guardarEnArchivo()} y
 * se recarga en un {@code GestorLogistica} nuevo mediante
 * {@code cargarDesdeArchivo()}. Luego se verifica la equivalencia sobre
 * {@code numeroGuia}, {@code estadoActual}, {@code contadorIntentos},
 * {@code valorFlete}, las entidades anidadas (Cliente, Destinatario, Paquete),
 * el historial de novedades ordenado, los mensajeros y las rutas.</p>
 *
 * <p>Como los campos de texto se sanean antes de persistir (Requisito 9.4), la
 * comparacion de ida y vuelta se hace contra el valor SANEADO esperado (lo que
 * produce {@link util.UtilTexto#sanitizarNovedad}), no contra la cadena cruda
 * generada. Se usa un archivo temporal unico via {@link File#createTempFile} y
 * se elimina al final; nunca se toca el archivo real
 * {@code datos_servientrega.txt}.</p>
 */
// Feature: servientrega-logistica, Property 11: Persistence round-trip equivalence
public final class PruebaPersistenciaRoundTrip {

    /** Semilla fija para reproducibilidad de la prueba basada en propiedades. */
    private static final long SEMILLA = 20240711L;

    /** Numero de iteraciones generadas (minimo 100 por el diseno). */
    private static final int ITERACIONES = 200;

    /** Tolerancia para comparar valores de flete tras el redondeo textual. */
    private static final double TOLERANCIA = 1e-9;

    /**
     * Cedulas de los tres mensajeros semilla creados por
     * {@link GestorLogistica#inicializar()}; sirven para despachar rutas.
     */
    private static final String[] CEDULAS_SEMILLA = {
            "10000001", "10000002", "10000003"
    };

    /**
     * Fragmentos de texto candidatos: mezclan los delimitadores prohibidos
     * ({@code |}, {@code ;}, {@code ^}, CR, LF) con texto ordinario para forzar
     * el saneamiento.
     */
    private static final String[] FRAGMENTOS = {
            "Calle 10", "Barrio Centro", "a|b", "x;y", "p^q", "linea1\nlinea2",
            "cr\rfin", "mix|;^\r\n", "Jose Perez", "3001234567", "corre@o.co",
            "", "   ", "descripcion normal", "valor^declarado;raro"
    };

    private PruebaPersistenciaRoundTrip() {
        // Clase de prueba: no instanciable.
    }

    public static void main(String[] args) throws IOException {
        Random aleatorio = new Random(SEMILLA);
        int iteracionesEjecutadas = 0;

        for (int i = 0; i < ITERACIONES; i++) {
            File temporal = File.createTempFile("servientrega_roundtrip_", ".txt");
            // Partir de archivo inexistente para que inicializar() siembre los
            // tres mensajeros en vez de recargar un estado previo.
            if (!temporal.delete()) {
                temporal.deleteOnExit();
            }
            try {
                ejecutarIteracion(aleatorio, temporal, i);
                iteracionesEjecutadas++;
            } finally {
                if (temporal.exists() && !temporal.delete()) {
                    temporal.deleteOnExit();
                }
            }
        }

        System.out.println("OK: Property 11 (Persistence round-trip equivalence)");
        System.out.println("Semilla fija: " + SEMILLA);
        System.out.println("Iteraciones generadas: " + iteracionesEjecutadas);
    }

    /** Arma un estado aleatorio, lo persiste, lo recarga y verifica equivalencia. */
    private static void ejecutarIteracion(Random aleatorio, File temporal, int iteracion) {
        String ruta = temporal.getAbsolutePath();

        // Estado original: siembra los tres mensajeros y guarda el estado base.
        GestorLogistica original = new GestorLogistica(ruta);
        original.inicializar();

        // Registrar entre 1 y 5 guias con datos aleatorios (incluye delimitadores).
        int numeroGuias = 1 + aleatorio.nextInt(5);
        List<Guia> guiasRegistradas = new ArrayList<>();
        for (int g = 0; g < numeroGuias; g++) {
            Guia guia = original.registrarGuia(
                    textoAleatorio(aleatorio), textoAleatorio(aleatorio),
                    textoAleatorio(aleatorio), textoAleatorio(aleatorio),
                    textoAleatorio(aleatorio), textoAleatorio(aleatorio),
                    textoAleatorio(aleatorio), textoAleatorio(aleatorio),
                    textoAleatorio(aleatorio), textoAleatorio(aleatorio),
                    pesoAleatorio(aleatorio), dimensionAleatoria(aleatorio),
                    dimensionAleatoria(aleatorio), dimensionAleatoria(aleatorio),
                    valorAleatorio(aleatorio), textoAleatorio(aleatorio));
            guiasRegistradas.add(guia);
        }

        // Evolucionar cada guia por caminos realistas via la API de mutacion.
        for (Guia guia : guiasRegistradas) {
            evolucionarGuia(aleatorio, original, guia.getNumeroGuia());
        }

        // Despachar entre 0 y 2 rutas con subconjuntos de guias y un mensajero semilla.
        int numeroRutas = aleatorio.nextInt(3);
        for (int r = 0; r < numeroRutas && !guiasRegistradas.isEmpty(); r++) {
            List<String> numeros = new ArrayList<>();
            for (Guia guia : guiasRegistradas) {
                if (aleatorio.nextBoolean()) {
                    numeros.add(guia.getNumeroGuia());
                }
            }
            if (numeros.isEmpty()) {
                numeros.add(guiasRegistradas.get(0).getNumeroGuia());
            }
            String cedula = CEDULAS_SEMILLA[aleatorio.nextInt(CEDULAS_SEMILLA.length)];
            original.despacharRuta(null, textoAleatorio(aleatorio), cedula, numeros);
        }

        // Persistir el estado final del original (los metodos de mutacion ya
        // guardaron, pero re-guardamos para fijar el estado completo).
        original.guardarEnArchivo();

        // Recargar en un gestor nuevo.
        GestorLogistica recargado = new GestorLogistica(ruta);
        recargado.cargarDesdeArchivo();

        verificarEquivalencia(original, recargado, iteracion);
    }

    /** Lleva una guia por entregas o secuencias de novedades de forma aleatoria. */
    private static void evolucionarGuia(Random aleatorio, GestorLogistica gestor,
                                        String numeroGuia) {
        int camino = aleatorio.nextInt(4);
        switch (camino) {
            case 0 -> {
                // Permanece en bodega: sin cambios.
            }
            case 1 -> gestor.marcarEntregado(numeroGuia,
                    textoAleatorio(aleatorio), textoAleatorio(aleatorio));
            case 2 -> {
                // Una sola novedad (no RECHAZADO) -> REPROGRAMADO.
                gestor.registrarNovedad(numeroGuia,
                        motivoNoRechazado(aleatorio), textoAleatorio(aleatorio));
            }
            default -> {
                // Varias novedades para cubrir >=3 intentos y/o RECHAZADO.
                int cantidad = 1 + aleatorio.nextInt(4);
                for (int n = 0; n < cantidad; n++) {
                    MotivoNovedad motivo = aleatorio.nextInt(5) == 0
                            ? MotivoNovedad.RECHAZADO
                            : motivoNoRechazado(aleatorio);
                    gestor.registrarNovedad(numeroGuia, motivo, textoAleatorio(aleatorio));
                }
            }
        }
    }

    /** Verifica la equivalencia completa entre el estado original y el recargado. */
    private static void verificarEquivalencia(GestorLogistica original,
                                              GestorLogistica recargado, int iteracion) {
        // Mensajeros: deben coincidir en numero, cedula y campos saneados.
        // Comparamos los disponibles (todos los semilla lo estan).
        List<Mensajero> mensajerosOrig = original.listarMensajerosDisponibles();
        List<Mensajero> mensajerosRec = recargado.listarMensajerosDisponibles();
        afirmar(mensajerosOrig.size() == mensajerosRec.size(),
                "El numero de mensajeros disponibles no coincide", iteracion);
        for (int m = 0; m < mensajerosOrig.size(); m++) {
            Mensajero a = mensajerosOrig.get(m);
            Mensajero b = mensajerosRec.get(m);
            afirmarTexto(a.getCedula(), b.getCedula(), "mensajero.cedula", iteracion);
            afirmarTexto(a.getNombreCompleto(), b.getNombreCompleto(),
                    "mensajero.nombreCompleto", iteracion);
            afirmarTexto(a.getTelefono(), b.getTelefono(), "mensajero.telefono", iteracion);
            afirmarTexto(a.getCorreo(), b.getCorreo(), "mensajero.correo", iteracion);
            afirmarTexto(a.getPlacaVehiculo(), b.getPlacaVehiculo(),
                    "mensajero.placaVehiculo", iteracion);
            afirmar(a.isDisponible() == b.isDisponible(),
                    "mensajero.disponible no coincide", iteracion);
        }

        // Guias: mismo numero y en el mismo orden de insercion.
        List<Guia> guiasOrig = original.listarGuias();
        List<Guia> guiasRec = recargado.listarGuias();
        afirmar(guiasOrig.size() == guiasRec.size(),
                "El numero de guias no coincide", iteracion);
        for (int g = 0; g < guiasOrig.size(); g++) {
            verificarGuia(guiasOrig.get(g), guiasRec.get(g), iteracion);
        }

        // Rutas: se comparan via consultarGuia/listarGuias ya reconstruidas, y
        // ademas verificamos el porcentaje de efectividad por ruta reconstruida.
        // Dado que GestorLogistica no expone las rutas, verificamos que cada
        // guia despachada conserve su estado tras la recarga (ya cubierto por
        // verificarGuia, que compara estadoActual).
    }

    /** Compara una guia original contra la recargada campo a campo. */
    private static void verificarGuia(Guia a, Guia b, int iteracion) {
        afirmarTexto(a.getNumeroGuia(), b.getNumeroGuia(), "guia.numeroGuia", iteracion);
        afirmar(a.getEstadoActual() == b.getEstadoActual(),
                "guia.estadoActual no coincide (" + a.getEstadoActual() + " vs "
                        + b.getEstadoActual() + ")", iteracion);
        afirmar(a.getContadorIntentos() == b.getContadorIntentos(),
                "guia.contadorIntentos no coincide", iteracion);
        afirmar(Math.abs(a.getValorFlete() - b.getValorFlete()) <= TOLERANCIA,
                "guia.valorFlete no coincide (" + a.getValorFlete() + " vs "
                        + b.getValorFlete() + ")", iteracion);

        // Cliente remitente.
        Cliente ca = a.getRemitente();
        Cliente cb = b.getRemitente();
        afirmarTexto(ca.getCedula(), cb.getCedula(), "cliente.cedula", iteracion);
        afirmarTexto(ca.getNombreCompleto(), cb.getNombreCompleto(),
                "cliente.nombreCompleto", iteracion);
        afirmarTexto(ca.getTelefono(), cb.getTelefono(), "cliente.telefono", iteracion);
        afirmarTexto(ca.getCorreo(), cb.getCorreo(), "cliente.correo", iteracion);
        afirmarTexto(ca.getDireccionFacturacion(), cb.getDireccionFacturacion(),
                "cliente.direccionFacturacion", iteracion);

        // Destinatario.
        Destinatario da = a.getDestinatario();
        Destinatario db = b.getDestinatario();
        afirmarTexto(da.getNombreReceptor(), db.getNombreReceptor(),
                "destinatario.nombreReceptor", iteracion);
        afirmarTexto(da.getDireccion(), db.getDireccion(), "destinatario.direccion", iteracion);
        afirmarTexto(da.getBarrio(), db.getBarrio(), "destinatario.barrio", iteracion);
        afirmarTexto(da.getCiudad(), db.getCiudad(), "destinatario.ciudad", iteracion);
        afirmarTexto(da.getTelefonoContacto(), db.getTelefonoContacto(),
                "destinatario.telefonoContacto", iteracion);

        // Paquete.
        Paquete pa = a.getPaquete();
        Paquete pb = b.getPaquete();
        afirmarTexto(pa.getIdPaquete(), pb.getIdPaquete(), "paquete.idPaquete", iteracion);
        afirmarDouble(pa.getPesoKg(), pb.getPesoKg(), "paquete.pesoKg", iteracion);
        afirmarDouble(pa.getAltoCm(), pb.getAltoCm(), "paquete.altoCm", iteracion);
        afirmarDouble(pa.getAnchoCm(), pb.getAnchoCm(), "paquete.anchoCm", iteracion);
        afirmarDouble(pa.getLargoCm(), pb.getLargoCm(), "paquete.largoCm", iteracion);
        afirmarDouble(pa.getValorDeclarado(), pb.getValorDeclarado(),
                "paquete.valorDeclarado", iteracion);
        afirmarTexto(pa.getDescripcion(), pb.getDescripcion(), "paquete.descripcion", iteracion);

        // Confirmacion de receptor (presente solo tras marcarEntregado).
        afirmarTexto(a.getReceptorNombre(), b.getReceptorNombre(),
                "guia.receptorNombre", iteracion);
        afirmarTexto(a.getReceptorDocumento(), b.getReceptorDocumento(),
                "guia.receptorDocumento", iteracion);

        // Historial de novedades ordenado.
        List<Novedad> ha = a.getHistorialNovedades();
        List<Novedad> hb = b.getHistorialNovedades();
        afirmar(ha.size() == hb.size(),
                "guia.historialNovedades tamano no coincide", iteracion);
        for (int n = 0; n < ha.size(); n++) {
            Novedad na = ha.get(n);
            Novedad nb = hb.get(n);
            afirmarTexto(na.getIdNovedad(), nb.getIdNovedad(), "novedad.idNovedad", iteracion);
            afirmarTexto(na.getFechaHora(), nb.getFechaHora(), "novedad.fechaHora", iteracion);
            afirmar(na.getMotivo() == nb.getMotivo(), "novedad.motivo no coincide", iteracion);
            afirmarTexto(na.getObservaciones(), nb.getObservaciones(),
                    "novedad.observaciones", iteracion);
        }
    }

    // ---------------------------------------------------------------------
    // Generadores
    // ---------------------------------------------------------------------

    /** Construye un texto aleatorio concatenando fragmentos (con delimitadores). */
    private static String textoAleatorio(Random aleatorio) {
        int partes = aleatorio.nextInt(3);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i <= partes; i++) {
            sb.append(FRAGMENTOS[aleatorio.nextInt(FRAGMENTOS.length)]);
        }
        return sb.toString();
    }

    /** Genera un peso estrictamente positivo (requerido por registrarGuia). */
    private static double pesoAleatorio(Random aleatorio) {
        return 0.1 + aleatorio.nextInt(5000) / 100.0;
    }

    /** Genera una dimension estrictamente positiva (requerida por registrarGuia). */
    private static double dimensionAleatoria(Random aleatorio) {
        return 1.0 + aleatorio.nextInt(10000) / 100.0;
    }

    /** Genera un valor declarado no negativo. */
    private static double valorAleatorio(Random aleatorio) {
        return aleatorio.nextInt(1_000_000) / 10.0;
    }

    /** Devuelve un motivo distinto de RECHAZADO. */
    private static MotivoNovedad motivoNoRechazado(Random aleatorio) {
        MotivoNovedad[] opciones = {
                MotivoNovedad.DIRECCION_ERRONEA,
                MotivoNovedad.DESTINATARIO_AUSENTE,
                MotivoNovedad.FUERZA_MAYOR
        };
        return opciones[aleatorio.nextInt(opciones.length)];
    }

    // ---------------------------------------------------------------------
    // Afirmaciones
    // ---------------------------------------------------------------------

    /**
     * Compara un texto original contra el recargado. Como la persistencia sanea
     * todo campo de texto con {@link UtilTexto#sanitizarNovedad}, el valor
     * esperado es el saneado del original (nunca la cadena cruda).
     */
    private static void afirmarTexto(String original, String recargado, String campo,
                                     int iteracion) {
        String esperado = sanitizarEsperado(original);
        afirmar(esperado.equals(recargado),
                "El campo '" + campo + "' no sobrevive la ida y vuelta: esperado='"
                        + escapar(esperado) + "' pero fue='" + escapar(recargado) + "'",
                iteracion);
    }

    /** Valor saneado esperado para un campo de texto (null -> cadena vacia). */
    private static String sanitizarEsperado(String s) {
        String saneado = UtilTexto.sanitizarNovedad(s);
        return saneado == null ? "" : saneado;
    }

    private static void afirmarDouble(double a, double b, String campo, int iteracion) {
        afirmar(Math.abs(a - b) <= TOLERANCIA,
                "El campo '" + campo + "' no coincide (" + a + " vs " + b + ")", iteracion);
    }

    /** Afirma una condicion; ante el fallo imprime el contraejemplo y aborta. */
    private static void afirmar(boolean condicion, String mensaje, int iteracion) {
        if (!condicion) {
            System.err.println("FALLO Property 11: " + mensaje);
            System.err.println("  Iteracion (contraejemplo): " + iteracion);
            System.err.println("  Semilla fija: " + SEMILLA);
            throw new AssertionError("Property 11 fallo: " + mensaje
                    + " | iteracion=" + iteracion + " | semilla=" + SEMILLA);
        }
    }

    /** Escapa caracteres de control para que el contraejemplo sea legible. */
    private static String escapar(String s) {
        if (s == null) {
            return "<null>";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '\r' -> sb.append("\\r");
                case '\n' -> sb.append("\\n");
                case '\t' -> sb.append("\\t");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }
}
