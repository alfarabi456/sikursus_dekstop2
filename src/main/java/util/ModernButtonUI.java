package util;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.UIResource;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicGraphicsUtils;

/**
 * Tombol datar dengan sudut membulat dan transisi hover/tekan yang halus.
 *
 * - Warna dasar = background tombol. Bila tombol tidak diberi warna sendiri,
 *   varian ditentukan dari teksnya (Hapus = merah redup, Reset/Tutup/Batal =
 *   slate, lainnya = biru utama).
 * - Tombol dengan clientProperty "sidebar" = true tampil sebagai item menu
 *   di atas panel navy.
 */
public class ModernButtonUI extends BasicButtonUI {

    public static final String SIDEBAR = "sikursus.sidebar";
    /** Tombol tanpa latar (ikon/teks saja), misalnya tombol mata password. */
    public static final String FLAT = "sikursus.flat";
    private static final String ANIM = "sikursus.anim";
    private static final int ARC = 10;

    public static ComponentUI createUI(JComponent c) {
        return new ModernButtonUI();
    }

    @Override
    protected void installDefaults(AbstractButton b) {
        super.installDefaults(b);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        b.setMargin(new javax.swing.plaf.InsetsUIResource(3, 14, 3, 14));
    }

    @Override
    public void installUI(JComponent c) {
        super.installUI(c);
        final AbstractButton b = (AbstractButton) c;
        final Anim anim = new Anim(b, 160);
        b.putClientProperty(ANIM, anim);
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                anim.to(b.isEnabled());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                anim.to(false);
            }
        });
    }

    // Tombol tidak mengisi latar persegi: sudut membulat harus transparan.
    @Override
    public void update(Graphics g, JComponent c) {
        paint(g, c);
    }

    @Override
    public void paint(Graphics g, JComponent c) {
        AbstractButton b = (AbstractButton) c;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Anim anim = (Anim) b.getClientProperty(ANIM);
        float t = anim == null ? 0f : anim.value();
        boolean tekan = b.getModel().isArmed() && b.getModel().isPressed();
        int w = b.getWidth();
        int h = b.getHeight();

        if (Boolean.TRUE.equals(b.getClientProperty(SIDEBAR))) {
            paintSidebar(g2, b, t, tekan, w, h);
        } else if (!Boolean.TRUE.equals(b.getClientProperty(FLAT))) {
            paintFilled(g2, b, t, tekan, w, h);
        }
        g2.dispose();

        super.paint(g, c); // ikon + teks
    }

    private void paintFilled(Graphics2D g2, AbstractButton b, float t,
            boolean tekan, int w, int h) {
        Color dasar = warnaDasar(b);
        Color isi;
        if (!b.isEnabled()) {
            isi = Theme.DISABLED_BG;
        } else if (tekan) {
            isi = Theme.darker(dasar, 0.24f);
        } else {
            isi = Theme.blend(dasar, Theme.darker(dasar, 0.14f), t);
        }
        g2.setColor(isi);
        g2.fillRoundRect(0, 0, w, h, ARC, ARC);
    }

    private void paintSidebar(Graphics2D g2, AbstractButton b, float t,
            boolean tekan, int w, int h) {
        if (!b.isEnabled()) {
            return;
        }
        Color isi = Theme.blend(Theme.NAVY, Theme.NAVY_HOVER, tekan ? 1f : t);
        g2.setColor(isi);
        g2.fillRoundRect(0, 0, w, h, ARC, ARC);

        // garis aksen kiri yang tumbuh saat hover
        int tinggi = Math.round((h - 20) * t);
        if (tinggi > 0) {
            g2.setColor(Theme.TEXT_ON_DARK);
            g2.fillRoundRect(0, (h - tinggi) / 2, 3, tinggi, 3, 3);
        }
    }

    @Override
    protected void paintText(Graphics g, AbstractButton b, Rectangle textRect, String text) {
        FontMetrics fm = g.getFontMetrics(b.getFont());
        g.setFont(b.getFont());
        ((Graphics2D) g).setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Color warna;
        if (Boolean.TRUE.equals(b.getClientProperty(SIDEBAR))) {
            Anim anim = (Anim) b.getClientProperty(ANIM);
            float t = anim == null ? 0f : anim.value();
            warna = b.isEnabled()
                    ? Theme.blend(Theme.TEXT_ON_DARK_MUTED, Theme.TEXT_ON_DARK, t)
                    : Theme.blend(Theme.NAVY, Theme.TEXT_ON_DARK_MUTED, 0.35f);
        } else if (!b.isEnabled()) {
            warna = Theme.DISABLED_TEXT;
        } else if (Boolean.TRUE.equals(b.getClientProperty(FLAT))) {
            Anim anim = (Anim) b.getClientProperty(ANIM);
            float t = anim == null ? 0f : anim.value();
            warna = Theme.blend(Theme.MUTED, Theme.PRIMARY, t);
        } else {
            Color fg = b.getForeground();
            warna = (fg == null || fg instanceof UIResource) ? Theme.TEXT_ON_DARK : fg;
        }
        g.setColor(warna);

        int geser = getTextShiftOffset();
        BasicGraphicsUtils.drawStringUnderlineCharAt(g, text,
                b.getDisplayedMnemonicIndex(),
                textRect.x + geser,
                textRect.y + fm.getAscent() + geser);
    }

    @Override
    protected void paintFocus(Graphics g, AbstractButton b, Rectangle viewRect,
            Rectangle textRect, Rectangle iconRect) {
        // fokus tidak digambar; hover/tekan sudah cukup jelas
    }

    @Override
    public Dimension getMinimumSize(JComponent c) {
        return getPreferredSize(c);
    }

    private Color warnaDasar(AbstractButton b) {
        Color bg = b.getBackground();
        if (bg != null && !(bg instanceof UIResource)) {
            return bg;
        }
        String t = b.getText() == null ? "" : b.getText().toLowerCase();
        if (t.contains("hapus") || t.contains("delete")) {
            return Theme.DANGER;
        }
        if (t.contains("reset") || t.contains("batal") || t.contains("tutup")
                || t.contains("keluar") || t.contains("baru")
                || t.contains("bersih") || t.contains("kembali")
                || t.contains("cetak")) {
            return Theme.SECONDARY;
        }
        return Theme.PRIMARY;
    }
}
