package util;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Insets;
import javax.swing.border.AbstractBorder;
import javax.swing.text.JTextComponent;

/** Border input: garis tipis, berubah biru saat fokus. */
public class FieldBorder extends AbstractBorder {

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
        boolean fokus = c.hasFocus() && c.isEnabled();
        boolean aktif = c.isEnabled()
                && !(c instanceof JTextComponent && !((JTextComponent) c).isEditable());

        g.setColor(fokus ? Theme.PRIMARY
                : aktif ? Theme.BORDER.darker() : Theme.BORDER);
        g.drawRect(x, y, w - 1, h - 1);

        if (fokus) {
            // garis dalam kedua -> kesan fokus tebal tanpa menggeser layout
            g.setColor(Theme.blend(Theme.PRIMARY, Theme.SURFACE, 0.55f));
            g.drawRect(x + 1, y + 1, w - 3, h - 3);
        }
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(4, 9, 4, 9);
    }

    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        insets.set(4, 9, 4, 9);
        return insets;
    }
}
