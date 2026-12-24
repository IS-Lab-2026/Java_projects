package com.mycompany.ikibinamanager;

import ikibina.Member;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class IkibinaFrame extends JFrame {

    private static final Color TOP_NAVY = new Color(0, 20, 38);
    private static final Color BLUE = new Color(21, 101, 192);
    private static final Color GREEN = new Color(15, 118, 110);
    private static final Color ORANGE = new Color(230, 126, 34);
    private static final Color RED = new Color(211, 47, 47);
    private static final Color DARK_SLATE = new Color(69, 90, 100);
    private static final Color SURFACE = new Color(241, 245, 249);
    private static final Color SUMMARY_BG = new Color(227, 242, 253);
    private static final Color SUMMARY_FG = new Color(13, 71, 161);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);

    private final JButton btnEnterDashboard = new JButton("Open Dashboard");
    private final JButton btnGoHome = new JButton("Home");
    private final JLabel lblHomeGroup = new JLabel("Group: Loading...");
    private final JLabel lblHomeRound = new JLabel("Active Round: -");
    private final JLabel lblHomeMembers = new JLabel("Members: 0");
    private final JLabel lblHomeContrib = new JLabel("Contribution: 0 RWF");

    private final DefaultTableModel membersModel = new DefaultTableModel(
            new Object[]{"Code", "Turn", "Name", "Phone"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final DefaultTableModel roundModel = new DefaultTableModel(
            new Object[]{"Code", "Turn", "Name", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable membersTable = new JTable(membersModel);
    private final JTable roundTable = new JTable(roundModel);

    private final JTextField txtGroup = new JTextField("", 14);
    private final JTextField txtContribution = new JTextField("", 8);
    private final JLabel lblActiveRound = new JLabel("1", SwingConstants.CENTER);

    private final DefaultComboBoxModel<Integer> viewRoundModel = new DefaultComboBoxModel<>();
    private final JComboBox<Integer> cmbViewRound = new JComboBox<>(viewRoundModel);

    private final JButton btnSaveGroup = new JButton("Save Group");
    private final JButton btnPrevRound = new JButton("Prev Round");
    private final JButton btnNextRound = new JButton("Next Round");

    private final JButton btnAddMember = new JButton("Add Member");
    private final JButton btnDeleteMember = new JButton("Delete Member");
    private final JComboBox<String> cmbPaymentMember = new JComboBox<>();
    private final JButton btnRecordPayment = new JButton("Record Payment");
    private final JButton btnDeletePayment = new JButton("Delete Payment");

    private final JComboBox<String> cmbPayoutRecipient = new JComboBox<>();
    private final JButton btnRecordPayout = new JButton("Record Payout");
    private final JButton btnPayoutHistory = new JButton("Payout History");
    private final JButton btnResetCycle = new JButton("Reset Cycle");

    private final JLabel lblSummary = new JLabel(
            "Members: 0  |  Round 1 Total: 0 RWF  |  Next Payout: -  |  Cycle Payouts: 0/0"
    );

    private TitledBorder roundBorder;

    public IkibinaFrame() {
        setTitle("Ikibina Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 720);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        syncViewRoundOptions(12);

        configureTable(membersTable, BLUE, "Code", "Turn", "Name", "Phone");
        configureTable(roundTable, GREEN, "Code", "Turn", "Name", "Status");

        JPanel dashboardPanel = new JPanel(new BorderLayout(0, 6));
        dashboardPanel.add(buildTopBar(), BorderLayout.NORTH);
        dashboardPanel.add(buildCenterPanel(), BorderLayout.CENTER);
        dashboardPanel.add(buildBottomPanel(), BorderLayout.SOUTH);

        cardPanel.add(buildHomePanel(), "HOME");
        cardPanel.add(dashboardPanel, "DASHBOARD");
        add(cardPanel, BorderLayout.CENTER);

        btnEnterDashboard.addActionListener(e -> showDashboard());
        btnGoHome.addActionListener(e -> showHome());
    }

    private JPanel buildHomePanel() {
        JPanel home = new JPanel(new BorderLayout());
        home.setBackground(SURFACE);

        JPanel hero = new JPanel(new BorderLayout());
        hero.setBackground(TOP_NAVY);
        hero.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));

        JPanel heroText = new JPanel();
        heroText.setLayout(new BoxLayout(heroText, BoxLayout.Y_AXIS));
        heroText.setOpaque(false);

        JLabel tag = new JLabel("MURAKAZA NEZA");
        tag.setFont(new Font("Tahoma", Font.BOLD, 12));
        tag.setForeground(new Color(125, 211, 252));

        JLabel title = new JLabel("Group Savings & Payout Workspace");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);

       
        heroText.add(tag);
        heroText.add(Box.createVerticalStrut(6));
        heroText.add(title);
        heroText.add(Box.createVerticalStrut(6));
        
        hero.add(heroText, BorderLayout.WEST);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(28, 36, 36, 36));

        JPanel statsGrid = new JPanel(new GridLayout(2, 2, 16, 16));
        statsGrid.setOpaque(false);
        statsGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));

        statsGrid.add(statCard(lblHomeGroup, BLUE));
        statsGrid.add(statCard(lblHomeRound, GREEN));
        statsGrid.add(statCard(lblHomeMembers, DARK_SLATE));
        statsGrid.add(statCard(lblHomeContrib, ORANGE));

        styleButton(btnEnterDashboard, BLUE);
        btnEnterDashboard.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnEnterDashboard.setPreferredSize(new Dimension(220, 44));

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 20));
        actionRow.setOpaque(false);
        actionRow.add(btnEnterDashboard);

        body.add(statsGrid);
        body.add(actionRow);

        home.add(hero, BorderLayout.NORTH);
        home.add(body, BorderLayout.CENTER);
        return home;
    }

    private JPanel statCard(JLabel label, Color accent) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, accent),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));
        label.setFont(new Font("SansSerif", Font.BOLD, 16));
        label.setForeground(TOP_NAVY);
        card.add(label, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildTopBar() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        top.setBackground(TOP_NAVY);

        styleButton(btnGoHome, DARK_SLATE);
        top.add(btnGoHome);

        top.add(whiteLabel("Group:"));
        top.add(txtGroup);

        top.add(whiteLabel("Contribution:"));
        top.add(txtContribution);

        styleButton(btnSaveGroup, BLUE);
        top.add(btnSaveGroup);

        top.add(whiteLabel("Active Round:"));
        lblActiveRound.setOpaque(true);
        lblActiveRound.setBackground(GREEN);
        lblActiveRound.setForeground(Color.WHITE);
        lblActiveRound.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblActiveRound.setPreferredSize(new Dimension(38, 30));
        top.add(lblActiveRound);

        styleButton(btnPrevRound, DARK_SLATE);
        top.add(btnPrevRound);

        styleButton(btnNextRound, ORANGE);
        top.add(btnNextRound);

        top.add(whiteLabel("View Round:"));
        cmbViewRound.setPreferredSize(new Dimension(68, 30));
        top.add(cmbViewRound);

        return top;
    }

    private JPanel buildCenterPanel() {
        JPanel center = new JPanel(new GridLayout(1, 2, 8, 0));
        center.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

        JScrollPane leftScroll = new JScrollPane(membersTable);
        leftScroll.setColumnHeaderView(membersTable.getTableHeader());
        leftScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BLUE, 1),
                "1. Registered Members",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 13), BLUE
        ));

        roundBorder = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(GREEN, 1),
                "2. Round 1 (Paid Members Only)",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 13), GREEN
        );
        JScrollPane rightScroll = new JScrollPane(roundTable);
        rightScroll.setColumnHeaderView(roundTable.getTableHeader());
        rightScroll.setBorder(roundBorder);

        center.add(leftScroll);
        center.add(rightScroll);
        return center;
    }

    private JPanel buildBottomPanel() {
        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBorder(BorderFactory.createEmptyBorder(4, 8, 6, 8));

        JPanel controlsBox = new JPanel();
        controlsBox.setLayout(new BoxLayout(controlsBox, BoxLayout.Y_AXIS));
        controlsBox.setBorder(BorderFactory.createLineBorder(new Color(210, 215, 220)));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        styleButton(btnAddMember, GREEN);
        styleButton(btnDeleteMember, RED);
        styleButton(btnRecordPayment, BLUE);
        styleButton(btnDeletePayment, RED);
        cmbPaymentMember.setPreferredSize(new Dimension(240, 32));

        row1.add(btnAddMember);
        row1.add(btnDeleteMember);
        row1.add(boldLabel("Payment:"));
        row1.add(cmbPaymentMember);
        row1.add(btnRecordPayment);
        row1.add(btnDeletePayment);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        styleButton(btnRecordPayout, ORANGE);
        styleButton(btnPayoutHistory, BLUE);
        styleButton(btnResetCycle, DARK_SLATE);
        cmbPayoutRecipient.setPreferredSize(new Dimension(240, 32));

        row2.add(boldLabel("Payout Recipient:"));
        row2.add(cmbPayoutRecipient);
        row2.add(btnRecordPayout);
        row2.add(btnPayoutHistory);
        row2.add(btnResetCycle);

        controlsBox.add(row1);
        controlsBox.add(row2);

        lblSummary.setOpaque(true);
        lblSummary.setBackground(SUMMARY_BG);
        lblSummary.setForeground(SUMMARY_FG);
        lblSummary.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblSummary.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(144, 202, 249)),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)
        ));
        lblSummary.setAlignmentX(Component.LEFT_ALIGNMENT);
        controlsBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblSummary.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        bottom.add(controlsBox);
        bottom.add(Box.createVerticalStrut(6));
        bottom.add(lblSummary);
        return bottom;
    }

    private void configureTable(JTable table, Color headerColor, String... headers) {
        table.setRowHeight(28);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setGridColor(new Color(220, 224, 228));
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(247, 249, 252));
                    c.setForeground(Color.BLACK);
                }
                setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, cellRenderer);

        JTableHeader header = table.getTableHeader();
        if (header != null) {
            header.setVisible(true);
            header.setPreferredSize(new Dimension(header.getWidth(), 32));
        }
        TableHeaderStyler.apply(table, headerColor, Color.WHITE, headers);
    }

    private JLabel whiteLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        return lbl;
    }

    private JLabel boldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        return lbl;
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
    }

    public void showHome() { cardLayout.show(cardPanel, "HOME"); }
    public void showDashboard() { cardLayout.show(cardPanel, "DASHBOARD"); }

    public void setHomeSummary(String groupName, double contribution, int activeRound, int memberCount) {
        String name = (groupName == null || groupName.isBlank()) ? "Unnamed Group" : groupName;
        lblHomeGroup.setText("Group: " + name);
        lblHomeRound.setText("Active Round: " + activeRound);
        lblHomeMembers.setText("Members: " + memberCount);
        lblHomeContrib.setText("Contribution: " + (long) contribution + " RWF");
    }

    public void syncViewRoundOptions(int maxRound) {
        int targetMax = Math.max(12, maxRound + 2);
        Integer current = (Integer) cmbViewRound.getSelectedItem();
        viewRoundModel.removeAllElements();
        for (int r = 1; r <= targetMax; r++) {
            viewRoundModel.addElement(r);
        }
        if (current != null && current <= targetMax) {
            cmbViewRound.setSelectedItem(current);
        }
    }

    public void setMembers(List<Member> members) {
        membersModel.setRowCount(0);
        cmbPaymentMember.removeAllItems();
        cmbPayoutRecipient.removeAllItems();

        for (Member m : members) {
            membersModel.addRow(new Object[]{m.getCode(), m.getTurn(), m.getName(), m.getPhone()});
            String item = m.getCode() + " - " + m.getName() + " (#" + m.getTurn() + ")";
            cmbPaymentMember.addItem(item);
            cmbPayoutRecipient.addItem(item);
        }
        TableHeaderStyler.apply(membersTable, BLUE, Color.WHITE, "Code", "Turn", "Name", "Phone");
        if (membersTable.getTableHeader() != null) {
            membersTable.getTableHeader().setVisible(true);
        }
    }

    public void setRoundRows(List<Object[]> rows, int roundNo) {
        roundModel.setRowCount(0);
        for (Object[] r : rows) {
            roundModel.addRow(r);
        }
        if (roundBorder != null) {
            roundBorder.setTitle("2. Round " + roundNo + " (Paid Members Only)");
            repaint();
        }
        TableHeaderStyler.apply(roundTable, GREEN, Color.WHITE, "Code", "Turn", "Name", "Status");
        if (roundTable.getTableHeader() != null) {
            roundTable.getTableHeader().setVisible(true);
        }
    }

    public void setGroupInfo(String groupName, double contribution, int activeRound) {
        txtGroup.setText(groupName == null ? "" : groupName);
        txtContribution.setText(String.valueOf((long) contribution));
        lblActiveRound.setText(String.valueOf(activeRound));
    }

    public void setSummary(int membersCount, int roundNo, double roundTotal, String nextPayout, int payoutsDone, int totalMembers) {
        lblSummary.setText(
                "Members: " + membersCount
                        + "  |  Round " + roundNo + " Total: " + (long) roundTotal + " RWF"
                        + "  |  Next Payout: " + nextPayout
                        + "  |  Cycle Payouts: " + payoutsDone + "/" + totalMembers
        );
    }

    public String getGroupNameInput() { return txtGroup.getText().trim(); }
    public String getContributionInput() { return txtContribution.getText().trim(); }
    public int getActiveRoundValue() { return Integer.parseInt(lblActiveRound.getText().trim()); }
    public int getSelectedViewRound() {
        Integer v = (Integer) cmbViewRound.getSelectedItem();
        return v == null ? 1 : v;
    }
    public void setSelectedViewRound(int roundNo) {
        if (roundNo > viewRoundModel.getSize()) {
            syncViewRoundOptions(roundNo);
        }
        cmbViewRound.setSelectedItem(roundNo);
    }

    public String getSelectedPaymentMemberCode() {
        Object item = cmbPaymentMember.getSelectedItem();
        if (item == null) return null;
        return item.toString().split(" - ")[0].trim();
    }

    public String getSelectedPayoutRecipientCode() {
        Object item = cmbPayoutRecipient.getSelectedItem();
        if (item == null) return null;
        return item.toString().split(" - ")[0].trim();
    }

    public String getSelectedMemberCode() {
        int row = membersTable.getSelectedRow();
        return row == -1 ? null : membersModel.getValueAt(row, 0).toString();
    }

    public JButton getBtnSaveGroup() { return btnSaveGroup; }
    public JButton getBtnPrevRound() { return btnPrevRound; }
    public JButton getBtnNextRound() { return btnNextRound; }
    public JComboBox<Integer> getCmbViewRound() { return cmbViewRound; }

    public JButton getBtnAddMember() { return btnAddMember; }
    public JButton getBtnDeleteMember() { return btnDeleteMember; }
    public JButton getBtnRecordPayment() { return btnRecordPayment; }
    public JButton getBtnDeletePayment() { return btnDeletePayment; }

    public JButton getBtnRecordPayout() { return btnRecordPayout; }
    public JButton getBtnPayoutHistory() { return btnPayoutHistory; }
    public JButton getBtnResetCycle() { return btnResetCycle; }

    public void showInfo(String msg) { JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE); }
    public void showError(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
    public boolean confirm(String msg) {
        return JOptionPane.showConfirmDialog(this, msg, "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
