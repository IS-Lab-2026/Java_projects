package edu.unibank.view;

import edu.unibank.controller.AppContext;
import edu.unibank.model.Student;
import edu.unibank.model.Transaction;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * Screen 4: Clear Activity Ledger (JFrame).
 * Displays every deposit, peer transfer, and loan event in plain language.
 */
public class LedgerFrame extends JFrame {

    private final AppContext context;
    private final Student currentStudent;

    private final JComboBox<String> filterCombo = new JComboBox<>(new String[]{
            "All Activity",
            "Deposits",
            "Peer Transfers",
            "Micro-Loans"
    });
    private final JButton backButton = UIStyle.secondaryButton("Back to Dashboard");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Ref #", "Date & Time", "Category", "Plain-Language Description", "Amount"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable ledgerTable = new JTable(tableModel);

    public LedgerFrame(AppContext context, Student student) {
        super("UniBank — Clear Activity Ledger");
        this.context = context;
        this.currentStudent = student;
        initUI();
        loadLedger();
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIStyle.BG_LIGHT);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIStyle.NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        JLabel title = new JLabel("Clear Activity Ledger — " + currentStudent.getName());
        title.setFont(UIStyle.TITLE_FONT);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        header.add(backButton, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        // Body Card
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UIStyle.BG_LIGHT);
        wrapper.setBorder(BorderFactory.createEmptyBorder(18, 24, 24, 24));

        JPanel card = UIStyle.cardPanel();
        card.setLayout(new BorderLayout(0, 12));

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        JLabel subtitle = new JLabel("Every deposit, peer transfer, and study loan in plain language");
        subtitle.setFont(UIStyle.SUBTITLE_FONT);
        subtitle.setForeground(UIStyle.NAVY);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterPanel.setOpaque(false);
        filterPanel.add(new JLabel("Filter:"));
        filterCombo.setFont(UIStyle.BODY_FONT);
        filterPanel.add(filterCombo);

        toolbar.add(subtitle, BorderLayout.WEST);
        toolbar.add(filterPanel, BorderLayout.EAST);
        card.add(toolbar, BorderLayout.NORTH);

        ledgerTable.setFont(UIStyle.BODY_FONT);
        ledgerTable.setRowHeight(32);
        ledgerTable.getTableHeader().setFont(UIStyle.BOLD_FONT);
        ledgerTable.getColumnModel().getColumn(0).setPreferredWidth(65);
        ledgerTable.getColumnModel().getColumn(1).setPreferredWidth(155);
        ledgerTable.getColumnModel().getColumn(2).setPreferredWidth(185);
        ledgerTable.getColumnModel().getColumn(3).setPreferredWidth(390);
        ledgerTable.getColumnModel().getColumn(4).setPreferredWidth(120);

        // Right-align Amount column with green/red color cue
        DefaultTableCellRenderer amountRenderer = new DefaultTableCellRenderer() {
            @Override
            public void setValue(Object value) {
                String text = value == null ? "" : value.toString();
                setText(text);
                if (text.startsWith("+")) {
                    setForeground(UIStyle.TEAL);
                } else if (text.startsWith("-")) {
                    setForeground(UIStyle.DANGER);
                } else {
                    setForeground(UIStyle.TEXT_DARK);
                }
            }
        };
        amountRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        ledgerTable.getColumnModel().getColumn(4).setCellRenderer(amountRenderer);

        card.add(new JScrollPane(ledgerTable), BorderLayout.CENTER);
        wrapper.add(card, BorderLayout.CENTER);
        root.add(wrapper, BorderLayout.CENTER);
        setContentPane(root);
        setMinimumSize(new Dimension(880, 580));
        setSize(1020, 680);
        setLocationRelativeTo(null);

        filterCombo.addActionListener(e -> loadLedger());
        backButton.addActionListener(e -> {
            new DashboardFrame(context, currentStudent).setVisible(true);
            dispose();
        });
    }

    private String selectedCategoryCode() {
        return switch (filterCombo.getSelectedIndex()) {
            case 1 -> "DEPOSIT";
            case 2 -> "TRANSFER";
            case 3 -> "LOAN";
            default -> "ALL";
        };
    }

    private void loadLedger() {
        String filter = selectedCategoryCode();
        new SwingWorker<List<Transaction>, Void>() {
            @Override
            protected List<Transaction> doInBackground() throws Exception {
                return context.getLedgerController().getTransactions(currentStudent.getStudentId(), filter);
            }

            @Override
            protected void done() {
                try {
                    List<Transaction> rows = get();
                    tableModel.setRowCount(0);
                    for (Transaction tx : rows) {
                        BigDecimal amt = tx.getAmount();
                        String formattedAmt = amt.compareTo(BigDecimal.ZERO) >= 0
                                ? "+" + UIStyle.formatCurrency(amt)
                                : "-" + UIStyle.formatCurrency(amt.abs());
                        tableModel.addRow(new Object[]{
                                tx.getRecordId(),
                                tx.getTimestamp(),
                                tx.getReadableCategory(),
                                tx.getDescription(),
                                formattedAmt
                        });
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    JOptionPane.showMessageDialog(
                            LedgerFrame.this,
                            "Unable to load activity ledger: " + ex.getCause().getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }
}
