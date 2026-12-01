package util;

import javax.swing.JComponent;
import javax.swing.Timer;

/**
 * Animator 0..1 dengan easing (smoothstep) untuk efek hover yang halus.
 * Dipakai tombol dan kartu: panggil to(true/false), baca value() saat paint.
 */
public final class Anim {

    private static final int TICK_MS = 12;

    private final JComponent comp;
    private final float step;
    private final Timer timer;
    private float progress = 0f;
    private float target = 0f;

    public Anim(JComponent comp, int durationMs) {
        this.comp = comp;
        this.step = TICK_MS / (float) Math.max(1, durationMs);
        this.timer = new Timer(TICK_MS, e -> tick());
        this.timer.setCoalesce(true);
    }

    public void to(boolean on) {
        target = on ? 1f : 0f;
        if (progress != target && !timer.isRunning()) {
            timer.start();
        }
    }

    private void tick() {
        if (progress < target) {
            progress = Math.min(target, progress + step);
        } else {
            progress = Math.max(target, progress - step);
        }
        comp.repaint();
        if (progress == target) {
            timer.stop();
        }
    }

    /** Nilai dengan easing, 0..1. */
    public float value() {
        return progress * progress * (3f - 2f * progress);
    }
}
