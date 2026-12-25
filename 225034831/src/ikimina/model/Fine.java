package ikimina.model;

import java.io.Serializable;
import java.time.LocalDate;

/** A penalty charged to a member, for example for a late payment. */
public class Fine implements Serializable {
    private static final long serialVersionUID = 1L;
    public int id;
    public int memberId;
    public double amount;
    public String reason;
    public LocalDate date;
    public boolean paid;
}
