package modelo;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import util.UtilTexto;

/**
 * Estado en memoria autoritativo del sistema de logística y único punto de
 * coordinación para lecturas, escrituras y persistencia (Requisitos 8, 9).
 *
 * <p>Contiene el inventario de guías, las rutas activas y los mensajeros
 * registrados en {@link LinkedHashMap} con orden de inserción, de modo que los
 * volcados de tabla y el archivo de persistencia mantengan un orden estable. Una
 * única instancia compartida vive en {@code servidor.ServidorCentral}; todas las
 * operaciones de mutación y de listado están {@code synchronized} sobre esta
 * instancia para que las dos estaciones de trabajo observen una instantánea
 * consistente aun mientras un escritor está activo (Requisito 8.2).</p>
 *
 * <p>Tipo {@code modelo} puro: depende únicamente de la biblioteca estándar y no
 * usa componentes Swing ni de sockets (Requisito 1.4). Los datos semilla, la
 * persistencia ({@code guardarEnArchivo}/{@code cargarDesdeArchivo}) y las
 * operaciones de mutación ({@code registrarGuia}, {@code despacharRuta},
 * {@code marcarEntregado}, {@code registrarNovedad}) están implementadas en esta
 * misma clase y pueden leer y escribir directamente los campos declarados aquí.</p>
 *
 * <p>Esta clase implementa los campos de estado, los métodos sincronizados de
 * lectura/listado y las utilidades de identificador/marca de tiempo (Requisitos
 * 8.1, 8.2).</p>
 */
public class GestorLogistica {

    /** Formato de marcas de tiempo legibles almacenadas: {@code yyyy-MM-dd HH:mm:ss}. */
    private static final DateTimeFormatter FORMATO_FECHA_HORA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** Marca de tiempo compacta usada dentro de los identificadores generados: {@code yyyyMMddHHmmss}. */
    private static final DateTimeFormatter FORMATO_ID_COMPACTO =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    /** Inventario de guías indexado por {@code numeroGuia} (orden de inserción). */
    private final Map<String, Guia> inventarioGuias = new LinkedHashMap<>();

    /** Rutas de reparto activas indexadas por {@code idRuta} (orden de inserción). */
    private final Map<String, RutaReparto> rutasActivas = new LinkedHashMap<>();

    /** Mensajeros registrados indexados por cédula (orden de inserción). */
    private final Map<String, Mensajero> mensajerosRegistrados = new LinkedHashMap<>();

    /** Nombre por defecto del archivo de persistencia de texto plano (Requisito 8.1). */
    static final String ARCHIVO_PERSISTENCIA_POR_DEFECTO = "datos_servientrega.txt";

    /** Ruta del archivo de persistencia de texto plano (Requisito 8.1). */
    private final String rutaArchivoPersistencia;

    /**
     * Contador de secuencia por ejecución que desambigua los identificadores
     * generados dentro del mismo segundo, evitando colisiones cuando se crean
     * varias guías o paquetes en rápida sucesión.
     */
    private int secuenciaId = 0;

    /**
     * Crea un gestor vacío respaldado por el archivo de persistencia por defecto
     * {@code datos_servientrega.txt}; el estado se puebla con datos semilla o con
     * una carga.
     */
    public GestorLogistica() {
        this(ARCHIVO_PERSISTENCIA_POR_DEFECTO);
    }

    /**
     * Crea un gestor vacío respaldado por la ruta de archivo de persistencia
     * dada; el estado se puebla con datos semilla o con una carga. Permite que un
     * llamador (por ejemplo una prueba) apunte el gestor a un archivo alternativo
     * en lugar del {@code datos_servientrega.txt} de producción.
     *
     * @param rutaArchivoPersistencia ruta del archivo de persistencia de texto plano a usar
     */
    public GestorLogistica(String rutaArchivoPersistencia) {
        this.rutaArchivoPersistencia = rutaArchivoPersistencia;
    }

    /**
     * Inicializa el estado del gestor al arrancar el servidor (Requisitos 8.3, 8.4).
     *
     * <p>Si el archivo de persistencia {@code rutaArchivoPersistencia} ya existe,
     * el estado se restaura desde él mediante {@link #cargarDesdeArchivo()}. En
     * caso contrario el gestor se puebla con los datos semilla de ejemplo
     * mediante {@link #cargarDatosSemilla()} y ese estado inicial se escribe de
     * inmediato con {@link #guardarEnArchivo()} para que los arranques siguientes
     * lo recarguen en lugar de volver a sembrar.</p>
     */
    public synchronized void inicializar() {
        File archivo = new File(rutaArchivoPersistencia);
        if (archivo.exists()) {
            cargarDesdeArchivo();
        } else {
            cargarDatosSemilla();
            guardarEnArchivo();
        }
    }

    /**
     * Puebla el estado en memoria con los datos semilla de ejemplo usados en la
     * primera ejecución cuando no existe archivo de persistencia (Requisitos 8.3,
     * 8.4).
     *
     * <p>Siembra exactamente tres mensajeros disponibles con placas {@code KLO-452},
     * {@code MTR-891} y {@code BGT-109} (todos {@code disponible} por el valor por
     * defecto del constructor de {@link Mensajero}), indexados por cédula en
     * {@link #mensajerosRegistrados}. Luego siembra exactamente tres guías, cada
     * una con su propio {@link Cliente} remitente, {@link Destinatario} y
     * {@link Paquete}, construidas con el constructor de cinco argumentos de
     * {@link Guia} para que el flete se calcule y el estado del ciclo de vida sea
     * por defecto {@link EstadoGuia#EN_BODEGA}. Las guías se indexan por número de
     * guía en {@link #inventarioGuias}.</p>
     */
    private void cargarDatosSemilla() {
        Mensajero carlos = new Mensajero("10000001", "Carlos Mendez",
                "3001112233", "carlos.mendez@servientrega.co", "KLO-452");
        Mensajero andrea = new Mensajero("10000002", "Andrea Gomez",
                "3002223344", "andrea.gomez@servientrega.co", "MTR-891");
        Mensajero luis = new Mensajero("10000003", "Luis Rojas",
                "3003334455", "luis.rojas@servientrega.co", "BGT-109");
        mensajerosRegistrados.put(carlos.getCedula(), carlos);
        mensajerosRegistrados.put(andrea.getCedula(), andrea);
        mensajerosRegistrados.put(luis.getCedula(), luis);

        Cliente cliente1 = new Cliente("20000001", "Mariana Castro",
                "3101112233", "mariana.castro@correo.co", "Calle 10 #20-30, Bogota");
        Destinatario destinatario1 = new Destinatario("Pedro Nieto",
                "Carrera 45 #12-34", "El Poblado", "Medellin", "3151112233");
        Paquete paquete1 = new Paquete(generarIdPaquete(), 2.5, 20.0, 15.0, 30.0,
                150000.0, "Documentos y accesorios");
        Guia guia1 = new Guia("GU-SEED-1", ahora(), cliente1, destinatario1, paquete1);
        inventarioGuias.put(guia1.getNumeroGuia(), guia1);

        Cliente cliente2 = new Cliente("20000002", "Jorge Salinas",
                "3102223344", "jorge.salinas@correo.co", "Avenida 68 #45-10, Bogota");
        Destinatario destinatario2 = new Destinatario("Lucia Mejia",
                "Calle 5 #8-20", "Granada", "Cali", "3152223344");
        Paquete paquete2 = new Paquete(generarIdPaquete(), 1.2, 10.0, 10.0, 15.0,
                80000.0, "Ropa");
        Guia guia2 = new Guia("GU-SEED-2", ahora(), cliente2, destinatario2, paquete2);
        inventarioGuias.put(guia2.getNumeroGuia(), guia2);

        Cliente cliente3 = new Cliente("20000003", "Natalia Herrera",
                "3103334455", "natalia.herrera@correo.co", "Transversal 15 #30-05, Bogota");
        Destinatario destinatario3 = new Destinatario("Andres Patino",
                "Carrera 7 #50-60", "La Soledad", "Barranquilla", "3153334455");
        Paquete paquete3 = new Paquete(generarIdPaquete(), 5.0, 40.0, 30.0, 25.0,
                500000.0, "Equipo electronico");
        Guia guia3 = new Guia("GU-SEED-3", ahora(), cliente3, destinatario3, paquete3);
        inventarioGuias.put(guia3.getNumeroGuia(), guia3);
    }

    /**
     * Devuelve una instantánea de todas las guías del inventario (Requisito 8.2).
     *
     * @return una nueva lista con las guías del inventario en orden de inserción
     */
    public synchronized List<Guia> listarGuias() {
        return new ArrayList<>(inventarioGuias.values());
    }

    /**
     * Devuelve una instantánea de los mensajeros actualmente disponibles
     * (Requisito 8.2).
     *
     * @return una nueva lista con los mensajeros registrados cuyo
     *         {@link Mensajero#isDisponible()} es {@code true}, en orden de
     *         inserción
     */
    public synchronized List<Mensajero> listarMensajerosDisponibles() {
        List<Mensajero> disponibles = new ArrayList<>();
        for (Mensajero mensajero : mensajerosRegistrados.values()) {
            if (mensajero.isDisponible()) {
                disponibles.add(mensajero);
            }
        }
        return disponibles;
    }

    /**
     * Busca una guía por su número (Requisito 8.2).
     *
     * @param numeroGuia el número de guía a buscar
     * @return la {@link Guia} correspondiente, o {@code null} cuando no hay
     *         ninguna guía registrada con ese número; el llamador (el manejador
     *         de comandos) decide cómo reportar la ausencia
     */
    public synchronized Guia consultarGuia(String numeroGuia) {
        return inventarioGuias.get(numeroGuia);
    }

    /**
     * @return la marca de tiempo actual del reloj con formato
     *         {@code yyyy-MM-dd HH:mm:ss}
     */
    String ahora() {
        return LocalDateTime.now().format(FORMATO_FECHA_HORA);
    }

    /**
     * Genera un identificador único de guía con la forma
     * {@code "GU-" + yyyyMMddHHmmss + "-" + seq}.
     *
     * @return un nuevo número de guía único
     */
    String generarIdGuia() {
        return "GU-" + LocalDateTime.now().format(FORMATO_ID_COMPACTO) + "-" + siguienteSecuencia();
    }

    /**
     * Genera un identificador único de paquete con la forma
     * {@code "PKG-" + yyyyMMddHHmmss + "-" + seq}.
     *
     * @return un nuevo id de paquete único
     */
    String generarIdPaquete() {
        return "PKG-" + LocalDateTime.now().format(FORMATO_ID_COMPACTO) + "-" + siguienteSecuencia();
    }

    /**
     * Genera un identificador de ruta con la forma
     * {@code "RT-" + yyyyMMddHHmmss}, usado cuando la vista de bodega no
     * suministra un {@code idRuta} explícito.
     *
     * @return un nuevo id de ruta
     */
    String generarIdRuta() {
        return "RT-" + LocalDateTime.now().format(FORMATO_ID_COMPACTO);
    }

    /**
     * Avanza y devuelve el contador de secuencia por ejecución usado para
     * mantener únicos los identificadores generados dentro del mismo segundo.
     *
     * @return el siguiente valor de secuencia
     */
    private int siguienteSecuencia() {
        return ++secuenciaId;
    }

    /**
     * Persiste el estado completo en memoria al archivo de texto plano
     * {@code rutaArchivoPersistencia}, sobrescribiendo cualquier contenido
     * previo (Requisitos 9.1, 9.3, 9.4, 9.5, 9.6).
     *
     * <p>Abre un {@code new PrintWriter(new BufferedWriter(new FileWriter(...)))}
     * truncante en un try-with-resources y escribe, en este orden, cada línea
     * {@code MENSAJERO}, cada línea {@code GUIA} y cada línea {@code RUTA}. Las
     * rutas se escriben al final porque sus líneas referencian números de guía.
     * El formato de registro es:</p>
     *
     * <pre>
     * MENSAJERO|cedula|nombreCompleto|telefono|correo|placaVehiculo|disponible
     * GUIA|numeroGuia|fechaRegistro|estadoActual|contadorIntentos|valorFlete
     *     |cliCedula^cliNombre^cliTelefono^cliCorreo^cliDireccionFacturacion
     *     |desNombreReceptor^desDireccion^desBarrio^desCiudad^desTelefono
     *     |pkgId^pkgPeso^pkgAlto^pkgAncho^pkgLargo^pkgValorDeclarado^pkgDescripcion
     *     |receptorNombre^receptorDocumento
     *     |nv1Id^nv1Fecha^nv1Motivo^nv1Obs;nv2Id^nv2Fecha^nv2Motivo^nv2Obs
     * RUTA|idRuta|fechaRuta|zonaUrbana|cedulaMensajero|cerrada|guia1,guia2,guia3
     * </pre>
     *
     * <p>Cada campo de texto provisto por el usuario se sanea antes de escribirse
     * (Requisito 9.4): como los campos de Cliente, Destinatario, Paquete,
     * receptor y novedad se empaquetan en campos compuestos delimitados por
     * {@code ^}/{@code ;}, todo el texto se sanea con
     * {@link UtilTexto#sanitizarNovedad} para que ni el Separador {@code |} ni los
     * sub-delimitadores {@code ;} y {@code ^} puedan aparecer dentro de un campo.
     * Los valores de enum se escriben con {@link Enum#name()} y los valores
     * numéricos con {@link String#valueOf(double)} para que viajen de ida y
     * vuelta de forma exacta (Requisitos 9.5, 9.6). El campo de novedad queda
     * vacío cuando la guía no tiene novedades.</p>
     *
     * @throws RuntimeException que envuelve cualquier {@link IOException} para que
     *         un guardado fallido llegue al llamador en vez de perder datos en
     *         silencio
     */
    public synchronized void guardarEnArchivo() {
        try (PrintWriter escritor = new PrintWriter(
                new BufferedWriter(new FileWriter(rutaArchivoPersistencia)))) {
            for (Mensajero mensajero : mensajerosRegistrados.values()) {
                escritor.println(construirLineaMensajero(mensajero));
            }
            for (Guia guia : inventarioGuias.values()) {
                escritor.println(construirLineaGuia(guia));
            }
            for (RutaReparto ruta : rutasActivas.values()) {
                escritor.println(construirLineaRuta(ruta));
            }
        } catch (IOException e) {
            System.err.println("No se pudo persistir el estado en '"
                    + rutaArchivoPersistencia + "': " + e.getMessage());
            throw new RuntimeException(
                    "No se pudo persistir el estado en archivo: " + rutaArchivoPersistencia, e);
        }
    }

    /**
     * Reconstruye el estado completo en memoria desde el archivo de persistencia
     * de texto plano {@code rutaArchivoPersistencia}, invirtiendo el formato
     * escrito por {@link #guardarEnArchivo()} (Requisitos 9.2, 9.8).
     *
     * <p>Si el archivo no existe, el método regresa en silencio, dejando intacto
     * el estado actual para que {@code inicializar()} pueda recurrir a los datos
     * semilla. En caso contrario, los tres mapas se limpian y se reconstruyen
     * desde cero en dos pasadas sobre las líneas:</p>
     *
     * <ol>
     *   <li><b>Pasada 1 — líneas {@code MENSAJERO} y {@code GUIA}.</b> Reconstruye
     *   {@link #mensajerosRegistrados} e {@link #inventarioGuias}, restaurando el
     *   {@link Cliente}, {@link Destinatario}, {@link Paquete} anidados de cada
     *   guía, su {@link EstadoGuia} del ciclo de vida, el contador de intentos, la
     *   confirmación del receptor y el historial ordenado de novedades. Las guías
     *   se construyen con el constructor de {@code valorFlete} explícito para que
     *   el flete persistido se conserve exactamente, y las novedades se añaden
     *   directamente a la lista de historial viva (nunca a través de
     *   {@code registrarNovedad}, que volvería a incrementar el contador y
     *   cambiaría el estado).</li>
     *   <li><b>Pasada 2 — líneas {@code RUTA}.</b> Reconstruye
     *   {@link #rutasActivas}, resolviendo el mensajero de cada ruta por cédula y
     *   sus guías por número de guía contra los mapas poblados en la pasada 1. Las
     *   guías se adjuntan solo con {@link RutaReparto#agregarGuia(Guia)} (nunca
     *   {@link RutaReparto#despacharRuta()}), de modo que las guías conservan su
     *   estado persistido.</li>
     * </ol>
     *
     * <p>El lector es defensivo: las líneas en blanco, las líneas cuya etiqueta
     * inicial no es {@code MENSAJERO}/{@code GUIA}/{@code RUTA}, las líneas con un
     * número de campos incorrecto para su etiqueta y las líneas con campos
     * numéricos o de enum no analizables se omiten con una advertencia a
     * {@code System.err} en vez de abortar la carga (Requisito 9.2). Una
     * {@link IOException} durante la lectura se registra y se absorbe para que un
     * archivo corrupto o ilegible no derribe el servidor.</p>
     */
    public synchronized void cargarDesdeArchivo() {
        File archivo = new File(rutaArchivoPersistencia);
        if (!archivo.exists()) {
            return;
        }

        List<String> lineas = new ArrayList<>();
        try (BufferedReader lector = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                lineas.add(linea);
            }
        } catch (IOException e) {
            System.err.println("No se pudo leer el archivo de persistencia '"
                    + rutaArchivoPersistencia + "': " + e.getMessage());
            return;
        }

        Map<String, Mensajero> mensajeros = new LinkedHashMap<>();
        Map<String, Guia> guias = new LinkedHashMap<>();
        Map<String, RutaReparto> rutas = new LinkedHashMap<>();

        for (String linea : lineas) {
            if (linea == null || linea.trim().isEmpty()) {
                continue;
            }
            String[] campos = linea.split("\\|", -1);
            String etiqueta = campos[0];
            if ("MENSAJERO".equals(etiqueta)) {
                reconstruirMensajero(campos, linea, mensajeros);
            } else if ("GUIA".equals(etiqueta)) {
                reconstruirGuia(campos, linea, guias);
            } else if (!"RUTA".equals(etiqueta)) {
                System.err.println("Línea con etiqueta desconocida omitida: " + linea);
            }
        }

        for (String linea : lineas) {
            if (linea == null || linea.trim().isEmpty()) {
                continue;
            }
            String[] campos = linea.split("\\|", -1);
            if ("RUTA".equals(campos[0])) {
                reconstruirRuta(campos, linea, mensajeros, guias, rutas);
            }
        }

        mensajerosRegistrados.clear();
        mensajerosRegistrados.putAll(mensajeros);
        inventarioGuias.clear();
        inventarioGuias.putAll(guias);
        rutasActivas.clear();
        rutasActivas.putAll(rutas);
    }

    /**
     * Reconstruye un mensajero a partir de una línea {@code MENSAJERO} y lo
     * almacena indexado por cédula. Omite la línea con una advertencia cuando el
     * número de campos es incorrecto.
     *
     * @param campos     los campos de la línea divididos por la barra vertical
     * @param linea      la línea original, para mensajes de diagnóstico
     * @param mensajeros el mapa de mensajeros que se está reconstruyendo
     */
    private void reconstruirMensajero(String[] campos, String linea,
                                      Map<String, Mensajero> mensajeros) {
        if (campos.length != 7) {
            System.err.println("Línea MENSAJERO con número de campos inválido omitida: " + linea);
            return;
        }
        String cedula = campos[1];
        Mensajero mensajero = new Mensajero(cedula, campos[2], campos[3], campos[4], campos[5]);
        mensajero.setDisponible(Boolean.parseBoolean(campos[6]));
        mensajeros.put(cedula, mensajero);
    }

    /**
     * Reconstruye una guía a partir de una línea {@code GUIA} y la almacena
     * indexada por número de guía. Omite la línea con una advertencia cuando el
     * número de campos o el número de sub-campos de un compuesto es incorrecto, o
     * cuando un campo numérico/de enum no puede analizarse.
     *
     * @param campos los campos de la línea divididos por la barra vertical
     * @param linea  la línea original, para mensajes de diagnóstico
     * @param guias  el mapa de guías que se está reconstruyendo
     */
    private void reconstruirGuia(String[] campos, String linea, Map<String, Guia> guias) {
        if (campos.length != 11) {
            System.err.println("Línea GUIA con número de campos inválido omitida: " + linea);
            return;
        }
        String numeroGuia = campos[1];
        String fechaRegistro = campos[2];
        String estadoActual = campos[3];

        String[] cli = campos[6].split("\\^", -1);
        String[] des = campos[7].split("\\^", -1);
        String[] pkg = campos[8].split("\\^", -1);
        String[] rec = campos[9].split("\\^", -1);
        if (cli.length != 5 || des.length != 5 || pkg.length != 7 || rec.length != 2) {
            System.err.println("Línea GUIA con campos compuestos inválidos omitida: " + linea);
            return;
        }

        try {
            int contadorIntentos = Integer.parseInt(campos[4]);
            double valorFlete = Double.parseDouble(campos[5]);
            EstadoGuia estado = EstadoGuia.valueOf(estadoActual);

            Cliente cliente = new Cliente(cli[0], cli[1], cli[2], cli[3], cli[4]);
            Destinatario destinatario =
                    new Destinatario(des[0], des[1], des[2], des[3], des[4]);
            Paquete paquete = new Paquete(
                    pkg[0],
                    Double.parseDouble(pkg[1]),
                    Double.parseDouble(pkg[2]),
                    Double.parseDouble(pkg[3]),
                    Double.parseDouble(pkg[4]),
                    Double.parseDouble(pkg[5]),
                    pkg[6]);

            Guia guia = new Guia(numeroGuia, fechaRegistro, cliente, destinatario, paquete,
                    valorFlete);
            guia.setEstadoActual(estado);
            guia.setContadorIntentos(contadorIntentos);
            guia.setReceptorNombre(rec[0]);
            guia.setReceptorDocumento(rec[1]);

            if (!reconstruirNovedades(campos[10], guia, linea)) {
                return;
            }

            guias.put(numeroGuia, guia);
        } catch (IllegalArgumentException e) {
            System.err.println("Línea GUIA con valor numérico o de estado inválido omitida: "
                    + linea + " (" + e.getMessage() + ")");
        }
    }

    /**
     * Reconstruye el historial ordenado de novedades de una guía a partir del
     * campo compuesto de novedades y añade cada evento directamente a la lista de
     * historial viva.
     *
     * @param compuesto el compuesto de novedades separado por {@code ;} (posiblemente vacío)
     * @param guia      la guía cuyo historial se está restaurando
     * @param linea     la línea original, para mensajes de diagnóstico
     * @return {@code true} si cada novedad se analizó con éxito; {@code false}
     *         cuando una novedad malformada obliga a omitir toda la línea de guía
     */
    private boolean reconstruirNovedades(String compuesto, Guia guia, String linea) {
        if (compuesto.isEmpty()) {
            return true;
        }
        String[] entradas = compuesto.split(";");
        for (String entrada : entradas) {
            String[] nv = entrada.split("\\^", -1);
            if (nv.length != 4) {
                System.err.println("Línea GUIA con novedad malformada omitida: " + linea);
                return false;
            }
            try {
                MotivoNovedad motivo = MotivoNovedad.valueOf(nv[2]);
                guia.getHistorialNovedades().add(new Novedad(nv[0], nv[1], motivo, nv[3]));
            } catch (IllegalArgumentException e) {
                System.err.println("Línea GUIA con motivo de novedad inválido omitida: "
                        + linea + " (" + e.getMessage() + ")");
                return false;
            }
        }
        return true;
    }

    /**
     * Reconstruye una ruta a partir de una línea {@code RUTA} y la almacena
     * indexada por id de ruta. Omite la línea con una advertencia cuando el
     * número de campos es incorrecto o el mensajero referenciado es desconocido;
     * las guías referenciadas pero ausentes del inventario simplemente no se
     * adjuntan.
     *
     * @param campos     los campos de la línea divididos por la barra vertical
     * @param linea      la línea original, para mensajes de diagnóstico
     * @param mensajeros los mensajeros reconstruidos en la pasada 1
     * @param guias      las guías reconstruidas en la pasada 1
     * @param rutas      el mapa de rutas que se está reconstruyendo
     */
    private void reconstruirRuta(String[] campos, String linea,
                                 Map<String, Mensajero> mensajeros,
                                 Map<String, Guia> guias,
                                 Map<String, RutaReparto> rutas) {
        if (campos.length != 7) {
            System.err.println("Línea RUTA con número de campos inválido omitida: " + linea);
            return;
        }
        String idRuta = campos[1];
        String cedulaMensajero = campos[4];
        Mensajero mensajero = mensajeros.get(cedulaMensajero);
        if (mensajero == null) {
            System.err.println("Línea RUTA con mensajero desconocido '" + cedulaMensajero
                    + "' omitida: " + linea);
            return;
        }

        RutaReparto ruta = new RutaReparto(idRuta, campos[2], campos[3], mensajero);

        String guiasCsv = campos[6];
        if (!guiasCsv.isEmpty()) {
            String[] numeros = guiasCsv.split(",");
            for (String numero : numeros) {
                if (numero.isEmpty()) {
                    continue;
                }
                Guia guia = guias.get(numero);
                if (guia != null) {
                    ruta.agregarGuia(guia);
                }
            }
        }

        if (Boolean.parseBoolean(campos[5])) {
            ruta.cerrarRuta();
        }

        rutas.put(idRuta, ruta);
    }

    /**
     * Construye una línea de persistencia {@code MENSAJERO} para el mensajero dado.
     *
     * @param m el mensajero a serializar
     * @return la línea {@code MENSAJERO} delimitada por la barra vertical
     */
    private String construirLineaMensajero(Mensajero m) {
        return "MENSAJERO"
                + "|" + san(m.getCedula())
                + "|" + san(m.getNombreCompleto())
                + "|" + san(m.getTelefono())
                + "|" + san(m.getCorreo())
                + "|" + san(m.getPlacaVehiculo())
                + "|" + m.isDisponible();
    }

    /**
     * Construye una línea de persistencia {@code GUIA} para la guía dada,
     * empaquetando su Cliente, Destinatario, Paquete, receptor y lista de
     * novedades anidados en campos compuestos delimitados por {@code ^}/{@code ;}.
     *
     * @param g la guía a serializar
     * @return el registro {@code GUIA} de una sola línea delimitado por la barra vertical
     */
    private String construirLineaGuia(Guia g) {
        Cliente cli = g.getRemitente();
        Destinatario des = g.getDestinatario();
        Paquete pkg = g.getPaquete();

        String cliente = san(cli.getCedula())
                + "^" + san(cli.getNombreCompleto())
                + "^" + san(cli.getTelefono())
                + "^" + san(cli.getCorreo())
                + "^" + san(cli.getDireccionFacturacion());

        String destinatario = san(des.getNombreReceptor())
                + "^" + san(des.getDireccion())
                + "^" + san(des.getBarrio())
                + "^" + san(des.getCiudad())
                + "^" + san(des.getTelefonoContacto());

        String paquete = san(pkg.getIdPaquete())
                + "^" + String.valueOf(pkg.getPesoKg())
                + "^" + String.valueOf(pkg.getAltoCm())
                + "^" + String.valueOf(pkg.getAnchoCm())
                + "^" + String.valueOf(pkg.getLargoCm())
                + "^" + String.valueOf(pkg.getValorDeclarado())
                + "^" + san(pkg.getDescripcion());

        String receptor = san(g.getReceptorNombre())
                + "^" + san(g.getReceptorDocumento());

        StringBuilder novedades = new StringBuilder();
        List<Novedad> historial = g.getHistorialNovedades();
        for (int i = 0; i < historial.size(); i++) {
            Novedad nv = historial.get(i);
            if (i > 0) {
                novedades.append(";");
            }
            novedades.append(san(nv.getIdNovedad()))
                    .append("^").append(san(nv.getFechaHora()))
                    .append("^").append(nv.getMotivo().name())
                    .append("^").append(san(nv.getObservaciones()));
        }

        return "GUIA"
                + "|" + san(g.getNumeroGuia())
                + "|" + san(g.getFechaRegistro())
                + "|" + g.getEstadoActual().name()
                + "|" + g.getContadorIntentos()
                + "|" + String.valueOf(g.getValorFlete())
                + "|" + cliente
                + "|" + destinatario
                + "|" + paquete
                + "|" + receptor
                + "|" + novedades;
    }

    /**
     * Construye una línea de persistencia {@code RUTA} para la ruta dada,
     * referenciando su mensajero por cédula y sus guías por números de guía
     * separados por comas.
     *
     * @param r la ruta a serializar
     * @return la línea {@code RUTA} delimitada por la barra vertical
     */
    private String construirLineaRuta(RutaReparto r) {
        StringBuilder guias = new StringBuilder();
        List<Guia> listaGuias = r.getListaGuias();
        for (int i = 0; i < listaGuias.size(); i++) {
            if (i > 0) {
                guias.append(",");
            }
            guias.append(san(listaGuias.get(i).getNumeroGuia()));
        }
        return "RUTA"
                + "|" + san(r.getIdRuta())
                + "|" + san(r.getFechaRuta())
                + "|" + san(r.getZonaUrbana())
                + "|" + san(r.getMensajero().getCedula())
                + "|" + r.isCerrada()
                + "|" + guias;
    }

    /**
     * Sanea un campo de texto provisto por el usuario para persistencia,
     * eliminando el Separador {@code |} y los sub-delimitadores {@code ;} y
     * {@code ^} (así como CR/LF) para que ningún campo pueda corromper el formato
     * del registro (Requisito 9.4). Un valor {@code null} se escribe como cadena
     * vacía.
     *
     * @param s el texto en crudo, posiblemente {@code null}
     * @return el texto saneado, nunca {@code null}
     */
    private static String san(String s) {
        String saneado = UtilTexto.sanitizarNovedad(s);
        return saneado == null ? "" : saneado;
    }

    /**
     * Registra un nuevo envío, creando su {@link Paquete} y su {@link Guia} en
     * estado {@link EstadoGuia#EN_BODEGA}, y persiste el estado actualizado
     * (Requisitos 8.2, 9.7).
     *
     * <p>Construye el {@link Cliente} remitente y el {@link Destinatario} a partir
     * de los datos suministrados, genera un id de paquete con
     * {@link #generarIdPaquete()} y un número de guía con {@link #generarIdGuia()},
     * y construye la guía con el constructor de cinco argumentos de {@link Guia}
     * para que el flete se calcule automáticamente y el estado del ciclo de vida
     * sea por defecto {@link EstadoGuia#EN_BODEGA}. La guía se almacena en
     * {@link #inventarioGuias} indexada por su número, y el estado completo se
     * escribe en disco como último paso con {@link #guardarEnArchivo()}
     * (Requisito 9.7).</p>
     *
     * <p>El orden de los parámetros refleja la trama del protocolo
     * {@code REGISTRAR_PAQUETE} para que el manejador de comandos pueda reenviar
     * los campos analizados directamente.</p>
     *
     * @param cliCedula      documento de identidad del remitente
     * @param cliNombre      nombre completo del remitente
     * @param cliTelefono    teléfono de contacto del remitente
     * @param cliCorreo      correo del remitente
     * @param cliDireccion   dirección de facturación del remitente
     * @param desNombre      nombre del destinatario
     * @param desDireccion   dirección del destinatario
     * @param desBarrio      barrio del destinatario
     * @param desCiudad      ciudad del destinatario
     * @param desTelefono    teléfono de contacto del destinatario
     * @param pesoKg         peso del paquete en kilogramos
     * @param altoCm         alto del paquete en centímetros
     * @param anchoCm        ancho del paquete en centímetros
     * @param largoCm        largo del paquete en centímetros
     * @param valorDeclarado valor declarado del contenido
     * @param descripcion    descripción de texto libre del contenido
     * @return la {@link Guia} recién creada y persistida
     * @throws IllegalArgumentException si {@code pesoKg}, {@code altoCm},
     *         {@code anchoCm} o {@code largoCm} no son estrictamente positivos, o
     *         si {@code valorDeclarado} es negativo
     */
    public synchronized Guia registrarGuia(String cliCedula, String cliNombre,
                                           String cliTelefono, String cliCorreo,
                                           String cliDireccion, String desNombre,
                                           String desDireccion, String desBarrio,
                                           String desCiudad, String desTelefono,
                                           double pesoKg, double altoCm, double anchoCm,
                                           double largoCm, double valorDeclarado,
                                           String descripcion) {
        if (pesoKg <= 0) {
            throw new IllegalArgumentException(
                    "El peso del paquete debe ser mayor a 0");
        }
        if (altoCm <= 0 || anchoCm <= 0 || largoCm <= 0) {
            throw new IllegalArgumentException(
                    "Las dimensiones del paquete deben ser mayores a 0");
        }
        if (valorDeclarado < 0) {
            throw new IllegalArgumentException(
                    "El valor declarado no puede ser negativo");
        }
        Cliente remitente = new Cliente(cliCedula, cliNombre, cliTelefono, cliCorreo,
                cliDireccion);
        Destinatario destinatario = new Destinatario(desNombre, desDireccion, desBarrio,
                desCiudad, desTelefono);
        Paquete paquete = new Paquete(generarIdPaquete(), pesoKg, altoCm, anchoCm, largoCm,
                valorDeclarado, descripcion);
        String numeroGuia = generarIdGuia();
        Guia guia = new Guia(numeroGuia, ahora(), remitente, destinatario, paquete);
        inventarioGuias.put(numeroGuia, guia);
        guardarEnArchivo();
        return guia;
    }

    /**
     * Crea una ruta de reparto para el mensajero dado, adjunta las guías
     * referenciadas, las despacha a {@link EstadoGuia#EN_REPARTO} y persiste el
     * estado actualizado (Requisitos 8.2, 7.2, 7.3, 9.7).
     *
     * <p>Resuelve el mensajero por cédula contra {@link #mensajerosRegistrados},
     * lanzando {@link IllegalArgumentException} cuando es desconocido. Si
     * {@code idRuta} es {@code null} o está en blanco, se genera un id de ruta con
     * {@link #generarIdRuta()}; de lo contrario se usa el id suministrado. Cada
     * guía se resuelve contra {@link #inventarioGuias} y se adjunta con
     * {@link RutaReparto#agregarGuia(Guia)} (Requisito 7.2), lanzando
     * {@link IllegalArgumentException} cuando una guía referenciada es
     * desconocida. La ruta luego se despacha con
     * {@link RutaReparto#despacharRuta()}, que pone cada guía adjunta en
     * {@link EstadoGuia#EN_REPARTO} (Requisito 7.3). La ruta se almacena en
     * {@link #rutasActivas} y el estado completo se escribe en disco como último
     * paso con {@link #guardarEnArchivo()} (Requisito 9.7).</p>
     *
     * @param idRuta          id de ruta explícito, o {@code null}/en blanco para generar uno
     * @param zona            zona urbana cubierta por la ruta
     * @param cedulaMensajero cédula del mensajero a asignar
     * @param numerosGuia     números de guía a incluir en la ruta
     * @return la {@link RutaReparto} creada y persistida
     * @throws IllegalArgumentException si el mensajero o cualquier guía referenciada es desconocido
     */
    public synchronized RutaReparto despacharRuta(String idRuta, String zona,
                                                  String cedulaMensajero,
                                                  List<String> numerosGuia) {
        Mensajero mensajero = mensajerosRegistrados.get(cedulaMensajero);
        if (mensajero == null) {
            throw new IllegalArgumentException("Mensajero no encontrado: " + cedulaMensajero);
        }
        String rid = (idRuta == null || idRuta.isBlank()) ? generarIdRuta() : idRuta;
        RutaReparto ruta = new RutaReparto(rid, ahora(), zona, mensajero);
        for (String numeroGuia : numerosGuia) {
            Guia guia = inventarioGuias.get(numeroGuia);
            if (guia == null) {
                throw new IllegalArgumentException("Guia no encontrada: " + numeroGuia);
            }
            ruta.agregarGuia(guia);
        }
        ruta.despacharRuta();
        rutasActivas.put(rid, ruta);
        guardarEnArchivo();
        return ruta;
    }

    /**
     * Marca la guía identificada como entregada, registrando la confirmación del
     * receptor, y persiste el estado actualizado (Requisitos 8.2, 9.7).
     *
     * <p>Resuelve la guía contra {@link #inventarioGuias}, lanzando
     * {@link IllegalArgumentException} cuando es desconocida, delega en
     * {@link Guia#marcarEntregado(String, String)} y escribe el estado completo
     * en disco como último paso con {@link #guardarEnArchivo()} (Requisito 9.7).</p>
     *
     * @param numeroGuia        el número de guía a marcar como entregada
     * @param nombreReceptor    el nombre de la persona que recibió el envío
     * @param documentoReceptor el documento de identidad del receptor
     * @return la {@link Guia} actualizada y persistida
     * @throws IllegalArgumentException si no existe ninguna guía con ese número
     */
    public synchronized Guia marcarEntregado(String numeroGuia, String nombreReceptor,
                                             String documentoReceptor) {
        Guia guia = inventarioGuias.get(numeroGuia);
        if (guia == null) {
            throw new IllegalArgumentException("Guia no encontrada: " + numeroGuia);
        }
        guia.marcarEntregado(nombreReceptor, documentoReceptor);
        guardarEnArchivo();
        return guia;
    }

    /**
     * Registra un evento de entrega fallida (novedad) sobre la guía identificada
     * y persiste el estado actualizado (Requisitos 8.2, 6.1, 9.7).
     *
     * <p>Resuelve la guía contra {@link #inventarioGuias}, lanzando
     * {@link IllegalArgumentException} cuando es desconocida, delega en
     * {@link Guia#registrarNovedad(MotivoNovedad, String)} (que incrementa el
     * contador de intentos, añade la novedad saneada y aplica la transición de
     * reprogramación/devolución, Requisito 6.1), y escribe el estado completo en
     * disco como último paso con {@link #guardarEnArchivo()} (Requisito 9.7).</p>
     *
     * @param numeroGuia    el número de guía al que aplica la novedad
     * @param motivo        el motivo que clasifica la entrega fallida
     * @param observaciones observaciones de texto libre que describen el evento
     * @return la {@link Guia} actualizada y persistida
     * @throws IllegalArgumentException si no existe ninguna guía con ese número
     */
    public synchronized Guia registrarNovedad(String numeroGuia, MotivoNovedad motivo,
                                              String observaciones) {
        Guia guia = inventarioGuias.get(numeroGuia);
        if (guia == null) {
            throw new IllegalArgumentException("Guia no encontrada: " + numeroGuia);
        }
        guia.registrarNovedad(motivo, observaciones);
        guardarEnArchivo();
        return guia;
    }
}
