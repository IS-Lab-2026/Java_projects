package ikimina.model;

import java.io.Serializable;
import java.time.LocalDate;

/** A loan from the group fund to a member, with flat interest for the whole period. */
public class Loan implements Serializable {
    private static final long serialVersionUID = 1L;
    public int id;
    public int memberId;
    public double principal;
    public double ratePercent;
    public int months;
    public LocalDate issued;
    public LocalDate dueDate;

    public double totalDue() { return principal * (1 + ratePercent / 100.0); }
}
