package queuesystem;

public class SpecializedTicket extends Ticket {
    public SpecializedTicket(int sequence, boolean pager) { super('S', sequence, pager); }
    @Override public String getServiceName() { return "Specialized"; }
    @Override public boolean isSpecialized() { return true; }
}
