package py.hotelparaguay.vista.componentes;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JComponent;
import javax.swing.JLabel;

import com.formdev.flatlaf.FlatClientProperties;

import net.miginfocom.swing.MigLayout;
import py.hotelparaguay.vista.Estilo;

/** Tarjeta del panel de inicio con un ícono, un número grande y una descripción. */
public class TarjetaEstadistica extends javax.swing.JPanel {

    private static final long serialVersionUID = 1L;

    private final JLabel valor = new JLabel("0");
    private final JLabel detalle;

    public TarjetaEstadistica(String titulo, String icono, Color color, String detalleTexto) {
        super(new MigLayout("insets 18 20 18 20, gap 0", "[]14[grow]", "[]4[]2[]"));
        putClientProperty(FlatClientProperties.STYLE, Estilo.TARJETA);

        JComponent circulo = new CirculoIcono(Estilo.icono(icono, 22, color), color);
        valor.putClientProperty(FlatClientProperties.STYLE, "font:bold +12");
        detalle = Estilo.tenue(detalleTexto);
        detalle.putClientProperty(FlatClientProperties.STYLE, "foreground:$Label.disabledForeground; font:-1");

        add(circulo, "spany 3, aligny top");
        add(Estilo.tenue(titulo), "wrap");
        add(valor, "wrap");
        add(detalle);
    }

    public void setValor(String v) { valor.setText(v); }
    public void setDetalle(String d) { detalle.setText(d); }

    /** Círculo de color suave con un ícono en el centro. */
    private static class CirculoIcono extends JComponent {
        private static final long serialVersionUID = 1L;
        private final javax.swing.Icon icono;
        private final Color color;

        CirculoIcono(javax.swing.Icon icono, Color color) {
            this.icono = icono;
            this.color = color;
            setPreferredSize(new Dimension(46, 46));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Estilo.suave(color));
            g2.fillRoundRect(0, 0, 46, 46, 14, 14);
            icono.paintIcon(this, g2, (46 - icono.getIconWidth()) / 2, (46 - icono.getIconHeight()) / 2);
            g2.dispose();
        }
    }
}
