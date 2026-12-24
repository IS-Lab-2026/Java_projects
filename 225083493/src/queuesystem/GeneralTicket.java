package queuesystem;

public class GeneralTicket extends Ticket {
    public GeneralTicket(int sequence, boolean pager) { super('G', sequence, pager); }
    @Override public String getServiceName() { return "General"; }
}
