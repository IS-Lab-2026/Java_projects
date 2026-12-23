package queuesystem;

public class PriorityTicket extends Ticket {
    public PriorityTicket(int sequence, boolean pager) { super('P', sequence, pager); }
    @Override public String getServiceName() { return "Priority"; }
    @Override public boolean isPriority() { return true; }
}
