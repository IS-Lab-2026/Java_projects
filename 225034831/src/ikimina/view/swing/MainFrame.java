package ikimina.view.swing;

import ikimina.controller.Controllers;
import ikimina.i18n.I18n;
import ikimina.i18n.Lang;
import ikimina.model.*;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.regex.Pattern;
import ikimina.controller.LoanStatus;

/**
 * VIEW: main window. It shows data returned by the controllers and passes what the user
 * typed or clicked back to them. It contains no business rules and never touches the model's
 * logic directly. All text comes from {@link I18n}, so the window can be shown in English or Kinyarwanda.
 */
public class MainFrame {

    private final Controllers c;
    private final Runnable onLogout;
    private final Runnable onLanguageChange;
    private final Member user;
    private final JFrame frame = new JFrame();
    private final List<Runnable> refreshers = new ArrayList<>();
    private final JTabbedPane tabs = new JTabbedPane();
    private int loansTabIndex = -1;

    public MainFrame(Controllers controllers, Runnable onLogout, Runnable onLanguageChange) {
        this.c = controllers;
        this.onLogout = onLogout;
        this.onLanguageChange = onLanguageChange;
        this.user = controllers.auth.current();
    }

    public void show() {
        frame.setTitle(I18n.t("frame.title", user.name, I18n.role(user.role)) + "  [" + ikimina.db.Storage.status() + "]");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        if (user.role == Role.MEMBER) {
            tabs.addTab(I18n.t("tab.myStatement"), ownStatementPanel());
        } else {
            tabs.addTab(I18n.t("tab.dashboard"), dashboardPanel());
            if (c.auth.isAdmin()) tabs.addTab(I18n.t("tab.members"), membersPanel());
            tabs.addTab(I18n.t("tab.contributions"), contributionsPanel());
            loansTabIndex = tabs.getTabCount();
            tabs.addTab(I18n.t("tab.loans"), loansPanel());
            tabs.addTab(I18n.t("tab.fines"), finesPanel());
            tabs.addTab(I18n.t("tab.reports"), reportsPanel());
        }

        JComboBox<Lang> langBox = new JComboBox<>(Lang.values());
        langBox.setSelectedItem(I18n.lang());
        langBox.addActionListener(e -> {
            I18n.set((Lang) langBox.getSelectedItem());
            frame.dispose();
            onLanguageChange.run();
        });
        JButton logout = new JButton(I18n.t("btn.logout"));
        logout.addActionListener(e -> {
            c.auth.logout();
            frame.dispose();
            onLogout.run();
        });
        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        top.add(new JLabel(I18n.t("lang.label")));
        top.add(langBox);
        top.add(logout);

        frame.setLayout(new BorderLayout());
        JPanel north = new JPanel(new BorderLayout());
        north.add(top, BorderLayout.NORTH);
        if (user.role != Role.MEMBER) north.add(alertBanner(), BorderLayout.SOUTH);
        frame.add(north, BorderLayout.NORTH);
        frame.add(tabs, BorderLayout.CENTER);
        frame.setSize(1000, 640);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        refreshAll();
    }

    // ---------- helpers ----------

    private void refreshAll() { refreshers.forEach(Runnable::run); }

    private void error(String m) { JOptionPane.showMessageDialog(frame, m, I18n.t("dlg.error"), JOptionPane.ERROR_MESSAGE); }

    private void info(String m) { JOptionPane.showMessageDialog(frame, m, I18n.t("dlg.done"), JOptionPane.INFORMATION_MESSAGE); }

    /** Runs a controller action; shows any validation or permission message (translated) to the user. */
    private void attempt(Runnable action) {
        try {
            action.run();
            refreshAll();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            error(I18n.error(ex.getMessage()));
        }
    }

    private static DefaultTableModel model(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int col) { return false; }
        };
    }

    private static String money(double d) { return String.format("%,.0f", d); }

    private static String t(String key) { return I18n.t(key); }

    private JComboBox<Member> memberCombo() {
        JComboBox<Member> box = new JComboBox<>();
        refreshers.add(() -> {
            Object sel = box.getSelectedItem();
            box.removeAllItems();
            for (Member m : c.members.active()) box.addItem(m);
            if (sel != null) box.setSelectedItem(sel);
        });
        return box;
    }

    private static JPanel row(Component... comps) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (Component x : comps) p.add(x);
        return p;
    }

    private static DocumentListener onTextChange(Runnable r) {
        return new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { r.run(); }
            @Override public void removeUpdate(DocumentEvent e) { r.run(); }
            @Override public void changedUpdate(DocumentEvent e) { r.run(); }
        };
    }

    private static String html(List<String> lines) {
        StringBuilder sb = new StringBuilder("<html>");
        for (int i = 0; i < lines.size(); i++) {
            if (i == 0) sb.append("<b>").append(lines.get(i)).append("</b>");
            else sb.append("<br>").append(lines.get(i));
        }
        return sb.append("</html>").toString();
    }

    // ---------- interactive helpers: search, filters, colours, alerts ----------

    private static final Color RED = new Color(0xB0, 0x30, 0x30), GREEN = new Color(0x1B, 0x7A, 0x43),
            AMBER = new Color(0x9A, 0x62, 0x00), BLUE = new Color(0x1F, 0x5F, 0xA8);
    private static final Color RED_BG = new Color(0xFB, 0xDF, 0xDF), GREEN_BG = new Color(0xDF, 0xF4, 0xE7),
            AMBER_BG = new Color(0xFF, 0xF0, 0xD6);

    /** Search box (live, searches every column) and an optional status filter; also makes the columns sortable. */
    private JPanel searchBar(JTable table, DefaultTableModel tm, JComboBox<String> statusBox, int statusCol) {
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tm);
        table.setRowSorter(sorter);
        JTextField search = new JTextField(16);
        Runnable apply = () -> {
            List<RowFilter<DefaultTableModel, Integer>> parts = new ArrayList<>();
            if (!search.getText().trim().isEmpty())
                parts.add(RowFilter.regexFilter("(?i)" + Pattern.quote(search.getText().trim())));
            if (statusBox != null && statusBox.getSelectedIndex() > 0)
                parts.add(RowFilter.regexFilter("^" + Pattern.quote((String) statusBox.getSelectedItem()) + "$", statusCol));
            sorter.setRowFilter(parts.isEmpty() ? null : RowFilter.andFilter(parts));
        };
        search.getDocument().addDocumentListener(onTextChange(apply));
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bar.add(new JLabel(t("search.label")));
        bar.add(search);
        if (statusBox != null) {
            statusBox.addActionListener(e -> apply.run());
            bar.add(statusBox);
        }
        return bar;
    }

    /** Gives table cells a text and background colour: the function gets (model row, model column) and returns {fg, bg} or null. */
    private static void colourise(JTable table, DefaultTableModel tm, BiFunction<Integer, Integer, Color[]> pick) {
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean focus, int row, int col) {
                Component comp = super.getTableCellRendererComponent(tb, v, sel, focus, row, col);
                comp.setFont(tb.getFont());
                if (!sel) {
                    Color[] cc = pick.apply(tb.convertRowIndexToModel(row), tb.convertColumnIndexToModel(col));
                    comp.setForeground(cc == null || cc[0] == null ? tb.getForeground() : cc[0]);
                    comp.setBackground(cc == null || cc[1] == null ? tb.getBackground() : cc[1]);
                    if (cc != null && cc.length > 2) comp.setFont(tb.getFont().deriveFont(Font.BOLD));
                }
                return comp;
            }
        });
    }

    private JPanel alertBanner() {
        JLabel text = new JLabel(" ");
        text.setFont(text.getFont().deriveFont(Font.BOLD));
        text.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JPanel banner = new JPanel(new FlowLayout(FlowLayout.LEFT));
        banner.add(text);
        banner.setVisible(false);
        text.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                List<String> a = c.loans.alerts();
                JTextArea area = new JTextArea(String.join("\n", a.isEmpty() ? List.of(t("alert.none")) : a));
                area.setEditable(false);
                JOptionPane.showMessageDialog(frame, new JScrollPane(area), t("alert.title"), JOptionPane.WARNING_MESSAGE);
                if (loansTabIndex >= 0) tabs.setSelectedIndex(loansTabIndex);
            }
        });
        refreshers.add(() -> {
            List<String> a = c.loans.alerts();
            boolean overdue = false;
            for (Loan l : c.loans.list()) if (c.loans.status(l) == LoanStatus.OVERDUE) overdue = true;
            banner.setVisible(!a.isEmpty());
            banner.setBackground(overdue ? RED_BG : AMBER_BG);
            text.setForeground(overdue ? RED : AMBER);
            text.setText("\u26A0 " + I18n.t("alert.banner", a.size()));
            banner.revalidate();
        });
        return banner;
    }

    private static Color levelColour(Eligibility.Level level) {
        switch (level) {
            case EXCELLENT: case GOOD: return GREEN;
            case FAIR: return AMBER;
            default: return RED;
        }
    }

    // ---------- dashboard ----------

    private JPanel dashboardPanel() {
        DashboardPanel p = new DashboardPanel(c);
        refreshers.add(p::refresh);
        return p;
    }

    // ---------- members ----------

    private JPanel membersPanel() {
        DefaultTableModel tm = model(t("f.id"), t("f.name"), t("f.phone"), t("f.role"), t("login.username"), t("f.active"));
        JTable table = new JTable(tm);
        refreshers.add(() -> {
            tm.setRowCount(0);
            for (Member m : c.members.all())
                tm.addRow(new Object[]{m.id, m.name, m.phone, I18n.role(m.role), m.username, m.active ? t("f.yes") : t("f.no")});
        });

        JTextField name = new JTextField(12), phone = new JTextField(9), uname = new JTextField(8);
        JPasswordField pass = new JPasswordField(8);
        JComboBox<Role> role = new JComboBox<>(Role.values());
        role.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean sel, boolean focus) {
                return super.getListCellRendererComponent(list, value instanceof Role ? I18n.role((Role) value) : value, index, sel, focus);
            }
        });
        role.setSelectedItem(Role.MEMBER);
        JButton add = new JButton(t("btn.addMember"));
        add.addActionListener(e -> attempt(() -> {
            c.members.add(name.getText(), phone.getText(), (Role) role.getSelectedItem(),
                    uname.getText(), new String(pass.getPassword()));
            name.setText(""); phone.setText(""); uname.setText(""); pass.setText("");
        }));
        JButton toggle = new JButton(t("btn.toggle"));
        toggle.addActionListener(e -> attempt(() -> {
            int r = table.getSelectedRow();
            if (r < 0) throw new IllegalArgumentException("Select a member first");
            c.members.toggleActive((Integer) tm.getValueAt(table.convertRowIndexToModel(r), 0));
        }));

        JPanel form = new JPanel(new GridLayout(0, 1));
        form.add(row(new JLabel(t("f.name")), name, new JLabel(t("f.phone")), phone));
        form.add(row(new JLabel(t("login.username")), uname, new JLabel(t("login.password")), pass,
                new JLabel(t("f.role")), role, add));
        form.add(row(toggle));

        colourise(table, tm, (r, col) -> "No".equals(String.valueOf(tm.getValueAt(r, 5))) || t("f.no").equals(String.valueOf(tm.getValueAt(r, 5)))
                ? new Color[]{new Color(0x80, 0x80, 0x80), new Color(0xEE, 0xEE, 0xEE)} : null);
        JPanel p = new JPanel(new BorderLayout());
        p.add(searchBar(table, tm, null, 0), BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        p.add(form, BorderLayout.SOUTH);
        return p;
    }

    // ---------- contributions ----------

    private JPanel contributionsPanel() {
        DefaultTableModel tm = model(t("f.id"), t("f.member"), t("f.amount"), t("f.date"));
        JTable table = new JTable(tm);
        JLabel total = new JLabel();
        refreshers.add(() -> {
            tm.setRowCount(0);
            for (Contribution x : c.contributions.list())
                tm.addRow(new Object[]{x.id, c.members.nameOf(x.memberId), money(x.amount), x.date});
            total.setText(I18n.t("lbl.totalContrib", money(c.contributions.total())));
        });

        JComboBox<Member> who = memberCombo();
        JTextField amount = new JTextField(8), date = new JTextField(LocalDate.now().toString(), 9);
        JButton add = new JButton(t("btn.recordContribution"));
        add.addActionListener(e -> attempt(() -> {
            c.contributions.add((Member) who.getSelectedItem(), amount.getText(), date.getText());
            amount.setText("");
        }));

        colourise(table, tm, (r, col) -> col == 2 ? new Color[]{GREEN, null, null} : null);
        total.setForeground(GREEN);
        total.setFont(total.getFont().deriveFont(Font.BOLD));
        JPanel p = new JPanel(new BorderLayout());
        p.add(searchBar(table, tm, null, 0), BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel south = new JPanel(new GridLayout(0, 1));
        south.add(row(new JLabel(t("f.member")), who, new JLabel(t("f.amount")), amount, new JLabel(t("f.date")), date, add));
        south.add(row(total));
        p.add(south, BorderLayout.SOUTH);
        return p;
    }

    // ---------- loans ----------

    private JPanel loansPanel() {
        DefaultTableModel tm = model(t("f.loan"), t("f.member"), t("f.principal"), t("f.rate"), t("f.issued"),
                t("f.due"), t("f.totalDue"), t("f.repaid"), t("f.balance"), t("f.status2"));
        JTable table = new JTable(tm);
        JLabel funds = new JLabel();
        funds.setFont(funds.getFont().deriveFont(Font.BOLD));
        Map<Integer, LoanStatus> statusById = new HashMap<>();
        refreshers.add(() -> {
            tm.setRowCount(0);
            statusById.clear();
            for (Loan l : c.loans.list()) {
                LoanStatus st = c.loans.status(l);
                statusById.put(l.id, st);
                tm.addRow(new Object[]{l.id, c.members.nameOf(l.memberId), money(l.principal), l.ratePercent,
                        l.issued, l.dueDate, money(l.totalDue()), money(c.loans.repaid(l)), money(c.loans.balance(l)), c.loans.statusText(st)});
            }
            double cash = c.loans.availableFunds();
            funds.setText(I18n.t("lbl.cash", money(cash)));
            funds.setForeground(cash < 1 ? RED : GREEN);
        });
        // colours: the whole row is tinted by status, the balance and status cells are strong
        colourise(table, tm, (r, col) -> {
            LoanStatus st = statusById.get((Integer) tm.getValueAt(r, 0));
            if (st == null) return null;
            Color bg = st == LoanStatus.OVERDUE ? RED_BG : st == LoanStatus.DUE_SOON ? AMBER_BG : st == LoanStatus.PAID ? GREEN_BG : null;
            Color fg = st == LoanStatus.OVERDUE ? RED : st == LoanStatus.DUE_SOON ? AMBER : st == LoanStatus.PAID ? GREEN : BLUE;
            if (col == 9) return new Color[]{Color.WHITE, fg, null};
            if (col == 8) return new Color[]{fg, bg, null};
            return new Color[]{null, bg};
        });
        JComboBox<String> statusFilter = new JComboBox<>();
        statusFilter.addItem(t("filter.all"));
        for (LoanStatus st : LoanStatus.values()) statusFilter.addItem(c.loans.statusText(st));

        JComboBox<Member> who = memberCombo();
        JTextField amount = new JTextField(8), rate = new JTextField(String.valueOf(c.loans.defaultRate()), 4),
                months = new JTextField("3", 3), date = new JTextField(LocalDate.now().toString(), 9);

        // loan calculator: a slider that fills the amount, and a live preview of the cost
        JSlider slider = new JSlider(0, 100000, 0);
        slider.setPreferredSize(new Dimension(260, 40));
        slider.setPaintTicks(true);
        boolean[] syncing = {false};
        slider.addChangeListener(e -> {
            if (syncing[0]) return;
            syncing[0] = true;
            amount.setText(slider.getValue() == 0 ? "" : String.valueOf(slider.getValue()));
            syncing[0] = false;
        });
        JLabel quote = new JLabel(t("calc.empty"));
        quote.setFont(quote.getFont().deriveFont(Font.BOLD));
        Runnable updateQuote = () -> {
            double[] q = c.loans.quote(amount.getText(), rate.getText(), months.getText());
            quote.setText(q == null ? t("calc.empty") : I18n.t("calc.result", money(q[0]), money(q[1]), money(q[2])));
            quote.setForeground(q == null ? Color.GRAY : BLUE);
        };
        amount.getDocument().addDocumentListener(onTextChange(() -> {
            updateQuote.run();
            if (!syncing[0]) {
                try {
                    syncing[0] = true;
                    slider.setValue((int) Math.min(slider.getMaximum(), Math.max(0, Double.parseDouble(amount.getText().trim()))));
                } catch (NumberFormatException ex) {
                    slider.setValue(0);
                } finally { syncing[0] = false; }
            }
        }));
        rate.getDocument().addDocumentListener(onTextChange(updateQuote));
        months.getDocument().addDocumentListener(onTextChange(updateQuote));
        refreshers.add(() -> {
            int max = (int) Math.max(1000, Math.ceil(c.loans.availableFunds() / 1000.0) * 1000);
            syncing[0] = true;
            slider.setMaximum(max);
            slider.setMajorTickSpacing(Math.max(1, max / 4));
            syncing[0] = false;
        });
        JButton issue = new JButton(t("btn.issueLoan"));
        issue.addActionListener(e -> attempt(() -> {
            c.loans.issue((Member) who.getSelectedItem(), amount.getText(), rate.getText(), months.getText(), date.getText());
            amount.setText("");
        }));

        // eligibility panel: score, explanation and a warning when the amount is above the recommendation
        JLabel eligLabel = new JLabel(" ");
        JLabel warn = new JLabel(" ");
        warn.setForeground(new Color(0xB0, 0x30, 0x30));
        Runnable updateElig = () -> {
            Member m = (Member) who.getSelectedItem();
            if (m == null) { eligLabel.setText(" "); warn.setText(" "); return; }
            List<String> lines = new ArrayList<>();
            lines.add(t("elig.title") + ": " + m.name);
            lines.addAll(c.loans.eligibilityLines(c.loans.eligibility(m)));
            eligLabel.setText(html(lines));
            eligLabel.setForeground(levelColour(c.loans.eligibility(m).level));
            warn.setText(c.loans.exceedsRecommendation(m, amount.getText()) ? t("elig.warn") : " ");
        };
        who.addActionListener(e -> updateElig.run());
        amount.getDocument().addDocumentListener(onTextChange(updateElig));
        refreshers.add(updateElig);

        JTextField repay = new JTextField(8), repayDate = new JTextField(LocalDate.now().toString(), 9);
        JButton repayBtn = new JButton(t("btn.recordRepayment"));
        repayBtn.addActionListener(e -> attempt(() -> {
            int r = table.getSelectedRow();
            if (r < 0) throw new IllegalArgumentException("Select a loan in the table first");
            c.loans.repay((Integer) tm.getValueAt(table.convertRowIndexToModel(r), 0), repay.getText(), repayDate.getText());
            repay.setText("");
        }));

        JPanel p = new JPanel(new BorderLayout());
        p.add(searchBar(table, tm, statusFilter, 9), BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel south = new JPanel();
        south.setLayout(new BoxLayout(south, BoxLayout.Y_AXIS));
        south.add(row(new JLabel(t("calc.title") + ":"), new JLabel(t("calc.slider")), slider));
        south.add(row(quote));
        south.add(row(new JLabel(t("f.member")), who, new JLabel(t("f.amount")), amount, new JLabel(t("f.rate")), rate,
                new JLabel(t("f.months")), months, new JLabel(t("f.date")), date, issue));
        south.add(row(eligLabel));
        south.add(row(warn));
        south.add(row(new JLabel(t("f.repayment")), repay, new JLabel(t("f.date")), repayDate, repayBtn));
        south.add(row(funds));
        p.add(south, BorderLayout.SOUTH);
        return p;
    }

    // ---------- fines ----------

    private JPanel finesPanel() {
        DefaultTableModel tm = model(t("f.id"), t("f.member"), t("f.amount"), t("f.reason"), t("f.date"), t("f.status"));
        JTable table = new JTable(tm);
        refreshers.add(() -> {
            tm.setRowCount(0);
            for (Fine f : c.fines.list())
                tm.addRow(new Object[]{f.id, c.members.nameOf(f.memberId), money(f.amount), f.reason, f.date,
                        f.paid ? t("st.paid") : t("st.unpaid")});
        });

        JComboBox<Member> who = memberCombo();
        JTextField amount = new JTextField(7), reason = new JTextField(t("fine.defaultReason"), 14);
        JButton add = new JButton(t("btn.addFine"));
        add.addActionListener(e -> attempt(() -> {
            c.fines.add((Member) who.getSelectedItem(), amount.getText(), reason.getText());
            amount.setText("");
        }));
        JButton paid = new JButton(t("btn.markPaid"));
        paid.addActionListener(e -> attempt(() -> {
            int r = table.getSelectedRow();
            if (r < 0) throw new IllegalArgumentException("Select a fine first");
            c.fines.markPaid((Integer) tm.getValueAt(table.convertRowIndexToModel(r), 0));
        }));
        JButton auto = new JButton(t("btn.fineOverdue"));
        auto.addActionListener(e -> attempt(() -> {
            int n = c.fines.applyOverdue();
            info(I18n.t("msg.overdueFines", n, money(c.fines.finePerLateMonth())));
        }));

        colourise(table, tm, (r, col) -> {
            boolean unpaid = t("st.unpaid").equals(String.valueOf(tm.getValueAt(r, 5)));
            if (col == 5) return new Color[]{Color.WHITE, unpaid ? RED : GREEN, null};
            return new Color[]{null, unpaid ? RED_BG : GREEN_BG};
        });
        JPanel p = new JPanel(new BorderLayout());
        p.add(searchBar(table, tm, null, 0), BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel south = new JPanel(new GridLayout(0, 1));
        south.add(row(new JLabel(t("f.member")), who, new JLabel(t("f.amount")), amount, new JLabel(t("f.reason")), reason, add));
        south.add(row(paid, auto));
        p.add(south, BorderLayout.SOUTH);
        return p;
    }

    // ---------- reports ----------

    private JPanel reportsPanel() {
        JTabbedPane sub = new JTabbedPane();
        sub.addTab(t("tab.memberStatement"), statementPanel());

        JTextArea summary = reportArea();
        refreshers.add(() -> summary.setText(c.reports.groupSummary()));
        sub.addTab(t("tab.groupSummary"), wrap(summary));

        JTextArea payout = reportArea();
        refreshers.add(() -> payout.setText(c.reports.payout()));
        sub.addTab(t("tab.payout"), wrap(payout));

        JPanel p = new JPanel(new BorderLayout());
        p.add(sub, BorderLayout.CENTER);
        return p;
    }

    private JPanel statementPanel() {
        JTextArea area = reportArea();
        JComboBox<Member> who = memberCombo();
        Runnable show = () -> {
            area.setText(who.getSelectedItem() == null ? "" : c.reports.statement((Member) who.getSelectedItem()));
            area.setCaretPosition(0);
        };
        refreshers.add(show);
        who.addActionListener(e -> show.run());

        JPanel p = new JPanel(new BorderLayout());
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel(t("f.member")));
        top.add(who);
        top.add(printButton(area));
        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(area), BorderLayout.CENTER);
        return p;
    }

    /** A plain member's screen: their own statement and their own eligibility score. */
    private JPanel ownStatementPanel() {
        JTextArea area = reportArea();
        JLabel elig = new JLabel(" ");
        refreshers.add(() -> {
            area.setText(c.reports.myStatement());
            area.setCaretPosition(0);
            List<String> lines = new ArrayList<>();
            lines.add(t("elig.title"));
            lines.addAll(c.loans.eligibilityLines(c.loans.eligibility(user)));
            elig.setText(html(lines));
        });

        JPanel p = new JPanel(new BorderLayout());
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(printButton(area));
        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(area), BorderLayout.CENTER);
        p.add(row(elig), BorderLayout.SOUTH);
        return p;
    }

    private JButton printButton(JTextArea area) {
        JButton print = new JButton(t("btn.print"));
        print.addActionListener(e -> {
            try { area.print(); } catch (Exception ex) { error(ex.getMessage()); }
        });
        return print;
    }

    private static JTextArea reportArea() {
        JTextArea a = new JTextArea();
        a.setEditable(false);
        a.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        return a;
    }

    private JPanel wrap(JTextArea a) {
        JPanel p = new JPanel(new BorderLayout());
        p.add(new JScrollPane(a), BorderLayout.CENTER);
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(printButton(a));
        p.add(top, BorderLayout.NORTH);
        return p;
    }
}
