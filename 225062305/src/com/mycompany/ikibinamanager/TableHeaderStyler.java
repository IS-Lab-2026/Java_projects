package com.mycompany.ikibinamanager;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicTableHeaderUI;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumnModel;

public final class TableHeaderStyler {

    private TableHeaderStyler() {
    }

    public static void apply(JTable table, Color bgColor, Color fgColor, String... headers) {
        if (table == null) {
            return;
        }
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JTableHeader header = table.getTableHeader();
        if (header == null) {
            return;
        }

        header.setUI(new BasicTableHeaderUI());
        header.setReorderingAllowed(false);

        TableCellRenderer renderer = (tbl, value, isSelected, hasFocus, row, col) -> {
            String text = (headers != null && col >= 0 && col < headers.length)
                    ? headers[col]
                    : (value == null ? "" : value.toString());
            JLabel lbl = new JLabel(text);
            lbl.setOpaque(true);
            lbl.setBackground(bgColor);
            lbl.setForeground(fgColor);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
            lbl.setHorizontalAlignment(SwingConstants.LEFT);
            lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 1, bgColor.darker()),
                    BorderFactory.createEmptyBorder(6, 8, 6, 8)
            ));
            return lbl;
        };

        header.setDefaultRenderer(renderer);
        TableColumnModel colModel = table.getColumnModel();
        for (int i = 0; i < colModel.getColumnCount(); i++) {
            colModel.getColumn(i).setHeaderRenderer(renderer);
            if (headers != null && i < headers.length) {
                colModel.getColumn(i).setHeaderValue(headers[i]);
            }
        }
        header.setPreferredSize(new Dimension(header.getWidth(), 30));
        header.revalidate();
        header.repaint();
    }
}
