package campusfix;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;

public final class TicketManager {
    public enum Role {
        ADMIN("Admin"), STUDENT("Student");

        private final String label;

        Role(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private record DemoAccount(String username, String password, Role role) {}

    private static final List<DemoAccount> DEMO_ACCOUNTS = List.of(
            new DemoAccount("admin", "Admin123!", Role.ADMIN),
            new DemoAccount("student01", "Student01!", Role.STUDENT),
            new DemoAccount("student02", "Student02!", Role.STUDENT)
    );

    private final TicketStore store = new TicketStore();
    private final Clock clock;
    private DemoAccount account;

    public TicketManager() {
        this(Clock.systemUTC());
    }

    TicketManager(Clock clock) {
        this.clock = clock;
    }

    public boolean login(Role role, String username, char[] password) {
        account = null;
        for (DemoAccount candidate : DEMO_ACCOUNTS) {
            if (candidate.role() == role
                    && candidate.username().equalsIgnoreCase(username.strip())
                    && Arrays.equals(candidate.password().toCharArray(), password)) {
                account = candidate;
                return true;
            }
        }
        return false;
    }

    public void logout() {
        account = null;
    }

    public String username() {
        return requireAccount().username();
    }

    public FaultTicket report(String location, String category, String urgency, String description) {
        DemoAccount reporter = requireAccount();
        String validLocation = required(location, "Building / room");
        String validCategory = required(category, "Category");
        String validUrgency = required(urgency, "Urgency");
        String validDescription = required(description, "Description");
        return store.insert(reporter.username(), validLocation, validCategory, validUrgency,
                validDescription, clock.instant());
    }

    public List<FaultTicket> visibleTickets() {
        DemoAccount viewer = requireAccount();
        return store.list(viewer.role() == Role.ADMIN ? null : viewer.username());
    }

    public void assignAndUpdate(String id, String technician, TicketStatus status) {
        activeTicket(id);
        if (status != TicketStatus.OPEN && status != TicketStatus.IN_PROGRESS) {
            throw new IllegalArgumentException("Choose Open or In Progress.");
        }
        store.assign(id, technician.strip(), status);
    }

    public void resolve(String id, BigDecimal cost) {
        FaultTicket ticket = activeTicket(id);
        if (cost.signum() < 0 || cost.stripTrailingZeros().scale() > 2
                || cost.compareTo(new BigDecimal("999999999999.99")) > 0) {
            throw new IllegalArgumentException("Enter a non-negative cost with up to two decimal places.");
        }
        Instant completedAt = clock.instant();
        if (completedAt.isBefore(ticket.reportedAt())) {
            throw new IllegalArgumentException("The system time is earlier than the report time.");
        }
        store.resolve(id, completedAt, cost.setScale(2));
    }

    private FaultTicket activeTicket(String id) {
        if (requireAccount().role() != Role.ADMIN) {
            throw new IllegalStateException("Only an admin can update or close a ticket.");
        }
        FaultTicket ticket = store.find(id);
        if (ticket.status() == TicketStatus.RESOLVED) {
            throw new IllegalArgumentException("This ticket is already resolved.");
        }
        return ticket;
    }

    private DemoAccount requireAccount() {
        if (account == null) {
            throw new IllegalStateException("Sign in to continue.");
        }
        return account;
    }

    private static String required(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required.");
        }
        return value.strip();
    }
}
