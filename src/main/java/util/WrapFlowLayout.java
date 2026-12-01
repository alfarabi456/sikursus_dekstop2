package util;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;

/**
 * FlowLayout yang menghitung tinggi preferensi dengan memperhitungkan
 * baris yang membungkus, sehingga komponen di baris kedua tidak terpotong.
 */
public class WrapFlowLayout extends FlowLayout {

    public WrapFlowLayout(int align, int hgap, int vgap) {
        super(align, hgap, vgap);
    }

    @Override
    public Dimension preferredLayoutSize(Container target) {
        return ukuran(target, true);
    }

    @Override
    public Dimension minimumLayoutSize(Container target) {
        Dimension d = ukuran(target, false);
        d.width -= getHgap() + 1;
        return d;
    }

    private Dimension ukuran(Container target, boolean preferred) {
        synchronized (target.getTreeLock()) {
            int lebarTarget = target.getSize().width;
            if (lebarTarget == 0) {
                lebarTarget = Integer.MAX_VALUE;
            }
            Insets in = target.getInsets();
            int maks = lebarTarget - (in.left + in.right + getHgap() * 2);

            int lebar = 0;
            int tinggi = in.top + in.bottom + getVgap() * 2;
            int barisW = 0;
            int barisH = 0;

            for (int i = 0; i < target.getComponentCount(); i++) {
                Component m = target.getComponent(i);
                if (!m.isVisible()) {
                    continue;
                }
                Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
                if (barisW + d.width > maks && barisW > 0) {
                    lebar = Math.max(lebar, barisW);
                    tinggi += barisH + getVgap();
                    barisW = 0;
                    barisH = 0;
                }
                barisW += d.width + (barisW > 0 ? getHgap() : 0);
                barisH = Math.max(barisH, d.height);
            }
            lebar = Math.max(lebar, barisW);
            tinggi += barisH;
            return new Dimension(lebar + in.left + in.right + getHgap() * 2, tinggi);
        }
    }
}
