package ikimina.controller;

import ikimina.model.Contribution;
import ikimina.model.Ledger;
import ikimina.model.Member;

import java.util.List;

/** Contribution screen: record and list what members paid in. */
public class ContributionController {
    private final Ledger ledger;
    private final AuthController auth;

    ContributionController(Ledger ledger, AuthController auth) { this.ledger = ledger; this.auth = auth; }

    public List<Contribution> list() { return ledger.contributions(); }

    public double total() { return ledger.totalContributions(); }

    public Contribution add(Member member, String amount, String date) {
        auth.requireStaff();
        if (member == null) throw new IllegalArgumentException("Select a member");
        return ledger.addContribution(member.id, Input.number(amount, "Amount"), Input.date(date));
    }
}
