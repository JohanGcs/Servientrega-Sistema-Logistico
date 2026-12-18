package servidor;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

import modelo.GestorLogistica;
import modelo.Guia;
import modelo.Mensajero;
import modelo.MotivoNovedad;
import modelo.Novedad;
import modelo.RutaReparto;

/**
 * Trabajador por conexión que atiende a una estación de trabajo cliente sobre un
 * socket TCP bloqueante, implementando el protocolo de tramas orientado a líneas
 * (Requisito 11).
 *
 * <p>Un {@code ManejadorCliente} se ejecuta en su propio hilo durante toda la
 * vida de una conexión, compartiendo todos la única instancia de
 * {@link GestorLogistica} propiedad de {@code servidor.ServidorCentral}
 * (Requisito 10.4). El manejador itera sobre {@link DataInputStream#readUTF()}
 * leyendo una trama de solicitud por iteración, la despacha a la operación
 * correspondiente de {@code GestorLogistica} y escribe exactamente una trama de
 * respuesta por solicitud mediante {@link DataOutputStream#writeUTF(String)}
 * (Requisito 11.1).</p>
 *
 * <p>Las tramas se delimitan con {@code |}: el campo cero es el tipo de comando y
 * los campos restantes son sus argumentos. Las respuestas se envuelven como
 * {@code OK|<payload>} en caso de éxito o {@code ERROR|<mensaje>} ante un fallo
 * de dominio o de análisis; una trama estructuralmente malformada (muy pocos
 * campos, un valor no numérico donde se espera un número, o un
 * {@link MotivoNovedad}/comando desconocido) produce
 * {@code ERROR|Trama malformada: <detalle>} y el manejador permanece en su bucle
 * de lectura en vez de derribar el hilo (Requisitos 11.3, 11.4). Los payloads de
 * lista de filas usan {@code ;} entre filas y {@code ^} entre columnas, y las
 * entradas de novedad de {@code CONSULTAR_GUIA} usan {@code ~} entre sus campos
 * internos, de modo que la división de nivel superior por {@code |} en el cliente
 * es inequívoca.</p>
 *
 * <p>El bucle termina ante la trama explícita {@code SALIR} o ante una
 * {@link EOFException}/{@link IOException} que señala que el cliente cortó la
 * conexión; en cualquier caso el socket y ambos flujos se cierran de forma
 * silenciosa en un bloque {@code finally} y el hilo finaliza (Requisito 11.2).</p>
 */
public class ManejadorCliente implements Runnable {

    /** Separador de campos de nivel superior para las tramas de solicitud y respuesta. */
    private static final String SEPARADOR = "|";

    private final Socket socket;
    private final GestorLogistica gestor;

    /**
     * Crea un manejador ligado a una conexión aceptada y al estado compartido.
     *
     * @param socket la conexión de cliente aceptada que atenderá este manejador
     * @param gestor el gestor de logística compartido a través del cual se
     *               coordinan todos los manejadores
     */
    public ManejadorCliente(Socket socket, GestorLogistica gestor) {
        this.socket = socket;
        this.gestor = gestor;
    }

    /**
     * Ejecuta el bucle de solicitud/respuesta hasta {@code SALIR} o la
     * desconexión, y luego cierra el socket y los flujos de forma silenciosa
     * (Requisitos 11.1, 11.2).
     */
    @Override
    public void run() {
        DataInputStream entrada = null;
        DataOutputStream salida = null;
        try {
            entrada = new DataInputStream(socket.getInputStream());
            salida = new DataOutputStream(socket.getOutputStream());
            while (true) {
                String frame = entrada.readUTF();
                if (frame.equals("SALIR")) {
                    break;
                }
                String respuesta = procesar(frame);
                salida.writeUTF(respuesta);
                salida.flush();
            }
        } catch (EOFException e) {

        } catch (IOException e) {

        } finally {
            cerrarSilencioso(entrada);
            cerrarSilencioso(salida);
            cerrarSilencioso(socket);
        }
    }

    /**
     * Analiza una trama de solicitud, la despacha a la operación correspondiente
     * y formatea la respuesta (Requisitos 11.3, 11.4).
     *
     * <p>Divide por el Separador {@code |} conservando los campos vacíos finales
     * y luego enruta según el campo cero. Un error de dominio o de análisis
     * lanzado por un manejador se convierte en {@code ERROR|<mensaje>}; un
     * problema estructural (campo faltante, número inválido, motivo desconocido)
     * se convierte en {@code ERROR|Trama malformada: <detalle>}.</p>
     *
     * @param frame la trama de solicitud en crudo leída del socket
     * @return la trama de respuesta completamente formateada que se devolverá
     */
    private String procesar(String frame) {
        String[] partes = frame.split("\\|", -1);
        String tipo = partes[0];
        try {
            switch (tipo) {
                case "REGISTRAR_PAQUETE":
                    return registrarPaquete(partes);
                case "LISTAR_GUIAS":
                    return listarGuias();
                case "LISTAR_MENSAJEROS":
                    return listarMensajeros();
                case "DESPACHAR_RUTA":
                    return despacharRuta(partes);
                case "ENTREGADO":
                    return entregado(partes);
                case "NOVEDAD":
                    return novedad(partes);
                case "CONSULTAR_GUIA":
                    return consultarGuia(partes);
                default:
                    return "ERROR" + SEPARADOR + "Comando no reconocido: " + tipo;
            }
        } catch (ArrayIndexOutOfBoundsException | NumberFormatException e) {
            return "ERROR" + SEPARADOR + "Trama malformada: " + e.getMessage();
        } catch (IllegalArgumentException e) {

            if (e instanceof EnumParseException) {
                return "ERROR" + SEPARADOR + "Trama malformada: " + e.getMessage();
            }
            return "ERROR" + SEPARADOR + e.getMessage();
        } catch (Exception e) {
            return "ERROR" + SEPARADOR + e.getMessage();
        }
    }

    /**
     * Atiende {@code REGISTRAR_PAQUETE}: analiza las cinco medidas numéricas,
     * registra una nueva guía y responde con su número y el flete
     * (Requisito 11.5).
     *
     * @param partes los campos de la solicitud divididos por {@code |}
     * @return {@code OK|numeroGuia|valorFlete}
     */
    private String registrarPaquete(String[] partes) {
        exigirCampos(partes, 17);
        String cliCedula = partes[1];
        String cliNombre = partes[2];
        String cliTelefono = partes[3];
        String cliCorreo = partes[4];
        String cliDireccion = partes[5];
        String desNombre = partes[6];
        String desDireccion = partes[7];
        String desBarrio = partes[8];
        String desCiudad = partes[9];
        String desTelefono = partes[10];
        double pesoKg = Double.parseDouble(partes[11]);
        double altoCm = Double.parseDouble(partes[12]);
        double anchoCm = Double.parseDouble(partes[13]);
        double largoCm = Double.parseDouble(partes[14]);
        double valorDeclarado = Double.parseDouble(partes[15]);
        String descripcion = partes[16];

        Guia guia = gestor.registrarGuia(cliCedula, cliNombre, cliTelefono, cliCorreo,
                cliDireccion, desNombre, desDireccion, desBarrio, desCiudad, desTelefono,
                pesoKg, altoCm, anchoCm, largoCm, valorDeclarado, descripcion);

        return "OK" + SEPARADOR + guia.getNumeroGuia()
                + SEPARADOR + String.valueOf(guia.getValorFlete());
    }

    /**
     * Atiende {@code LISTAR_GUIAS}: formatea cada guía como una lista de filas
     * delimitadas por {@code ^} y unidas por {@code ;} (Requisito 11.6).
     *
     * @return {@code OK|<filas>}, con payload vacío cuando el inventario está vacío
     */
    private String listarGuias() {
        List<Guia> guias = gestor.listarGuias();
        StringBuilder filas = new StringBuilder();
        for (int i = 0; i < guias.size(); i++) {
            Guia g = guias.get(i);
            if (i > 0) {
                filas.append(";");
            }
            filas.append(g.getNumeroGuia())
                    .append("^").append(g.getEstadoActual().name())
                    .append("^").append(g.getContadorIntentos())
                    .append("^").append(g.getDestinatario().getNombreReceptor())
                    .append("^").append(g.getDestinatario().getCiudad())
                    .append("^").append(String.valueOf(g.getValorFlete()));
        }
        return "OK" + SEPARADOR + filas;
    }

    /**
     * Atiende {@code LISTAR_MENSAJEROS}: formatea los mensajeros disponibles como
     * una lista de filas delimitadas por {@code ^} y unidas por {@code ;}
     * (Requisito 11.7).
     *
     * @return {@code OK|<filas>}, con payload vacío cuando no hay ninguno disponible
     */
    private String listarMensajeros() {
        List<Mensajero> mensajeros = gestor.listarMensajerosDisponibles();
        StringBuilder filas = new StringBuilder();
        for (int i = 0; i < mensajeros.size(); i++) {
            Mensajero m = mensajeros.get(i);
            if (i > 0) {
                filas.append(";");
            }
            filas.append(m.getCedula())
                    .append("^").append(m.getNombreCompleto())
                    .append("^").append(m.getPlacaVehiculo());
        }
        return "OK" + SEPARADOR + filas;
    }

    /**
     * Atiende {@code DESPACHAR_RUTA}: analiza la lista de guías separada por comas,
     * despacha la ruta y responde con su id y la cantidad de guías
     * (Requisito 11.8).
     *
     * @param partes los campos de la solicitud divididos por {@code |}
     * @return {@code OK|idRuta|<countDespachadas>}
     */
    private String despacharRuta(String[] partes) {
        exigirCampos(partes, 5);
        String idRuta = partes[1];
        String zona = partes[2];
        String cedulaMensajero = partes[3];
        String listaCruda = partes[4];

        List<String> numerosGuia = new ArrayList<>();
        for (String numero : listaCruda.split(",")) {
            String limpio = numero.trim();
            if (!limpio.isEmpty()) {
                numerosGuia.add(limpio);
            }
        }

        RutaReparto ruta = gestor.despacharRuta(idRuta, zona, cedulaMensajero, numerosGuia);
        return "OK" + SEPARADOR + ruta.getIdRuta()
                + SEPARADOR + ruta.getListaGuias().size();
    }

    /**
     * Atiende {@code ENTREGADO}: marca la guía como entregada con la confirmación
     * del receptor (Requisito 11.9).
     *
     * @param partes los campos de la solicitud divididos por {@code |}
     * @return {@code OK|numeroGuia|ENTREGADO}
     */
    private String entregado(String[] partes) {
        exigirCampos(partes, 4);
        String numeroGuia = partes[1];
        String nombreReceptor = partes[2];
        String documentoReceptor = partes[3];

        gestor.marcarEntregado(numeroGuia, nombreReceptor, documentoReceptor);
        return "OK" + SEPARADOR + numeroGuia + SEPARADOR + "ENTREGADO";
    }

    /**
     * Atiende {@code NOVEDAD}: registra un evento de entrega fallida y responde
     * con el estado resultante y el contador de intentos (Requisito 11.10).
     *
     * @param partes los campos de la solicitud divididos por {@code |}
     * @return {@code OK|numeroGuia|<estadoResultante>|<contadorIntentos>}
     */
    private String novedad(String[] partes) {
        exigirCampos(partes, 4);
        String numeroGuia = partes[1];
        MotivoNovedad motivo = parsearMotivo(partes[2]);
        String observaciones = partes[3];

        Guia g = gestor.registrarNovedad(numeroGuia, motivo, observaciones);
        return "OK" + SEPARADOR + numeroGuia
                + SEPARADOR + g.getEstadoActual().name()
                + SEPARADOR + g.getContadorIntentos();
    }

    /**
     * Atiende {@code CONSULTAR_GUIA}: formatea el bloque de detalle y el historial
     * cronológico de novedades, o reporta una guía desconocida
     * (Requisito 11.11).
     *
     * @param partes los campos de la solicitud divididos por {@code |}
     * @return {@code OK|<detalle>|<novedad>;<novedad>...}, o
     *         {@code ERROR|Guia no encontrada: <numeroGuia>} cuando no existe
     */
    private String consultarGuia(String[] partes) {
        exigirCampos(partes, 2);
        String numeroGuia = partes[1];
        Guia g = gestor.consultarGuia(numeroGuia);
        if (g == null) {
            return "ERROR" + SEPARADOR + "Guia no encontrada: " + numeroGuia;
        }

        String detalle = g.getNumeroGuia()
                + "^" + g.getEstadoActual().name()
                + "^" + g.getContadorIntentos()
                + "^" + String.valueOf(g.getValorFlete())
                + "^" + g.getRemitente().getNombreCompleto()
                + "^" + g.getDestinatario().getNombreReceptor()
                + "^" + g.getDestinatario().getDireccionCompleta();

        StringBuilder historial = new StringBuilder();
        List<Novedad> novedades = g.getHistorialNovedades();
        for (int i = 0; i < novedades.size(); i++) {
            Novedad nv = novedades.get(i);
            if (i > 0) {
                historial.append(";");
            }
            historial.append(nv.getFechaHora())
                    .append("~").append(nv.getMotivo().name())
                    .append("~").append(nv.getObservaciones());
        }

        return "OK" + SEPARADOR + detalle + SEPARADOR + historial;
    }

    /**
     * Analiza un {@link MotivoNovedad} a partir de un campo de la solicitud,
     * traduciendo un valor desconocido en una {@link EnumParseException} para que
     * el despachador lo reporte como una trama malformada (Requisito 11.4).
     *
     * @param texto el token de motivo en crudo
     * @return el {@link MotivoNovedad} analizado
     * @throws EnumParseException cuando {@code texto} no es un motivo válido
     */
    private MotivoNovedad parsearMotivo(String texto) {
        try {
            return MotivoNovedad.valueOf(texto);
        } catch (IllegalArgumentException e) {
            throw new EnumParseException("motivo de novedad invalido: " + texto);
        }
    }

    /**
     * Verifica que la trama lleve al menos el número de campos requerido,
     * lanzando un error de trama malformada en caso contrario (Requisito 11.4).
     *
     * @param partes    los campos de la solicitud divididos por {@code |}
     * @param esperados el número mínimo de campos que necesita el comando
     * @throws EnumParseException cuando hay muy pocos campos presentes
     */
    private void exigirCampos(String[] partes, int esperados) {
        if (partes.length < esperados) {
            throw new EnumParseException("se esperaban " + esperados
                    + " campos y llegaron " + partes.length);
        }
    }

    /**
     * Cierra un recurso {@link AutoCloseable}, ignorando cualquier fallo para que
     * un problema al cerrar un recurso nunca enmascare otro durante el cierre.
     *
     * @param recurso el recurso a cerrar, posiblemente {@code null}
     */
    private void cerrarSilencioso(AutoCloseable recurso) {
        if (recurso == null) {
            return;
        }
        try {
            recurso.close();
        } catch (Exception e) {

        }
    }

    /**
     * Señala que una trama fue estructuralmente inválida (muy pocos campos o un
     * token de enum no analizable) para que el despachador responda con
     * {@code ERROR|Trama malformada: <detalle>} en lugar de un error de dominio
     * simple.
     */
    private static final class EnumParseException extends IllegalArgumentException {
        EnumParseException(String message) {
            super(message);
        }
    }
}
