package ikimina.model;

import java.io.Serializable;
import java.time.LocalDate;

/** Money a member pays into the group. */
public class Contribution implements Serializable {
    private static final long serialVersionUID = 1L;
    public int id;
    public int memberId;
    public double amount;
    public LocalDate date;
}
