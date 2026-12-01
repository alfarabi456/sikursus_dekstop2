package util;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicTableUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/** Tabel bersih: header navy, baris selang-seling, hanya garis horizontal. */
public class ModernTableUI extends BasicTableUI {

    public static ComponentUI createUI(JComponent c) {
        return new ModernTableUI();
    }

    @Override
    public void installUI(JComponent c) {
        super.installUI(c);
        JTable t = (JTable) c;

        t.setShowHorizontalLines(true);
        t.setShowVerticalLines(false);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setGridColor(Theme.BORDER);
        t.setFillsViewportHeight(true);
        if (t.getRowHeight() <= 16 + 2) {
            t.setRowHeight(28);
        }

        // hanya pasang bila belum diganti pengembang
        if (t.getDefaultRenderer(Object.class) instanceof DefaultTableCellRenderer) {
            t.setDefaultRenderer(Object.class, new Baris(false));
        }
        if (t.getDefaultRenderer(Number.class) instanceof DefaultTableCellRenderer) {
            t.setDefaultRenderer(Number.class, new Baris(true));
        }

        JTableHeader h = t.getTableHeader();
        if (h != null) {
            h.setDefaultRenderer(new Header());
            h.setPreferredSize(new Dimension(h.getPreferredSize().width, 34));
            h.setReorderingAllowed(false);
            h.setBackground(Theme.NAVY);
        }
    }

    private static class Baris extends DefaultTableCellRenderer.UIResource {

        private final boolean angka;

        Baris(boolean angka) {
            this.angka = angka;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, false,
                    row, column);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            setHorizontalAlignment(angka ? SwingConstants.RIGHT : SwingConstants.LEFT);
            if (isSelected) {
                setBackground(Theme.SELECTION);
                setForeground(Theme.TEXT);
            } else {
                setBackground(row % 2 == 0 ? Theme.SURFACE : Theme.STRIPE);
                setForeground(Theme.TEXT);
            }
            return this;
        }
    }

    private static class Header extends DefaultTableCellRenderer.UIResource {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false,
                    row, column);
            setBackground(Theme.NAVY);
            setForeground(Theme.TEXT_ON_DARK);
            setFont(Theme.font(Font.BOLD, 12));
            setOpaque(true);
            setHorizontalAlignment(JLabel.LEFT);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            return this;
        }
    }
}
