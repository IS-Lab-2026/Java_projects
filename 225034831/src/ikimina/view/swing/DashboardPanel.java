package ikimina.view.swing;

import ikimina.controller.Controllers;
import ikimina.controller.DashboardData;
import ikimina.i18n.I18n;

import javax.swing.*;
import java.awt.*;
import ikimina.model.Contribution;
import ikimina.model.Loan;
import ikimina.model.Repayment;

import javax.swing.table.DefaultTableModel;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** VIEW: headline numbers and three charts. Data comes from {@link ikimina.controller.DashboardController}. */
public class DashboardPanel extends JPanel {
    private final Controllers c;
    private final JLabel[] values = new JLabel[6];
    private final String[] keys = {"dash.members", "dash.totalContrib", "dash.cash", "dash.outstanding", "dash.overdue", "dash.unpaidFines"};
    private final BarChart contributions = new BarChart();
    private final BarChart loans = new BarChart();
    private final BarChart savers = new BarChart();
    private DashboardData last;
    private final JPanel[] tileBoxes = new JPanel[6];
    private static final Color[] TILE = {new Color(0xDC, 0xEB, 0xFB), new Color(0xDF, 0xF4, 0xE7), new Color(0xDF, 0xF4, 0xE7), new Color(0xFF, 0xF0, 0xD6), new Color(0xFB, 0xDF, 0xDF), new Color(0xFB, 0xDF, 0xDF)};

    public DashboardPanel(Controllers controllers) {
        super(new BorderLayout(10, 10));
        this.c = controllers;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel tiles = new JPanel(new GridLayout(2, 3, 10, 10));
        for (int i = 0; i < 6; i++) {
            JPanel tile = new JPanel(new BorderLayout());
            tile.setBackground(TILE[i]);
            tileBoxes[i] = tile;
            tile.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(0xCC, 0xD2, 0xDC)),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)));
            JLabel caption = new JLabel(I18n.t(keys[i]));
            caption.setForeground(new Color(0x5B, 0x66, 0x78));
            values[i] = new JLabel("0");
            values[i].setFont(values[i].getFont().deriveFont(Font.BOLD, 20f));
            tile.add(caption, BorderLayout.NORTH);
            tile.add(values[i], BorderLayout.CENTER);
            tiles.add(tile);
        }
        contributions.setOnBarClick((s, i) -> showContributions(last.months.get(i)));
        loans.setOnBarClick((s, i) -> { if (s == 0) showIssued(last.months.get(i)); else showRepaid(last.months.get(i)); });
        savers.setOnBarClick((s, i) -> showSaver(last.saverNames.get(i)));
        JPanel charts = new JPanel(new GridLayout(1, 3, 10, 10));
        charts.add(contributions);
        charts.add(loans);
        charts.add(savers);

        add(tiles, BorderLayout.NORTH);
        add(charts, BorderLayout.CENTER);
        JLabel hint = new JLabel(I18n.t("detail.hint"));
        hint.setForeground(new Color(0x5B, 0x66, 0x78));
        add(hint, BorderLayout.SOUTH);
    }

    private static String money(double d) { return String.format("%,.0f", d); }

    public void refresh() {
        DashboardData d = c.dashboard.data();
        last = d;
        values[0].setText(String.valueOf(d.activeMembers));
        values[1].setText(money(d.totalContributions));
        values[2].setText(money(d.cashAvailable));
        values[3].setText(money(d.outstandingLoans));
        values[4].setText(String.valueOf(d.overdueLoans));
        values[5].setText(money(d.unpaidFines));
        Color red = new Color(0xB0, 0x30, 0x30), green = new Color(0x1B, 0x7A, 0x43);
        values[2].setForeground(d.cashAvailable < 1 ? red : green);
        values[4].setForeground(d.overdueLoans > 0 ? red : green);
        values[5].setForeground(d.unpaidFines > 0 ? red : green);
        tileBoxes[4].setBackground(d.overdueLoans > 0 ? new Color(0xFB, 0xDF, 0xDF) : new Color(0xDF, 0xF4, 0xE7));
        tileBoxes[5].setBackground(d.unpaidFines > 0 ? new Color(0xFB, 0xDF, 0xDF) : new Color(0xDF, 0xF4, 0xE7));

        List<String> monthLabels = new ArrayList<>();
        for (YearMonth m : d.months) monthLabels.add(I18n.month(m.getMonthValue()) + " " + String.format("%02d", m.getYear() % 100));
        String none = I18n.t("dash.nodata");

        contributions.setData(I18n.t("dash.chart.contrib"), monthLabels, Arrays.asList(I18n.t("tab.contributions")),
                Arrays.asList(d.contributionsPerMonth), none);
        loans.setData(I18n.t("dash.chart.loans"), monthLabels,
                Arrays.asList(I18n.t("dash.series.issued"), I18n.t("dash.series.repaid")),
                Arrays.asList(d.loansIssuedPerMonth, d.repaymentsPerMonth), none);
        savers.setData(I18n.t("dash.chart.savers"), d.saverNames, Arrays.asList(I18n.t("tab.contributions")),
                Arrays.asList(d.saverTotals), none);
    }

    // ---------- drill-down: click a bar to see the transactions behind it ----------

    private String monthName(YearMonth m) { return I18n.month(m.getMonthValue()) + " " + m.getYear(); }

    private void showContributions(YearMonth month) {
        DefaultTableModel tm = new DefaultTableModel(new Object[]{I18n.t("f.date"), I18n.t("f.member"), I18n.t("f.amount")}, 0);
        double total = 0;
        for (Contribution x : c.contributions.list())
            if (YearMonth.from(x.date).equals(month)) { tm.addRow(new Object[]{x.date, c.members.nameOf(x.memberId), money(x.amount)}); total += x.amount; }
        popup(I18n.t("detail.contrib", monthName(month)), tm, total);
    }

    private void showIssued(YearMonth month) {
        DefaultTableModel tm = new DefaultTableModel(new Object[]{I18n.t("f.date"), I18n.t("f.member"), I18n.t("f.principal")}, 0);
        double total = 0;
        for (Loan l : c.loans.list())
            if (YearMonth.from(l.issued).equals(month)) { tm.addRow(new Object[]{l.issued, c.members.nameOf(l.memberId), money(l.principal)}); total += l.principal; }
        popup(I18n.t("detail.issued", monthName(month)), tm, total);
    }

    private void showRepaid(YearMonth month) {
        DefaultTableModel tm = new DefaultTableModel(new Object[]{I18n.t("f.date"), I18n.t("f.member"), I18n.t("f.amount")}, 0);
        double total = 0;
        for (Repayment r : c.loans.repaymentsIn(month)) {
            String who = "?";
            for (Loan l : c.loans.list()) if (l.id == r.loanId) who = c.members.nameOf(l.memberId);
            tm.addRow(new Object[]{r.date, who, money(r.amount)});
            total += r.amount;
        }
        popup(I18n.t("detail.repaid", monthName(month)), tm, total);
    }

    private void showSaver(String name) {
        DefaultTableModel tm = new DefaultTableModel(new Object[]{I18n.t("f.date"), I18n.t("f.member"), I18n.t("f.amount")}, 0);
        double total = 0;
        for (Contribution x : c.contributions.list())
            if (c.members.nameOf(x.memberId).equals(name)) { tm.addRow(new Object[]{x.date, name, money(x.amount)}); total += x.amount; }
        popup(I18n.t("detail.saver", name), tm, total);
    }

    private void popup(String title, DefaultTableModel tm, double total) {
        JTable t = new JTable(tm) { @Override public boolean isCellEditable(int r, int col) { return false; } };
        t.setAutoCreateRowSorter(true);
        JPanel p = new JPanel(new BorderLayout(0, 8));
        JScrollPane sp = new JScrollPane(t);
        sp.setPreferredSize(new Dimension(460, 240));
        p.add(tm.getRowCount() == 0 ? new JLabel(I18n.t("detail.empty")) : sp, BorderLayout.CENTER);
        JLabel tot = new JLabel(I18n.t("detail.total", money(total)));
        tot.setFont(tot.getFont().deriveFont(Font.BOLD));
        tot.setForeground(new Color(0x1B, 0x7A, 0x43));
        p.add(tot, BorderLayout.SOUTH);
        JOptionPane.showMessageDialog(this, p, title, JOptionPane.PLAIN_MESSAGE);
    }
}
