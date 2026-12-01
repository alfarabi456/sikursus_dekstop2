package util;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.KeyboardFocusManager;
import java.awt.Window;
import java.awt.event.HierarchyEvent;
import java.awt.event.HierarchyListener;
import java.util.Enumeration;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIDefaults;
import javax.swing.UIManager;
import javax.swing.plaf.BorderUIResource;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;

/**
 * Tema tunggal aplikasi SIKURSUS.
 *
 * Semua warna, font, dan komponen visual (tombol, tabel, scrollbar,
 * combo box, field) diatur dari sini supaya seluruh form tampil seragam.
 * Panggil Theme.install() sebelum komponen Swing dibuat (idempotent).
 */
public final class Theme {

    // =========================
    // PALET WARNA (satu keluarga: navy - biru - slate)
    // =========================

    /** Sidebar, header form, judul. */
    public static final Color NAVY = new Color(0x14, 0x28, 0x4B);
    /** Hover pada area navy (sidebar). */
    public static final Color NAVY_HOVER = new Color(0x22, 0x3C, 0x6A);
    /** Aksen utama: tombol aksi, link, fokus. */
    public static final Color PRIMARY = new Color(0x2A, 0x5B, 0xA0);
    /** Tombol sekunder (Reset, Tutup, Cetak). */
    public static final Color SECONDARY = new Color(0x5B, 0x68, 0x7D);
    /** Aksi berbahaya (Hapus) - dibuat redup agar tetap profesional. */
    public static final Color DANGER = new Color(0xB4, 0x3A, 0x3A);

    /** Latar belakang aplikasi. */
    public static final Color BG = new Color(0xF4, 0xF6, 0xFA);
    /** Kartu, panel form, tabel. */
    public static final Color SURFACE = Color.WHITE;
    /** Garis tepi halus. */
    public static final Color BORDER = new Color(0xD9, 0xE0, 0xEA);
    /** Baris selang-seling tabel. */
    public static final Color STRIPE = new Color(0xF8, 0xFA, 0xFD);
    /** Latar baris terpilih / hover lembut. */
    public static final Color SELECTION = new Color(0xDD, 0xE7, 0xF5);

    public static final Color TEXT = new Color(0x1E, 0x29, 0x3B);
    public static final Color MUTED = new Color(0x64, 0x74, 0x8B);
    public static final Color TEXT_ON_DARK = Color.WHITE;
    /** Teks sekunder di atas navy. */
    public static final Color TEXT_ON_DARK_MUTED = new Color(0xB8, 0xC6, 0xDE);

    public static final Color DISABLED_BG = new Color(0xE6, 0xEA, 0xF1);
    public static final Color DISABLED_TEXT = new Color(0x9A, 0xA5, 0xB5);

    // =========================
    // FONT
    // =========================

    public static final String FONT_FAMILY = pilihFont();

    public static Font font(int style, int size) {
        return new Font(FONT_FAMILY, style, size);
    }

    private static String pilihFont() {
        String[] kandidat = {"Segoe UI", "Inter", "SF Pro Text",
            "Helvetica Neue", "Roboto", "Arial"};
        try {
            java.util.Set<String> ada = new java.util.HashSet<>(
                    java.util.Arrays.asList(
                            GraphicsEnvironment.getLocalGraphicsEnvironment()
                                    .getAvailableFontFamilyNames(Locale.ENGLISH)));
            for (String f : kandidat) {
                if (ada.contains(f)) {
                    return f;
                }
            }
        } catch (Throwable ignored) {
            // lanjut ke default
        }
        return Font.SANS_SERIF;
    }

    // =========================
    // UTILITAS WARNA
    // =========================

    /** Campur dua warna. t=0 -> a, t=1 -> b. */
    public static Color blend(Color a, Color b, float t) {
        if (t <= 0f) {
            return a;
        }
        if (t >= 1f) {
            return b;
        }
        return new Color(
                Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    public static Color darker(Color c, float amount) {
        return blend(c, Color.BLACK, amount);
    }

    // =========================
    // INSTALASI
    // =========================

    private static boolean terpasang = false;

    public static synchronized void install() {
        if (terpasang) {
            return;
        }
        terpasang = true;

        // Teks lebih halus
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        try {
            MetalLookAndFeel.setCurrentTheme(new SikursusTheme());
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception ex) {
            // pakai L&F bawaan bila gagal
        }

        UIDefaults d = UIManager.getLookAndFeelDefaults();

        // Font seragam
        FontUIResource normal = new FontUIResource(font(Font.PLAIN, 12));
        FontUIResource tebal = new FontUIResource(font(Font.BOLD, 12));
        Enumeration<Object> keys = d.keys();
        while (keys.hasMoreElements()) {
            Object k = keys.nextElement();
            if (k instanceof String && ((String) k).endsWith(".font")
                    && d.get(k) instanceof Font) {
                d.put(k, normal);
            }
        }
        d.put("TableHeader.font", tebal);
        d.put("TitledBorder.font", tebal);

        // Warna dasar
        put(d, "control", BG);
        put(d, "Panel.background", BG);
        put(d, "Label.foreground", TEXT);
        put(d, "OptionPane.background", SURFACE);
        put(d, "OptionPane.messageForeground", TEXT);
        put(d, "TextField.background", SURFACE);
        put(d, "TextField.foreground", TEXT);
        put(d, "TextField.selectionBackground", SELECTION);
        put(d, "TextField.selectionForeground", TEXT);
        put(d, "TextField.caretForeground", PRIMARY);
        put(d, "PasswordField.background", SURFACE);
        put(d, "PasswordField.foreground", TEXT);
        put(d, "PasswordField.selectionBackground", SELECTION);
        put(d, "PasswordField.selectionForeground", TEXT);
        put(d, "PasswordField.caretForeground", PRIMARY);
        put(d, "FormattedTextField.selectionBackground", SELECTION);
        put(d, "FormattedTextField.selectionForeground", TEXT);
        put(d, "TextArea.background", SURFACE);
        put(d, "TextArea.selectionBackground", SELECTION);
        put(d, "TextArea.selectionForeground", TEXT);
        put(d, "TextPane.selectionBackground", SELECTION);
        put(d, "TextPane.selectionForeground", TEXT);
        put(d, "ComboBox.background", SURFACE);
        put(d, "ComboBox.foreground", TEXT);
        put(d, "ComboBox.selectionBackground", SELECTION);
        put(d, "ComboBox.selectionForeground", TEXT);
        put(d, "List.background", SURFACE);
        put(d, "List.foreground", TEXT);
        put(d, "List.selectionBackground", SELECTION);
        put(d, "List.selectionForeground", TEXT);
        put(d, "Button.background", PRIMARY);
        put(d, "Button.foreground", TEXT_ON_DARK);
        put(d, "ScrollPane.background", SURFACE);
        put(d, "Viewport.background", SURFACE);
        put(d, "ToolTip.background", NAVY);
        put(d, "ToolTip.foreground", TEXT_ON_DARK);
        put(d, "PopupMenu.background", SURFACE);
        put(d, "Menu.selectionBackground", SELECTION);
        put(d, "Menu.selectionForeground", TEXT);
        put(d, "MenuItem.background", SURFACE);
        put(d, "MenuItem.foreground", TEXT);
        put(d, "MenuItem.selectionBackground", SELECTION);
        put(d, "MenuItem.selectionForeground", TEXT);

        // Tabel
        put(d, "Table.background", SURFACE);
        put(d, "Table.foreground", TEXT);
        put(d, "Table.selectionBackground", SELECTION);
        put(d, "Table.selectionForeground", TEXT);
        put(d, "Table.gridColor", BORDER);
        put(d, "TableHeader.background", NAVY);
        put(d, "TableHeader.foreground", TEXT_ON_DARK);

        // Border
        d.put("TextField.border", new BorderUIResource(new FieldBorder()));
        d.put("PasswordField.border", new BorderUIResource(new FieldBorder()));
        d.put("FormattedTextField.border", new BorderUIResource(new FieldBorder()));
        d.put("ScrollPane.border", new BorderUIResource(
                BorderFactory.createLineBorder(BORDER)));
        d.put("PopupMenu.border", new BorderUIResource(
                BorderFactory.createLineBorder(BORDER)));
        d.put("ToolTip.border", new BorderUIResource(
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        d.put("TextArea.margin", new Insets(6, 8, 6, 8));

        // UI delegate (tombol, scroll, tabel, combo)
        d.put("ButtonUI", "util.ModernButtonUI");
        d.put("ScrollBarUI", "util.ModernScrollBarUI");
        d.put("ScrollPaneUI", "util.ModernScrollPaneUI");
        d.put("TableUI", "util.ModernTableUI");
        d.put("ComboBoxUI", "util.ModernComboBoxUI");

        // Border field ikut berubah saat fokus pindah
        KeyboardFocusManager.getCurrentKeyboardFocusManager()
                .addPropertyChangeListener("permanentFocusOwner", e -> {
                    repaintField(e.getOldValue());
                    repaintField(e.getNewValue());
                });
    }

    private static void put(UIDefaults d, String key, Color c) {
        d.put(key, new ColorUIResource(c));
    }

    private static void repaintField(Object o) {
        if (o instanceof JComponent) {
            JComponent c = (JComponent) o;
            c.repaint();
            if (c.getParent() instanceof JComponent) {
                // editor combo box: border ada di parent
                c.getParent().repaint();
            }
        }
    }

    /** Tema Metal dasar: flat, tanpa gradien, dengan palet SIKURSUS. */
    private static final class SikursusTheme extends DefaultMetalTheme {

        @Override
        public String getName() {
            return "SIKURSUS";
        }

        private final ColorUIResource p1 = new ColorUIResource(BORDER);
        private final ColorUIResource p2 = new ColorUIResource(SELECTION);
        private final ColorUIResource p3 = new ColorUIResource(SELECTION);
        private final ColorUIResource s1 = new ColorUIResource(0xB8C2D2);
        private final ColorUIResource s2 = new ColorUIResource(BORDER);
        private final ColorUIResource s3 = new ColorUIResource(BG);
        private final ColorUIResource black = new ColorUIResource(TEXT);
        private final ColorUIResource white = new ColorUIResource(SURFACE);

        @Override
        protected ColorUIResource getPrimary1() {
            return p1;
        }

        @Override
        protected ColorUIResource getPrimary2() {
            return p2;
        }

        @Override
        protected ColorUIResource getPrimary3() {
            return p3;
        }

        @Override
        protected ColorUIResource getSecondary1() {
            return s1;
        }

        @Override
        protected ColorUIResource getSecondary2() {
            return s2;
        }

        @Override
        protected ColorUIResource getSecondary3() {
            return s3;
        }

        @Override
        protected ColorUIResource getBlack() {
            return black;
        }

        @Override
        protected ColorUIResource getWhite() {
            return white;
        }
    }

    // =========================
    // ANIMASI JENDELA
    // =========================

    /**
     * Jendela muncul dengan fade-in halus saat pertama kali tampil.
     * Dipanggil sebelum setVisible(true). Bila sistem tidak mendukung
     * transparansi, jendela tampil biasa.
     */
    public static void fadeOnFirstShow(final Window w) {
        try {
            GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getDefaultScreenDevice();
            if (!gd.isWindowTranslucencySupported(
                    GraphicsDevice.WindowTranslucency.TRANSLUCENT)) {
                return;
            }
            w.setOpacity(0f);
        } catch (Throwable t) {
            return;
        }

        w.addHierarchyListener(new HierarchyListener() {
            @Override
            public void hierarchyChanged(HierarchyEvent e) {
                if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) == 0
                        || !w.isShowing()) {
                    return;
                }
                w.removeHierarchyListener(this);

                final long mulai = System.nanoTime();
                final int durasiMs = 220;
                final Timer timer = new Timer(10, null);
                timer.addActionListener(ev -> {
                    float t = (System.nanoTime() - mulai) / 1_000_000f / durasiMs;
                    if (t >= 1f) {
                        t = 1f;
                        timer.stop();
                    }
                    float eased = 1f - (1f - t) * (1f - t) * (1f - t);
                    try {
                        w.setOpacity(Math.min(1f, eased));
                    } catch (Throwable ex) {
                        timer.stop();
                    }
                });
                timer.start();
            }
        });
    }

    /** Repaint aman dari komponen manapun. */
    static void repaintLater(final Component c) {
        SwingUtilities.invokeLater(c::repaint);
    }

    private Theme() {
    }
}
