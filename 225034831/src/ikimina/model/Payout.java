package ikimina.model;

import java.util.ArrayList;
import java.util.List;

/**
 * End-of-cycle payout. Profit (interest earned + fines paid) is shared in proportion to each
 * member's contributions, and any unpaid loan balance is deducted from the member's payout.
 */
public class Payout {
    public static class Row {
        public Member member;
        public double contributed;
        public double share;
        public double owed;
        public double payout() { return contributed + share - owed; }
    }

    public double totalContributions;
    public double interestEarned;
    public double finesCollected;
    public final List<Row> rows = new ArrayList<>();

    public double profit() { return interestEarned + finesCollected; }

    public double totalPayout() {
        double t = 0;
        for (Row r : rows) t += r.payout();
        return t;
    }
}
