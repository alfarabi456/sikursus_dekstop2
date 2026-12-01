package util;

import java.awt.Container;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import javax.swing.JComponent;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicScrollPaneUI;

/**
 * Scroll dengan roda mouse yang meluncur halus (easing), bukan melompat.
 */
public class ModernScrollPaneUI extends BasicScrollPaneUI {

    /** Piksel per satu "klik" roda mouse. */
    private static final int LANGKAH = 72;

    public static ComponentUI createUI(JComponent c) {
        return new ModernScrollPaneUI();
    }

    @Override
    protected MouseWheelListener createMouseWheelListener() {
        return new SmoothWheel();
    }

    private final class SmoothWheel implements MouseWheelListener {

        private final Slider vertikal = new Slider();
        private final Slider horizontal = new Slider();

        @Override
        public void mouseWheelMoved(MouseWheelEvent e) {
            if (!scrollpane.isWheelScrollingEnabled() || e.isConsumed()) {
                return;
            }
            JScrollBar vbar = scrollpane.getVerticalScrollBar();
            JScrollBar hbar = scrollpane.getHorizontalScrollBar();

            boolean horizontalMode = e.isShiftDown();
            JScrollBar bar = horizontalMode ? hbar : vbar;

            if (bar == null || !bar.isVisible() || !bar.isEnabled()) {
                // teruskan ke scroll pane induk (bila ada)
                Container p = scrollpane.getParent();
                while (p != null && !(p instanceof JScrollPane)) {
                    p = p.getParent();
                }
                if (p != null) {
                    p.dispatchEvent(SwingUtilities.convertMouseEvent(scrollpane, e, p));
                }
                return;
            }

            (horizontalMode ? horizontal : vertikal)
                    .geser(bar, e.getPreciseWheelRotation() * LANGKAH);
            e.consume();
        }
    }

    /** Animasi menuju target dengan percepatan yang melambat. */
    private static final class Slider {

        private final Timer timer = new Timer(8, null);
        private JScrollBar bar;
        private double sekarang;
        private double target;
        private int terakhirDiset;

        Slider() {
            timer.addActionListener(e -> tick());
        }

        void geser(JScrollBar b, double delta) {
            if (!timer.isRunning() || bar != b
                    || Math.abs(b.getValue() - terakhirDiset) > 1) {
                bar = b;
                sekarang = b.getValue();
                target = sekarang;
            }
            double maks = b.getMaximum() - b.getVisibleAmount();
            target = Math.max(b.getMinimum(), Math.min(maks, target + delta));
            if (!timer.isRunning()) {
                timer.start();
            }
        }

        private void tick() {
            // pengguna menyeret thumb / scroll lewat keyboard: berhenti
            if (Math.abs(bar.getValue() - terakhirDiset) > 1
                    && terakhirDiset != 0) {
                timer.stop();
                return;
            }
            sekarang += (target - sekarang) * 0.2;
            if (Math.abs(target - sekarang) < 0.6) {
                sekarang = target;
                timer.stop();
            }
            terakhirDiset = (int) Math.round(sekarang);
            bar.setValue(terakhirDiset);
        }
    }
}
