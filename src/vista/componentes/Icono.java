package vista.componentes;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;

import javax.swing.Icon;

/**
 * Iconos lineales dibujados vectorialmente, nítidos a cualquier escala y sin
 * depender de archivos externos ni de fuentes de símbolos.
 */
public final class Icono implements Icon {

    /** Tipos de icono disponibles. */
    public enum Tipo {
        /** Marca de verificación. */
        CHECK,
        /** Flechas circulares de actualización. */
        REFRESCAR,
        /** Triángulo de advertencia. */
        ALERTA,
        /** Signo más. */
        MAS,
        /** Avión de papel para enviar o despachar. */
        ENVIAR,
        /** Lupa de búsqueda. */
        BUSCAR,
        /** Caja o paquete. */
        CAJA,
        /** Camión de reparto. */
        CAMION,
        /** Usuario. */
        USUARIO,
        /** Ubicación. */
        UBICACION
    }

    /** Tipo de icono a pintar. */
    private final Tipo tipo;

    /** Tamaño en píxeles del icono cuadrado. */
    private final int tamano;

    /** Color del trazo; si es {@code null} se usa el color de texto del componente. */
    private final Color color;

    /**
     * Crea un icono del tipo, tamaño y color indicados.
     *
     * @param tipo   el tipo de icono
     * @param tamano el tamaño en píxeles
     * @param color  el color del trazo, o {@code null} para heredar el del componente
     */
    public Icono(Tipo tipo, int tamano, Color color) {
        this.tipo = tipo;
        this.tamano = tamano;
        this.color = color;
    }

    /**
     * Crea un icono de 16 píxeles que hereda el color del componente.
     *
     * @param tipo el tipo de icono
     */
    public Icono(Tipo tipo) {
        this(tipo, 16, null);
    }

    /**
     * Pinta el icono en la posición indicada.
     *
     * @param c el componente que lo contiene
     * @param g el contexto gráfico
     * @param x coordenada x
     * @param y coordenada y
     */
    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = Tema.suavizar(g.create());
        g2.translate(x, y);
        double s = tamano / 16.0;
        g2.scale(s, s);
        g2.setColor(color != null ? color : (c != null ? c.getForeground() : Color.BLACK));
        g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (tipo) {
            case CHECK:
                g2.drawPolyline(new int[] {3, 6, 13}, new int[] {8, 12, 4}, 3);
                break;
            case REFRESCAR:
                g2.drawArc(2, 2, 12, 12, 30, 280);
                g2.drawPolyline(new int[] {10, 14, 14}, new int[] {4, 4, 0}, 3);
                break;
            case ALERTA:
                Path2D triangulo = new Path2D.Double();
                triangulo.moveTo(8, 1.8);
                triangulo.lineTo(14.8, 14);
                triangulo.lineTo(1.2, 14);
                triangulo.closePath();
                g2.draw(triangulo);
                g2.drawLine(8, 6, 8, 9);
                g2.fillOval(7, 11, 2, 2);
                break;
            case MAS:
                g2.drawLine(8, 3, 8, 13);
                g2.drawLine(3, 8, 13, 8);
                break;
            case ENVIAR:
                Path2D avion = new Path2D.Double();
                avion.moveTo(1.5, 7.5);
                avion.lineTo(14.5, 1.5);
                avion.lineTo(9.5, 14.5);
                avion.lineTo(7.5, 9);
                avion.closePath();
                g2.draw(avion);
                g2.drawLine(7, 9, 14, 2);
                break;
            case BUSCAR:
                g2.drawOval(2, 2, 9, 9);
                g2.drawLine(10, 10, 14, 14);
                break;
            case CAJA:
                g2.drawRect(2, 5, 12, 9);
                g2.drawPolyline(new int[] {2, 4, 12, 14}, new int[] {5, 2, 2, 5}, 4);
                g2.drawLine(6, 8, 10, 8);
                break;
            case CAMION:
                g2.drawRect(1, 4, 9, 7);
                g2.drawPolyline(new int[] {10, 13, 15, 15, 10}, new int[] {6, 6, 9, 11, 11}, 5);
                g2.drawOval(3, 11, 3, 3);
                g2.drawOval(11, 11, 3, 3);
                break;
            case USUARIO:
                g2.drawOval(5, 2, 6, 6);
                g2.drawArc(2, 9, 12, 10, 0, 180);
                break;
            case UBICACION:
                Path2D pin = new Path2D.Double();
                pin.moveTo(8, 15);
                pin.curveTo(3, 9, 3, 7, 3, 6);
                pin.curveTo(3, 3, 5.5, 1, 8, 1);
                pin.curveTo(10.5, 1, 13, 3, 13, 6);
                pin.curveTo(13, 7, 13, 9, 8, 15);
                g2.draw(pin);
                g2.drawOval(6, 4, 4, 4);
                break;
            default:
                break;
        }
        g2.dispose();
    }

    /**
     * Devuelve el ancho del icono.
     *
     * @return el ancho en píxeles
     */
    @Override
    public int getIconWidth() {
        return tamano;
    }

    /**
     * Devuelve el alto del icono.
     *
     * @return el alto en píxeles
     */
    @Override
    public int getIconHeight() {
        return tamano;
    }
}
