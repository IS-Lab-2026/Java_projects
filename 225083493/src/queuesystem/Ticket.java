package queuesystem;

import java.time.LocalDateTime;

/** Abstract base class (abstraction, encapsulation). */
public abstract class Ticket {
    private final String number;
    private LocalDateTime issued = LocalDateTime.now();
    private int id;
    private final boolean pager;
    private LocalDateTime called;

    protected Ticket(char prefix, int sequence, boolean pager) {
        this.number = String.format("%c%03d", prefix, sequence);
        this.pager = pager;
    }

    public abstract String getServiceName();

    public boolean isPriority() { return false; }

    /** Specialized visitors (documents or a different process) are served only at the specialized counter. */
    public boolean isSpecialized() { return false; }

    public String getNumber() { return number; }
    public LocalDateTime getIssued() { return issued; }
    public LocalDateTime getCalled() { return called; }
    public boolean hasPager() { return pager; }
    void markCalled(LocalDateTime time) { called = time; }
    int getId() { return id; }
    void setId(int id) { this.id = id; }
    void setIssued(LocalDateTime time) { issued = time; }
}
