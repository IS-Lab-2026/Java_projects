package ikimina.model;

/**
 * How reliable a member is as a borrower, with the facts the score is built from.
 * Holds numbers only; the screens turn them into words (in English or Kinyarwanda).
 */
public class Eligibility {
    public enum Level { EXCELLENT, GOOD, FAIR, LOW }

    public int memberId;
    public double savings;          // total contributions
    public int savingMonths;        // distinct months with at least one contribution
    public int judgedLoans;         // loans that are finished or overdue
    public int onTimeLoans;         // of those, repaid by the due date
    public int unpaidFines;
    public boolean hasOpenLoan;

    public int consistencyPoints;   // 0 to 40
    public int repaymentPoints;     // 0 to 40
    public int finePoints;          // 0 to 20
    public int score;               // 0 to 100
    public Level level;
    public int multiplier;          // maximum loan = multiplier x savings
    public double maxLoan;          // after the multiplier, the available funds and any open loan
}
