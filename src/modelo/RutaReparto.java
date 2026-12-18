package modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Ruta de reparto que agrupa un conjunto de guías asignadas a un
 * {@link Mensajero} para su despacho de última milla y permite medir la
 * efectividad de entrega de la jornada (Requisito 7).
 *
 * <p>Tipo de dominio puro: depende únicamente de la biblioteca estándar
 * ({@code java.util}) y no utiliza componentes Swing ni de comunicación por
 * sockets (Requisito 1.4).</p>
 */
public class RutaReparto {

    private final String idRuta;
    private final String fechaRuta;
    private final String zonaUrbana;
    private final Mensajero mensajero;
    private boolean cerrada;
    private final List<Guia> listaGuias;

    /**
     * Crea una ruta de reparto con su lista de guías vacía y en estado abierto.
     *
     * @param idRuta     identificador único de la ruta
     * @param fechaRuta  fecha de la ruta
     * @param zonaUrbana zona urbana cubierta por la ruta
     * @param mensajero  mensajero responsable de ejecutar las entregas
     */
    public RutaReparto(String idRuta, String fechaRuta, String zonaUrbana, Mensajero mensajero) {
        this.idRuta = idRuta;
        this.fechaRuta = fechaRuta;
        this.zonaUrbana = zonaUrbana;
        this.mensajero = mensajero;
        this.cerrada = false;
        this.listaGuias = new ArrayList<>();
    }

    /**
     * Agrega la guía indicada a la lista de guías de la ruta (Requisito 7.2).
     *
     * @param guia guía a incorporar en la ruta
     */
    public void agregarGuia(Guia guia) {
        listaGuias.add(guia);
    }

    /**
     * Despacha la ruta estableciendo el estado de cada guía de
     * {@code listaGuias} en {@link EstadoGuia#EN_REPARTO} (Requisito 7.3).
     */
    public void despacharRuta() {
        for (Guia guia : listaGuias) {
            guia.setEstadoActual(EstadoGuia.EN_REPARTO);
        }
    }

    /**
     * Cierra la ruta impidiendo despachos posteriores (Requisito 7.4).
     */
    public void cerrarRuta() {
        this.cerrada = true;
    }

    /**
     * Calcula el porcentaje de efectividad de la ruta como la proporción de
     * guías entregadas respecto al total, multiplicada por 100.
     *
     * @return {@code 0.0} si la ruta no tiene guías (Requisito 7.6); de lo
     *         contrario, el conteo de guías en estado
     *         {@link EstadoGuia#ENTREGADO} dividido entre el total de guías,
     *         multiplicado por 100 (Requisito 7.5)
     */
    public double calcularPorcentajeEfectividad() {
        if (listaGuias.isEmpty()) {
            return 0.0;
        }
        int entregadas = 0;
        for (Guia guia : listaGuias) {
            if (guia.getEstadoActual() == EstadoGuia.ENTREGADO) {
                entregadas++;
            }
        }
        return (entregadas / (double) listaGuias.size()) * 100.0;
    }

    public String getIdRuta() {
        return idRuta;
    }

    public String getFechaRuta() {
        return fechaRuta;
    }

    public String getZonaUrbana() {
        return zonaUrbana;
    }

    public Mensajero getMensajero() {
        return mensajero;
    }

    public List<Guia> getListaGuias() {
        return listaGuias;
    }

    public boolean isCerrada() {
        return cerrada;
    }
}
