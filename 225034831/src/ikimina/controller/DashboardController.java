package ikimina.controller;

import ikimina.model.Ledger;
import ikimina.model.MemberTotal;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Dashboard screen: headline numbers and the data behind the charts. */
public class DashboardController {
    private final Ledger ledger;
    private final AuthController auth;

    DashboardController(Ledger ledger, AuthController auth) { this.ledger = ledger; this.auth = auth; }

    public DashboardData data() {
        auth.requireStaff();
        LocalDate today = LocalDate.now();
        DashboardData d = new DashboardData();
        d.activeMembers = ledger.activeMembers().size();
        d.openLoans = ledger.openLoanCount();
        d.overdueLoans = ledger.overdueLoanCount(today);
        d.totalContributions = ledger.totalContributions();
        d.cashAvailable = ledger.availableFunds();
        d.outstandingLoans = ledger.outstandingLoans();
        d.unpaidFines = ledger.finesUnpaid();

        d.months = ledger.lastMonths(6, today);
        d.contributionsPerMonth = ledger.contributionsByMonth(d.months);
        d.loansIssuedPerMonth = ledger.loansIssuedByMonth(d.months);
        d.repaymentsPerMonth = ledger.repaymentsByMonth(d.months);

        List<MemberTotal> savers = ledger.topSavers(5);
        d.saverNames = new ArrayList<>();
        d.saverTotals = new double[savers.size()];
        for (int i = 0; i < savers.size(); i++) {
            d.saverNames.add(savers.get(i).name);
            d.saverTotals[i] = savers.get(i).total;
        }
        return d;
    }
}
