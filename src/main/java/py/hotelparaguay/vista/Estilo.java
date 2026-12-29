package py.hotelparaguay.vista;

import java.awt.Color;
import java.util.Map;
import java.util.function.Supplier;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.extras.FlatAnimatedLafChange;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import com.formdev.flatlaf.themes.FlatMacLightLaf;

/**
 * Paleta de colores, tema e utilidades visuales compartidas por todas las pantallas.
 */
public final class Estilo {

    public static final Color ACENTO = new Color(0x2F6FED);
    public static final Color EXITO = new Color(0x16A34A);
    public static final Color PELIGRO = new Color(0xDC2626);
    public static final Color AVISO = new Color(0xD97706);
    public static final Color VIOLETA = new Color(0x7C3AED);

    public static final Color SIDEBAR_FONDO = new Color(0x0F172A);
    public static final Color SIDEBAR_HOVER = new Color(0x1E293B);
    public static final Color SIDEBAR_TEXTO = new Color(0xCBD5E1);
    public static final Color SIDEBAR_TENUE = new Color(0x64748B);

    /** Estilo FlatLaf para "tarjetas" (paneles redondeados que resaltan sobre el fondo). */
    public static final String TARJETA = "arc:18; [light]background:#FFFFFF; [dark]background:#232A36";
    public static final String FONDO_CONTENIDO = "[light]background:#F3F5F9; [dark]background:#171B23";

    private Estilo() {}

    // ------------------------------------------------------------------ tema

    public static void aplicarTema(boolean oscuro) {
        FlatLaf.setGlobalExtraDefaults(Map.of("@accentColor", "#2F6FED"));
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("CheckBox.arc", 6);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.innerFocusWidth", 0);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new java.awt.Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("Table.rowHeight", 36);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.intercellSpacing", new java.awt.Dimension(0, 1));
        UIManager.put("TableHeader.height", 36);
        UIManager.put("TableHeader.separatorColor", new Color(0, 0, 0, 0));
        UIManager.put("TitlePane.unifiedBackground", true);
        UIManager.put("PopupMenu.borderCornerRadius", 12);
        if (oscuro) {
            FlatMacDarkLaf.setup();
        } else {
            FlatMacLightLaf.setup();
        }
    }

    /** Cambia de tema con una transición animada. */
    public static void alternarTema() {
        FlatAnimatedLafChange.showSnapshot();
        aplicarTema(!FlatLaf.isLafDark());
        FlatLaf.updateUI();
        FlatAnimatedLafChange.hideSnapshotWithAnimation();
    }

    public static boolean oscuro() {
        return FlatLaf.isLafDark();
    }

    // ---------------------------------------------------------------- íconos

    /** Ícono SVG pintado con un color fijo. */
    public static FlatSVGIcon icono(String nombre, int tam, Color color) {
        return icono(nombre, tam, () -> color);
    }

    /** Ícono SVG cuyo color se evalúa al pintarse (se adapta al cambio de tema). */
    public static FlatSVGIcon icono(String nombre, int tam, Supplier<Color> color) {
        FlatSVGIcon ic = new FlatSVGIcon("py/hotelparaguay/iconos/" + nombre + ".svg", tam, tam);
        ic.setColorFilter(new FlatSVGIcon.ColorFilter(c -> color.get()));
        return ic;
    }

    /** Ícono que usa el color de texto del tema actual. */
    public static FlatSVGIcon icono(String nombre, int tam) {
        return icono(nombre, tam, () -> UIManager.getColor("Label.foreground"));
    }

    // ---------------------------------------------------------- componentes

    public static JPanel tarjeta(java.awt.LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.putClientProperty(FlatClientProperties.STYLE, TARJETA);
        return p;
    }

    public static JLabel titulo(String texto, String clase) {
        JLabel l = new JLabel(texto);
        l.putClientProperty(FlatClientProperties.STYLE_CLASS, clase);
        return l;
    }

    public static JLabel tenue(String texto) {
        JLabel l = new JLabel(texto);
        l.putClientProperty(FlatClientProperties.STYLE, "foreground:$Label.disabledForeground");
        return l;
    }

    public static JButton botonPrimario(String texto, String icono) {
        JButton b = new JButton(texto, icono == null ? null : icono(icono, 16, Color.WHITE));
        b.putClientProperty(FlatClientProperties.STYLE,
                "background:$Component.accentColor; foreground:#FFFFFF; font:bold;"
                        + " borderWidth:0; focusWidth:0; innerFocusWidth:0; margin:7,16,7,16; iconTextGap:8");
        b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton botonPeligro(String texto, String icono) {
        JButton b = new JButton(texto, icono == null ? null : icono(icono, 16, PELIGRO));
        b.putClientProperty(FlatClientProperties.STYLE,
                "foreground:#DC2626; margin:7,14,7,14; iconTextGap:8");
        b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton botonSecundario(String texto, String icono) {
        JButton b = new JButton(texto, icono == null ? null : icono(icono, 16));
        b.putClientProperty(FlatClientProperties.STYLE, "margin:7,14,7,14; iconTextGap:8");
        b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return b;
    }

    /** Marca (o desmarca) un campo con borde rojo de error. */
    public static void marcarError(JComponent c, boolean error) {
        c.putClientProperty(FlatClientProperties.OUTLINE, error ? FlatClientProperties.OUTLINE_ERROR : null);
    }

    public static void placeholder(JComponent c, String texto) {
        c.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, texto);
    }

    public static Color mezclar(Color a, Color b, double t) {
        return new Color(
                (int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    /** Color suave de fondo para "chips"/badges a partir de un color fuerte. */
    public static Color suave(Color fuerte) {
        Color fondo = oscuro() ? new Color(0x232A36) : Color.WHITE;
        return mezclar(fondo, fuerte, oscuro() ? 0.28 : 0.13);
    }
}
