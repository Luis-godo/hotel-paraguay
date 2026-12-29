package py.hotelparaguay.vista.componentes;

import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;

import com.formdev.flatlaf.FlatClientProperties;

import py.hotelparaguay.modelo.EstadoReserva;
import py.hotelparaguay.util.Formato;
import py.hotelparaguay.vista.Estilo;

/** Utilidades para tablas con estilo uniforme. */
public final class Tablas {

    private Tablas() {}

    /** Columna de una tabla: título + cómo obtener el valor desde la fila. */
    public record Columna<T>(String titulo, Function<T, Object> valor, int ancho) {}

    /** Modelo de tabla genérico basado en una lista de objetos. */
    public static class Modelo<T> extends AbstractTableModel {
        private static final long serialVersionUID = 1L;
        private final List<Columna<T>> columnas;
        private List<T> filas = List.of();

        public Modelo(List<Columna<T>> columnas) {
            this.columnas = columnas;
        }

        public void setFilas(List<T> filas) {
            this.filas = List.copyOf(filas);
            fireTableDataChanged();
        }

        public T getFila(int i) {
            return i < 0 || i >= filas.size() ? null : filas.get(i);
        }

        public List<T> getFilas() { return filas; }

        @Override public int getRowCount() { return filas.size(); }
        @Override public int getColumnCount() { return columnas.size(); }
        @Override public String getColumnName(int c) { return columnas.get(c).titulo(); }
        @Override public Object getValueAt(int r, int c) { return columnas.get(c).valor().apply(filas.get(r)); }

        @Override
        public Class<?> getColumnClass(int c) {
            if (filas.isEmpty()) return Object.class;
            Object v = getValueAt(0, c);
            return v == null ? Object.class : v.getClass();
        }
    }

    /** Crea una tabla estilizada a partir del modelo. */
    public static <T> JTable crear(Modelo<T> modelo, List<Columna<T>> columnas) {
        JTable t = new JTable(modelo);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setFillsViewportHeight(true);
        t.setAutoCreateRowSorter(true);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().putClientProperty(FlatClientProperties.STYLE,
                "font:bold -1; [light]background:#F8FAFC; [dark]background:#1D232D; bottomSeparatorColor:$Table.gridColor");
        t.putClientProperty(FlatClientProperties.STYLE,
                "[light]background:#FFFFFF; [dark]background:#232A36; [light]gridColor:#EEF1F5; [dark]gridColor:#2E3644;"
                        + " selectionBackground:mix($Component.accentColor,$Table.background,22%); selectionForeground:$Table.foreground;"
                        + " selectionInactiveBackground:mix($Component.accentColor,$Table.background,14%); selectionInactiveForeground:$Table.foreground");

        DefaultTableCellRenderer texto = new DefaultTableCellRenderer();
        texto.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
        t.setDefaultRenderer(Object.class, new Relleno(new DefaultTableCellRenderer()));
        t.setDefaultRenderer(String.class, new Relleno(new DefaultTableCellRenderer()));
        t.setDefaultRenderer(Integer.class, new Relleno(new DefaultTableCellRenderer()));
        t.setDefaultRenderer(BigDecimal.class, new MonedaRenderer());
        t.setDefaultRenderer(LocalDate.class, new FechaRenderer());
        t.setDefaultRenderer(EstadoReserva.class, new EstadoRenderer());

        for (int i = 0; i < columnas.size(); i++) {
            int ancho = columnas.get(i).ancho();
            if (ancho > 0) {
                t.getColumnModel().getColumn(i).setPreferredWidth(ancho);
                if (ancho < 90) t.getColumnModel().getColumn(i).setMaxWidth(ancho + 30);
            }
        }
        return t;
    }

    public static JScrollPane scroll(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.putClientProperty(FlatClientProperties.STYLE, "[light]background:#FFFFFF; [dark]background:#232A36");
        return sp;
    }

    // ------------------------------------------------------------ renderers

    /** Agrega margen interior a las celdas. */
    private static class Relleno implements TableCellRenderer {
        private final DefaultTableCellRenderer base;

        Relleno(DefaultTableCellRenderer base) { this.base = base; }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int r, int c) {
            JLabel l = (JLabel) base.getTableCellRendererComponent(t, v, sel, false, r, c);
            l.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
            l.setHorizontalAlignment(v instanceof Number ? SwingConstants.CENTER : SwingConstants.LEFT);
            return l;
        }
    }

    private static class MonedaRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int r, int c) {
            super.getTableCellRendererComponent(t, Formato.moneda((BigDecimal) v), sel, false, r, c);
            setHorizontalAlignment(SwingConstants.RIGHT);
            setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 18));
            putClientProperty(FlatClientProperties.STYLE, "font:bold");
            return this;
        }
    }

    private static class FechaRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int r, int c) {
            super.getTableCellRendererComponent(t, Formato.fecha((LocalDate) v), sel, false, r, c);
            setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
            return this;
        }
    }

    /** Muestra el estado como una "píldora" de color. */
    private static class EstadoRenderer implements TableCellRenderer {
        private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        private final Pildora pildora = new Pildora();

        EstadoRenderer() { panel.add(pildora); }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int r, int c) {
            EstadoReserva e = (EstadoReserva) v;
            pildora.setTexto(e == null ? "" : e.toString(), colorEstado(e));
            panel.setBackground(sel ? t.getSelectionBackground() : t.getBackground());
            return panel;
        }
    }

    public static Color colorEstado(EstadoReserva e) {
        if (e == null) return Estilo.SIDEBAR_TENUE;
        return switch (e) {
            case ACTIVA -> Estilo.ACENTO;
            case FINALIZADA -> Estilo.EXITO;
            case CANCELADA -> Estilo.PELIGRO;
        };
    }

    /** Etiqueta redondeada de color (badge). */
    public static class Pildora extends JLabel {
        private static final long serialVersionUID = 1L;
        private Color color = Estilo.ACENTO;

        public Pildora() {
            setBorder(BorderFactory.createEmptyBorder(2, 10, 2, 10));
            putClientProperty(FlatClientProperties.STYLE, "font:bold -1");
        }

        public void setTexto(String texto, Color color) {
            setText(texto);
            this.color = color;
            setForeground(Estilo.oscuro() ? Estilo.mezclar(color, Color.WHITE, 0.35) : color.darker());
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Estilo.suave(color));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
