package prueba;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import modelo.EstadoGuia;
import modelo.GestorLogistica;
import modelo.Guia;
import modelo.Mensajero;

/**
 * Prueba unitaria (smoke test) de los datos semilla de
 * {@link modelo.GestorLogistica} (Requisitos 8.3, 8.4).
 *
 * <p>Arnes de prueba dependiente solo de la biblioteca estandar (JDK 17+, sin
 * librerias externas), con un metodo {@code main} que falla con un
 * {@link AssertionError} ante la primera condicion incumplida.</p>
 *
 * <p>Cuando no existe archivo de persistencia, {@code inicializar()} debe
 * poblar el estado con exactamente tres mensajeros con placas {@code KLO-452}
 * (Carlos Mendez), {@code MTR-891} (Andrea Gomez) y {@code BGT-109} (Luis
 * Rojas), y exactamente tres guias en estado {@link EstadoGuia#EN_BODEGA}.</p>
 *
 * <p>La prueba usa un archivo de persistencia temporal y unico para no
 * sobrescribir el archivo real {@code datos_servientrega.txt}; dicho archivo
 * temporal se elimina al finalizar.</p>
 */
public final class PruebaDatosSemilla {

    private PruebaDatosSemilla() {
        // Clase de prueba: no instanciable.
    }

    public static void main(String[] args) throws Exception {
        // Archivo de persistencia temporal y unico (no toca datos_servientrega.txt).
        File archivoTemporal = File.createTempFile("servientrega-semilla-", ".txt");
        // inicializar() siembra solo cuando el archivo NO existe: lo borramos
        // para forzar el camino de datos semilla, no el de carga.
        if (!archivoTemporal.delete()) {
            throw new AssertionError(
                    "No se pudo preparar el archivo temporal de prueba: "
                            + archivoTemporal.getAbsolutePath());
        }

        try {
            afirmar(!archivoTemporal.exists(),
                    "Precondicion: el archivo de persistencia no debe existir antes de inicializar",
                    archivoTemporal.getAbsolutePath());

            GestorLogistica gestor = new GestorLogistica(archivoTemporal.getAbsolutePath());
            gestor.inicializar();

            comprobarMensajeros(gestor);
            comprobarGuias(gestor);

            System.out.println("OK: Datos semilla (smoke test) - Requisitos 8.3, 8.4");
            System.out.println("Archivo temporal usado: " + archivoTemporal.getAbsolutePath());
        } finally {
            // Limpieza: eliminar el archivo temporal creado por guardarEnArchivo().
            if (archivoTemporal.exists() && !archivoTemporal.delete()) {
                archivoTemporal.deleteOnExit();
            }
        }
    }

    /**
     * Verifica que haya exactamente tres mensajeros disponibles con las placas
     * y nombres especificados (Requisito 8.3).
     */
    private static void comprobarMensajeros(GestorLogistica gestor) {
        List<Mensajero> disponibles = gestor.listarMensajerosDisponibles();

        afirmar(disponibles.size() == 3,
                "Se esperaban exactamente 3 mensajeros disponibles",
                "cantidad=" + disponibles.size());

        // Mapa placa -> nombre esperado.
        Set<String> placasEncontradas = new LinkedHashSet<>();
        for (Mensajero mensajero : disponibles) {
            placasEncontradas.add(mensajero.getPlacaVehiculo());
            String nombreEsperado = nombreEsperadoPorPlaca(mensajero.getPlacaVehiculo());
            afirmar(nombreEsperado != null,
                    "Placa inesperada en los datos semilla",
                    "placa=" + mensajero.getPlacaVehiculo());
            afirmar(nombreEsperado.equals(mensajero.getNombreCompleto()),
                    "El nombre del mensajero no coincide con la placa",
                    "placa=" + mensajero.getPlacaVehiculo()
                            + " nombre=" + mensajero.getNombreCompleto()
                            + " esperado=" + nombreEsperado);
            afirmar(mensajero.isDisponible(),
                    "El mensajero semilla debe estar disponible",
                    "placa=" + mensajero.getPlacaVehiculo());
        }

        afirmar(placasEncontradas.contains("KLO-452"),
                "Falta el mensajero con placa KLO-452",
                "placas=" + placasEncontradas);
        afirmar(placasEncontradas.contains("MTR-891"),
                "Falta el mensajero con placa MTR-891",
                "placas=" + placasEncontradas);
        afirmar(placasEncontradas.contains("BGT-109"),
                "Falta el mensajero con placa BGT-109",
                "placas=" + placasEncontradas);
        afirmar(placasEncontradas.size() == 3,
                "Se esperaban exactamente 3 placas distintas",
                "placas=" + placasEncontradas);
    }

    /** Devuelve el nombre esperado para una placa semilla, o {@code null}. */
    private static String nombreEsperadoPorPlaca(String placa) {
        return switch (placa) {
            case "KLO-452" -> "Carlos Mendez";
            case "MTR-891" -> "Andrea Gomez";
            case "BGT-109" -> "Luis Rojas";
            default -> null;
        };
    }

    /**
     * Verifica que haya exactamente tres guias, todas en estado
     * {@link EstadoGuia#EN_BODEGA} (Requisito 8.4).
     */
    private static void comprobarGuias(GestorLogistica gestor) {
        List<Guia> guias = gestor.listarGuias();

        afirmar(guias.size() == 3,
                "Se esperaban exactamente 3 guias semilla",
                "cantidad=" + guias.size());

        List<String> estados = new ArrayList<>();
        for (Guia guia : guias) {
            estados.add(String.valueOf(guia.getEstadoActual()));
            afirmar(guia.getEstadoActual() == EstadoGuia.EN_BODEGA,
                    "Toda guia semilla debe estar en estado EN_BODEGA",
                    "guia=" + guia.getNumeroGuia() + " estado=" + guia.getEstadoActual());
        }
    }

    /** Afirma una condicion; ante el fallo imprime el contexto y aborta. */
    private static void afirmar(boolean condicion, String mensaje, String contexto) {
        if (!condicion) {
            System.err.println("FALLO: " + mensaje);
            System.err.println("  Contexto: " + contexto);
            throw new AssertionError(mensaje + " | " + contexto);
        }
    }
}
