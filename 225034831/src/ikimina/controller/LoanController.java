package ikimina.controller;

import ikimina.i18n.I18n;
import ikimina.model.Eligibility;
import ikimina.model.Ledger;
import ikimina.model.Loan;
import ikimina.model.Member;

import ikimina.model.Repayment;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** Loan screen: issue loans, record repayments, show balances. */
public class LoanController {
    private final Ledger ledger;
    private final AuthController auth;

    LoanController(Ledger ledger, AuthController auth) { this.ledger = ledger; this.auth = auth; }

    public List<Loan> list() { return ledger.loans(); }

    /** Loans that still have something to pay. */
    public List<Loan> open() {
        List<Loan> out = new ArrayList<>();
        for (Loan l : ledger.loans()) if (ledger.loanBalance(l) > 0.005) out.add(l);
        return out;
    }

    public double repaid(Loan loan) { return ledger.repaid(loan.id); }

    public double balance(Loan loan) { return ledger.loanBalance(loan); }

    public double availableFunds() { return ledger.availableFunds(); }

    public double defaultRate() { return Ledger.DEFAULT_RATE; }

    public Loan issue(Member member, String amount, String ratePercent, String months, String date) {
        auth.requireStaff();
        if (member == null) throw new IllegalArgumentException("Select a member");
        return ledger.issueLoan(member.id, Input.number(amount, "Amount"), Input.number(ratePercent, "Rate"),
                Input.whole(months, "Months"), Input.date(date));
    }

    public void repay(int loanId, String amount, String date) {
        auth.requireStaff();
        ledger.addRepayment(loanId, Input.number(amount, "Amount"), Input.date(date));
    }

    // ---------- loan eligibility ----------

    public Eligibility eligibility(Member member) {
        if (member == null) throw new IllegalArgumentException("Select a member");
        return ledger.eligibility(member.id);
    }

    /** True when the typed amount is above the recommended maximum. Never throws: unreadable text counts as no warning. */
    public boolean exceedsRecommendation(Member member, String amount) {
        if (member == null) return false;
        try {
            return Input.number(amount, "Amount") > ledger.eligibility(member.id).maxLoan + 0.005;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /** The score and its explanation as lines of text in the current language. */
    public List<String> eligibilityLines(Eligibility e) {
        List<String> lines = new ArrayList<>();
        String level = I18n.t("elig.level." + e.level.name().toLowerCase());
        lines.add(I18n.t("elig.line", e.score, level));
        lines.add(I18n.t("elig.consistency", e.consistencyPoints, Math.min(e.savingMonths, 6)));
        lines.add(e.judgedLoans == 0
                ? I18n.t("elig.repayment.none", e.repaymentPoints)
                : I18n.t("elig.repayment.some", e.repaymentPoints, e.onTimeLoans, e.judgedLoans));
        lines.add(I18n.t("elig.fines", e.finePoints, e.unpaidFines));
        if (e.hasOpenLoan) lines.add(I18n.t("elig.openLoan"));
        else if (e.maxLoan <= 0) lines.add(I18n.t("elig.none"));
        else lines.add(I18n.t("elig.max", String.format("%,.0f", e.maxLoan), e.multiplier, String.format("%,.0f", e.savings)));
        return lines;
    }

    // ---------- interactive helpers (status colours, live quote, alerts) ----------

    /** Days before the due date from which a loan counts as "due soon". */
    public static final int SOON_DAYS = 14;

    public LoanStatus status(Loan loan) { return status(loan, LocalDate.now()); }

    public LoanStatus status(Loan loan, LocalDate today) {
        if (ledger.loanBalance(loan) <= 0.005) return LoanStatus.PAID;
        if (today.isAfter(loan.dueDate)) return LoanStatus.OVERDUE;
        if (!today.plusDays(SOON_DAYS).isBefore(loan.dueDate)) return LoanStatus.DUE_SOON;
        return LoanStatus.ACTIVE;
    }

    /** Translated name of a status. */
    public String statusText(LoanStatus s) { return I18n.t("loan.st." + s.name().toLowerCase()); }

    /**
     * Live preview while the user types a loan: {interest, total to repay, per month} using the same flat-interest
     * rule as the real loan. Returns null while the numbers cannot be read yet.
     */
    public double[] quote(String amount, String ratePercent, String months) {
        try {
            double a = Input.number(amount, "Amount"), r = Input.number(ratePercent, "Rate");
            long m = Input.whole(months, "Months");
            if (a <= 0 || r < 0 || m <= 0) return null;
            double total = a * (1 + r / 100.0);
            return new double[]{total - a, total, total / m};
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /** Warnings for the treasurer: loans that are overdue, and loans due within a week. Empty when all is well. */
    public List<String> alerts() { return alerts(LocalDate.now()); }

    public List<String> alerts(LocalDate today) {
        List<String> out = new ArrayList<>();
        for (Loan l : ledger.loans()) {
            double b = ledger.loanBalance(l);
            if (b <= 0.005) continue;
            String who = ledger.memberName(l.memberId), bal = String.format("%,.0f", b);
            if (today.isAfter(l.dueDate)) out.add(I18n.t("alert.overdue", who, l.id, l.dueDate, bal));
            else if (!today.plusDays(7).isBefore(l.dueDate)) out.add(I18n.t("alert.soon", who, l.id, l.dueDate, bal));
        }
        return out;
    }

    /** Repayments received in a month (for the dashboard drill-down). */
    public List<Repayment> repaymentsIn(YearMonth month) {
        auth.requireStaff();
        List<Repayment> out = new ArrayList<>();
        for (Repayment r : ledger.repayments()) if (YearMonth.from(r.date).equals(month)) out.add(r);
        return out;
    }
}
