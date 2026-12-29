package py.hotelparaguay.vista.componentes;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.formdev.flatlaf.FlatClientProperties;

import py.hotelparaguay.util.Formato;
import py.hotelparaguay.vista.Estilo;

/**
 * Campo de fecha (dd/mm/aaaa) con un calendario desplegable.
 * Se puede escribir la fecha a mano o elegirla con el mouse.
 */
public class CampoFecha extends JTextField {

    private static final long serialVersionUID = 1L;

    private final List<Consumer<LocalDate>> oyentes = new ArrayList<>();
    private final JPopupMenu popup = new JPopupMenu();
    private YearMonth mesVisible = YearMonth.now();

    public CampoFecha(LocalDate inicial) {
        super(10);
        Estilo.placeholder(this, "dd/mm/aaaa");
        setFecha(inicial);

        JButton btn = new JButton(Estilo.icono("calendario", 16));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setToolTipText("Elegir en el calendario");
        btn.addActionListener(e -> abrirCalendario());
        JToolBar barra = new JToolBar();
        barra.add(btn);
        putClientProperty(FlatClientProperties.TEXT_FIELD_TRAILING_COMPONENT, barra);

        getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { cambio(); }
            @Override public void removeUpdate(DocumentEvent e) { cambio(); }
            @Override public void changedUpdate(DocumentEvent e) { cambio(); }
        });
    }

    /** Fecha ingresada, o {@code null} si el texto no es una fecha válida. */
    public LocalDate getFecha() {
        return Formato.parsearFecha(getText());
    }

    public void setFecha(LocalDate f) {
        setText(f == null ? "" : Formato.fecha(f));
    }

    public void alCambiar(Consumer<LocalDate> oyente) {
        oyentes.add(oyente);
    }

    private void cambio() {
        LocalDate f = getFecha();
        Estilo.marcarError(this, !getText().isBlank() && f == null);
        oyentes.forEach(o -> o.accept(f));
    }

    // ------------------------------------------------------------ calendario

    private void abrirCalendario() {
        LocalDate f = getFecha();
        mesVisible = YearMonth.from(f != null ? f : LocalDate.now());
        reconstruir();
        popup.show(this, 0, getHeight() + 2);
    }

    private void reconstruir() {
        popup.removeAll();
        JPanel cal = new JPanel(new BorderLayout(0, 8));
        cal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Cabecera: < Mes Año >
        JPanel cab = new JPanel(new BorderLayout());
        JButton ant = botonNav("izquierda", () -> { mesVisible = mesVisible.minusMonths(1); reconstruir(); });
        JButton sig = botonNav("derecha", () -> { mesVisible = mesVisible.plusMonths(1); reconstruir(); });
        String nombreMes = mesVisible.getMonth().getDisplayName(TextStyle.FULL, Formato.ES_PY);
        JLabel lblMes = new JLabel(Character.toUpperCase(nombreMes.charAt(0)) + nombreMes.substring(1)
                + " " + mesVisible.getYear(), SwingConstants.CENTER);
        lblMes.putClientProperty(FlatClientProperties.STYLE, "font:bold +1");
        cab.add(ant, BorderLayout.WEST);
        cab.add(lblMes, BorderLayout.CENTER);
        cab.add(sig, BorderLayout.EAST);

        // Grilla de días (comienza en lunes)
        JPanel grilla = new JPanel(new GridLayout(0, 7, 2, 2));
        for (DayOfWeek d : DayOfWeek.values()) {
            JLabel l = new JLabel(d.getDisplayName(TextStyle.SHORT, Formato.ES_PY).substring(0, 2), SwingConstants.CENTER);
            l.putClientProperty(FlatClientProperties.STYLE, "foreground:$Label.disabledForeground; font:-1");
            grilla.add(l);
        }
        int desfase = mesVisible.atDay(1).getDayOfWeek().getValue() - 1;
        for (int i = 0; i < desfase; i++) {
            grilla.add(new JLabel());
        }
        LocalDate hoy = LocalDate.now();
        LocalDate seleccionada = getFecha();
        for (int dia = 1; dia <= mesVisible.lengthOfMonth(); dia++) {
            LocalDate fecha = mesVisible.atDay(dia);
            JButton b = new JButton(String.valueOf(dia));
            b.setPreferredSize(new Dimension(36, 32));
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            String estilo = "arc:999; margin:2,2,2,2; borderWidth:0; focusWidth:0; background:null";
            if (fecha.equals(seleccionada)) {
                estilo = "arc:999; margin:2,2,2,2; borderWidth:0; focusWidth:0;"
                        + " background:$Component.accentColor; foreground:#FFFFFF; font:bold";
            } else if (fecha.equals(hoy)) {
                estilo += "; foreground:$Component.accentColor; font:bold";
            }
            b.putClientProperty(FlatClientProperties.STYLE, estilo);
            b.putClientProperty(FlatClientProperties.BUTTON_TYPE, fecha.equals(seleccionada) ? null
                    : FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
            b.addActionListener(e -> {
                setFecha(fecha);
                popup.setVisible(false);
                requestFocusInWindow();
            });
            grilla.add(b);
        }

        JButton btnHoy = new JButton("Hoy");
        btnHoy.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        btnHoy.putClientProperty(FlatClientProperties.STYLE, "foreground:$Component.accentColor");
        btnHoy.addActionListener(e -> {
            setFecha(LocalDate.now());
            popup.setVisible(false);
        });

        cal.add(cab, BorderLayout.NORTH);
        cal.add(grilla, BorderLayout.CENTER);
        cal.add(btnHoy, BorderLayout.SOUTH);
        popup.add(cal);
        popup.pack();
        popup.revalidate();
        popup.repaint();
    }

    private JButton botonNav(String icono, Runnable accion) {
        JButton b = new JButton(Estilo.icono(icono, 16));
        b.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> accion.run());
        return b;
    }
}
