package ikimina.controller;

import ikimina.i18n.I18n;
import ikimina.model.Contribution;
import ikimina.model.Fine;
import ikimina.model.Ledger;
import ikimina.model.Loan;
import ikimina.model.Member;
import ikimina.model.Payout;

import java.time.LocalDate;

/**
 * Report screens. The model supplies the numbers; this class lays them out as text
 * in the language the user has chosen.
 */
public class ReportController {
    private final Ledger ledger;
    private final AuthController auth;

    ReportController(Ledger ledger, AuthController auth) { this.ledger = ledger; this.auth = auth; }

    private static String money(double d) { return String.format("%,.0f", d); }

    private static String clip(String s, int n) { return s.length() <= n ? s : s.substring(0, n - 1) + "~"; }

    /** Staff can read any statement; a plain member can only read their own. */
    public String statement(Member member) {
        if (member == null) throw new IllegalArgumentException("Select a member");
        Member me = auth.current();
        if (me == null) throw new IllegalStateException("Please log in");
        if (!auth.isStaff() && me.id != member.id) throw new IllegalStateException("You can only view your own statement");
        int id = member.id;

        StringBuilder sb = new StringBuilder();
        sb.append(I18n.t("rpt.statement.title")).append('\n');
        sb.append(I18n.t("rpt.nameId", member.name, member.id)).append('\n');
        sb.append(I18n.t("rpt.generated", LocalDate.now())).append("\n\n");

        sb.append(I18n.t("rpt.contributions")).append('\n');
        double total = 0;
        for (Contribution c : ledger.contributionsOf(id)) {
            sb.append(String.format("  %s   %,12.0f%n", c.date, c.amount));
            total += c.amount;
        }
        sb.append("  ").append(I18n.t("rpt.totalContributed", money(total))).append("\n\n");

        sb.append(I18n.t("rpt.loans")).append('\n');
        boolean any = false;
        for (Loan l : ledger.loansOf(id)) {
            any = true;
            sb.append("  ").append(I18n.t("rpt.loanLine", l.id, l.issued, money(l.principal),
                    String.format("%.1f", l.ratePercent), l.dueDate)).append('\n');
            sb.append("  ").append(I18n.t("rpt.loanLine2", money(l.totalDue()), money(ledger.repaid(l.id)),
                    money(ledger.loanBalance(l)))).append('\n');
        }
        if (!any) sb.append("  ").append(I18n.t("rpt.none")).append('\n');

        sb.append('\n').append(I18n.t("rpt.fines")).append('\n');
        any = false;
        for (Fine f : ledger.finesOf(id)) {
            any = true;
            sb.append(String.format("  %s  %,8.0f  %s  [%s]%n", f.date, f.amount, f.reason,
                    f.paid ? I18n.t("st.paid") : I18n.t("st.unpaid")));
        }
        if (!any) sb.append("  ").append(I18n.t("rpt.none")).append('\n');

        sb.append('\n').append(I18n.t("rpt.loanBalance", money(ledger.loanBalanceForMember(id)))).append('\n');
        sb.append(I18n.t("rpt.unpaidFines", money(ledger.unpaidFines(id)))).append('\n');
        return sb.toString();
    }

    public String myStatement() { return statement(auth.current()); }

    public String groupSummary() {
        auth.requireStaff();
        StringBuilder sb = new StringBuilder();
        sb.append(I18n.t("rpt.summary.title")).append('\n');
        sb.append(I18n.t("rpt.generated", LocalDate.now())).append("\n\n");
        line(sb, "sum.members", String.valueOf(ledger.activeMembers().size()));
        line(sb, "sum.contrib", money(ledger.totalContributions()));
        line(sb, "sum.lent", money(ledger.totalLent()));
        line(sb, "sum.repayments", money(ledger.totalRepaid()));
        line(sb, "sum.outstanding", money(ledger.outstandingLoans()));
        line(sb, "sum.finesPaid", money(ledger.finesCollected()));
        line(sb, "sum.finesUnpaid", money(ledger.finesUnpaid()));
        line(sb, "sum.cash", money(ledger.availableFunds()));
        return sb.toString();
    }

    private static void line(StringBuilder sb, String labelKey, String value) {
        sb.append(String.format("%-32s %s%n", I18n.t(labelKey) + ":", value));
    }

    public String payout() {
        auth.requireStaff();
        Payout p = ledger.payout();
        StringBuilder sb = new StringBuilder();
        sb.append(I18n.t("rpt.payout.title")).append('\n');
        sb.append(I18n.t("rpt.generated", LocalDate.now())).append("\n\n");
        line(sb, "pay.contrib", money(p.totalContributions));
        line(sb, "pay.interest", money(p.interestEarned));
        line(sb, "pay.fines", money(p.finesCollected));
        line(sb, "pay.profit", money(p.profit()));
        sb.append('\n');
        sb.append(String.format("%-4s %-22s %14s %14s %14s %14s%n", I18n.t("f.id"), I18n.t("f.member"),
                I18n.t("pay.col.contributed"), I18n.t("pay.col.share"), I18n.t("pay.col.owed"), I18n.t("pay.col.payout")));
        for (Payout.Row r : p.rows) {
            sb.append(String.format("%-4d %-22s %,14.0f %,14.0f %,14.0f %,14.0f%n", r.member.id, clip(r.member.name, 22),
                    r.contributed, r.share, r.owed, r.payout()));
        }
        sb.append('\n').append(I18n.t("pay.total", money(p.totalPayout()))).append('\n');
        if (p.totalPayout() < 0) sb.append(I18n.t("pay.warning")).append('\n');
        return sb.toString();
    }
}
