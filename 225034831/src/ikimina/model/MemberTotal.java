package ikimina.model;

/** A member with an amount, used for the "top savers" chart. */
public class MemberTotal {
    public final int memberId;
    public final String name;
    public final double total;

    public MemberTotal(int memberId, String name, double total) {
        this.memberId = memberId;
        this.name = name;
        this.total = total;
    }
}
