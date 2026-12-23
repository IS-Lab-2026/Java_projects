package ikimina.model;

import java.io.Serializable;
import java.time.LocalDate;

/** A payment towards a loan. */
public class Repayment implements Serializable {
    private static final long serialVersionUID = 1L;
    public int id;
    public int loanId;
    public double amount;
    public LocalDate date;
}
