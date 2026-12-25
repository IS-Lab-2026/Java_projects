package ikimina.controller;

import ikimina.model.Fine;
import ikimina.model.Ledger;
import ikimina.model.Member;

import java.time.LocalDate;
import java.util.List;

/** Fines screen: add fines, mark them paid, fine overdue loans. */
public class FineController {
    private final Ledger ledger;
    private final AuthController auth;

    FineController(Ledger ledger, AuthController auth) { this.ledger = ledger; this.auth = auth; }

    public List<Fine> list() { return ledger.fines(); }

    public double finePerLateMonth() { return Ledger.FINE_PER_LATE_MONTH; }

    public Fine add(Member member, String amount, String reason) {
        auth.requireStaff();
        if (member == null) throw new IllegalArgumentException("Select a member");
        return ledger.addFine(member.id, Input.number(amount, "Amount"), Input.text(reason), LocalDate.now());
    }

    public void markPaid(int fineId) {
        auth.requireStaff();
        ledger.markFinePaid(fineId);
    }

    /** Returns how many new fines were created. */
    public int applyOverdue() {
        auth.requireStaff();
        return ledger.applyOverdueFines(LocalDate.now());
    }
}
