package util;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.UIResource;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;

/** Combo box datar: panah chevron, border seragam dengan input teks. */
public class ModernComboBoxUI extends BasicComboBoxUI {

    public static ComponentUI createUI(JComponent c) {
        return new ModernComboBoxUI();
    }

    @Override
    protected void installDefaults() {
        super.installDefaults();
        if (comboBox.getBorder() == null || comboBox.getBorder() instanceof UIResource) {
            comboBox.setBorder(new javax.swing.plaf.BorderUIResource(new FieldBorder() {
                @Override
                public java.awt.Insets getBorderInsets(Component c) {
                    return new java.awt.Insets(1, 6, 1, 1);
                }

                @Override
                public java.awt.Insets getBorderInsets(Component c, java.awt.Insets i) {
                    i.set(1, 6, 1, 1);
                    return i;
                }
            }));
        }
        comboBox.setOpaque(true);
        comboBox.setBackground(Theme.SURFACE);
    }

    @Override
    protected JButton createArrowButton() {
        return new Panah();
    }

    @Override
    protected ComboPopup createPopup() {
        return new BasicComboPopup(comboBox) {
            @Override
            protected void configurePopup() {
                super.configurePopup();
                setBorder(BorderFactory.createLineBorder(Theme.BORDER));
            }
        };
    }

    @Override
    public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
        g.setColor(comboBox.isEnabled() ? Theme.SURFACE : Theme.DISABLED_BG);
        g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
        ListCellRenderer renderer = comboBox.getRenderer();
        // selalu tanpa warna "terpilih" agar teks tidak berubah saat fokus
        Component c = renderer.getListCellRendererComponent(
                listBox, comboBox.getSelectedItem(), -1, false, false);
        c.setFont(comboBox.getFont());
        c.setForeground(comboBox.isEnabled() ? Theme.TEXT : Theme.DISABLED_TEXT);
        c.setBackground(comboBox.isEnabled() ? Theme.SURFACE : Theme.DISABLED_BG);
        currentValuePane.paintComponent(g, c, comboBox,
                bounds.x, bounds.y, bounds.width, bounds.height,
                c instanceof JPanel);
    }

    /** Tombol panah: chevron kecil yang berubah warna halus saat hover. */
    private static final class Panah extends JButton implements UIResource {

        private final Anim anim = new Anim(this, 140);

        Panah() {
            setBorder(null);
            setContentAreaFilled(false);
            setFocusable(false);
            setOpaque(false);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    anim.to(true);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    anim.to(false);
                }
            });
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(26, 24);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,
                    RenderingHints.VALUE_STROKE_PURE);
            Color c = isEnabled()
                    ? Theme.blend(Theme.MUTED, Theme.PRIMARY, anim.value())
                    : Theme.DISABLED_TEXT;
            g2.setColor(c);
            g2.setStroke(new java.awt.BasicStroke(1.7f,
                    java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
            int cx = getWidth() / 2;
            int cy = getHeight() / 2;
            g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
            g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
            g2.dispose();
        }
    }
}
