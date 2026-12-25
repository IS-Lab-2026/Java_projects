package queuesystem;

import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/** Queue rules. Methods are synchronized so only one thread changes the queue at a time. */
public class QueueManager {
    public static final int COUNTERS = 3;
    public static final int SPECIALIZED_COUNTER = 2; // counter 3 serves only Specialized visitors
    private final List<Ticket> waiting = new LinkedList<Ticket>();
    private final Ticket[] serving = new Ticket[COUNTERS];
    private final List<Long> recentSeconds = new ArrayList<Long>();
    private final int[] sequence = new int[3];
    private final Database db;

    /** Reloads today's numbering and unfinished tickets from the database. */
    public QueueManager(Database db) throws SQLException {
        this.db = db;
        db.load(waiting, serving, sequence);
    }

    /** type: 0 General, 1 Priority, 2 Specialized */
    public synchronized Ticket issue(int type, boolean pager) throws SQLException {
        Ticket t = create(type, sequence[type] + 1, pager);
        db.insert(t, type);
        sequence[type]++;
        waiting.add(t);
        return t;
    }

    static Ticket create(int type, int n, boolean pager) {
        if (type == 1) return new PriorityTicket(n, pager);
        if (type == 2) return new SpecializedTicket(n, pager);
        return new GeneralTicket(n, pager);
    }

    /** Priority visitors go first, everyone else in arrival order. */
    public synchronized List<Ticket> getWaiting() {
        List<Ticket> ordered = new ArrayList<Ticket>();
        for (Ticket t : waiting) if (t.isPriority()) ordered.add(t);
        for (Ticket t : waiting) if (!t.isPriority()) ordered.add(t);
        return ordered;
    }

    private double averageSeconds() {
        long total = 0;
        for (long s : recentSeconds) total += s;
        return recentSeconds.isEmpty() ? 300 : (double) total / recentSeconds.size();
    }

    private List<Ticket> lane(boolean specialized) {
        List<Ticket> result = new ArrayList<Ticket>();
        for (Ticket t : getWaiting()) if (t.isSpecialized() == specialized) result.add(t);
        return result;
    }

    private int counterCount(boolean specialized) { return specialized ? 1 : COUNTERS - 1; }

    /** Minutes until this ticket is called (counted inside its own lane). */
    public synchronized long estimateMinutes(Ticket ticket) {
        boolean sp = ticket.isSpecialized();
        return (long) Math.ceil(lane(sp).indexOf(ticket) * averageSeconds() / counterCount(sp) / 60);
    }

    /** Minutes needed to clear everybody who is waiting now (the slower lane decides). */
    public synchronized long estimateClearMinutes() {
        double normal = lane(false).size() * averageSeconds() / counterCount(false);
        double special = lane(true).size() * averageSeconds() / counterCount(true);
        return (long) Math.ceil(Math.max(normal, special) / 60);
    }

    public synchronized Ticket callNext(int counter) throws QueueException, SQLException {
        if (serving[counter] != null) {
            throw new QueueException("Record feedback for " + serving[counter].getNumber() + " first.");
        }
        boolean specialCounter = counter == SPECIALIZED_COUNTER;
        Ticket t = null;
        for (Ticket w : getWaiting()) {
            if (w.isSpecialized() == specialCounter) { t = w; break; }
        }
        if (t == null) {
            throw new QueueException(specialCounter ? "No specialized visitors are waiting."
                    : "Nobody is waiting for this counter.");
        }
        LocalDateTime now = LocalDateTime.now();
        db.called(t, counter + 1, now);
        waiting.remove(t);
        t.markCalled(now);
        serving[counter] = t;
        return t;
    }

    public synchronized void finish(int counter, String feedback) throws QueueException, SQLException {
        Ticket t = serving[counter];
        if (t == null) throw new QueueException("This counter is not serving anyone.");
        long service = Duration.between(t.getCalled(), LocalDateTime.now()).getSeconds();
        db.finished(t, feedback);
        serving[counter] = null;
        recentSeconds.add(service);
        if (recentSeconds.size() > 10) recentSeconds.remove(0);
    }

    public synchronized Ticket getServing(int counter) { return serving[counter]; }
}
