package util;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollBar;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicScrollBarUI;

/** Scrollbar tipis tanpa tombol panah, thumb membulat. */
public class ModernScrollBarUI extends BasicScrollBarUI {

    private static final int LEBAR = 11;

    public static ComponentUI createUI(JComponent c) {
        return new ModernScrollBarUI();
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return nol();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return nol();
    }

    private JButton nol() {
        JButton b = new JButton();
        Dimension d = new Dimension(0, 0);
        b.setPreferredSize(d);
        b.setMinimumSize(d);
        b.setMaximumSize(d);
        b.setFocusable(false);
        return b;
    }

    @Override
    public Dimension getPreferredSize(JComponent c) {
        return scrollbar.getOrientation() == JScrollBar.VERTICAL
                ? new Dimension(LEBAR, 48) : new Dimension(48, LEBAR);
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
        Color bg = scrollbar.getBackground();
        g.setColor(bg == null || bg instanceof javax.swing.plaf.UIResource ? Theme.BG : bg);
        g.fillRect(r.x, r.y, r.width, r.height);
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
        if (r.isEmpty() || !scrollbar.isEnabled()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        Color warna = isDragging ? Theme.PRIMARY
                : isThumbRollover() ? Theme.MUTED
                : Theme.blend(Theme.MUTED, Theme.BG, 0.45f);
        g2.setColor(warna);

        int pad = 2;
        g2.fillRoundRect(r.x + pad, r.y + pad,
                r.width - pad * 2, r.height - pad * 2,
                LEBAR, LEBAR);
        g2.dispose();
    }
}
