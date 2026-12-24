package campusfix;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

final class TicketTable {
    private final JTable view;
    private final Model model;

    TicketTable(JTable view, boolean admin) {
        this.view = view;
        model = new Model(admin);
        view.setModel(model);
        view.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        view.setAutoCreateRowSorter(true);
        view.getTableHeader().setReorderingAllowed(false);
        view.getTableHeader().setPreferredSize(new Dimension(0, 31));
        view.getColumnModel().getColumn(1).setPreferredWidth(200);
        view.getColumnModel().getColumn(5).setCellRenderer(new StatusRenderer());
    }

    FaultTicket selected() {
        int row = view.getSelectedRow();
        if (row < 0 || row >= view.getRowCount()) {
            return null;
        }
        int modelRow = view.convertRowIndexToModel(row);
        return modelRow < model.rows.size() ? model.rows.get(modelRow) : null;
    }

    void show(List<FaultTicket> tickets) {
        FaultTicket selected = selected();
        view.clearSelection();
        model.rows = tickets;
        model.fireTableDataChanged();
        if (selected != null) {
            for (int index = 0; index < tickets.size(); index++) {
                if (tickets.get(index).id().equals(selected.id())) {
                    int row = view.convertRowIndexToView(index);
                    view.setRowSelectionInterval(row, row);
                    break;
                }
            }
        }
    }

    static String technician(FaultTicket ticket) {
        return ticket.technician().isEmpty() ? "Unassigned" : ticket.technician();
    }

    private static final class StatusRenderer extends DefaultTableCellRenderer {
        StatusRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focus, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, focus, row, column);
            Color color = switch ((TicketStatus) value) {
                case OPEN -> new Color(0x8A4404);
                case IN_PROGRESS -> new Color(0x0A52B0);
                case RESOLVED -> new Color(0x0D6835);
            };
            setForeground(selected ? table.getSelectionForeground() : color);
            setFont(table.getFont().deriveFont(Font.BOLD));
            return this;
        }
    }

    private static final class Model extends AbstractTableModel {
        private final boolean admin;
        private final String[] columns;
        private List<FaultTicket> rows = List.of();

        Model(boolean admin) {
            this.admin = admin;
            columns = new String[]{"Ticket ID", "Building / Room", "Category", "Urgency",
                admin ? "Technician" : "Reported At", "Status"};
        }

        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return columns.length; }
        @Override public String getColumnName(int column) { return columns[column]; }
        @Override public Class<?> getColumnClass(int column) {
            return column == 5 ? TicketStatus.class : String.class;
        }

        @Override
        public Object getValueAt(int row, int column) {
            FaultTicket ticket = rows.get(row);
            return switch (column) {
                case 0 -> ticket.id();
                case 1 -> ticket.location();
                case 2 -> ticket.category();
                case 3 -> ticket.urgency();
                case 4 -> admin ? technician(ticket) : CampusFixFrame.formatDate(ticket.reportedAt());
                case 5 -> ticket.status();
                default -> throw new IndexOutOfBoundsException(column);
            };
        }
    }
}
