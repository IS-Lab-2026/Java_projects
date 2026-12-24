package queuesystem;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;

/** Controller: receives actions from the view, uses the model, and tells the view what to show. */
public class QueueController {
    private final QueueManager queue;
    private final Database db;
    private QueueView view;
    private int selected = 0;
    private boolean staff = false;

    public QueueController(QueueManager queue, Database db) {
        this.queue = queue;
        this.db = db;
    }

    public void setView(QueueView view) {
        this.view = view;
        refresh();
    }

    /** Remember who is logged in, so the rules can be enforced here and not only in the window. */
    public void setUser(User user) {
        staff = user.isStaff();
    }

    public void selectCounter(int counter) {
        selected = counter;
        refresh();
    }

    public void issue(int type, boolean pager) {
        if (staff) {
            view.showMessage("Staff cannot issue tickets. Visitors take tickets at the kiosk.");
            return;
        }
        try {
            Ticket t = queue.issue(type, pager);
            view.showTicket("------- QUEUE TICKET -------\n\n  Number : " + t.getNumber()
                    + "\n  Service: " + t.getServiceName()
                    + "\n  Time   : " + t.getIssued().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                    + "\n  Est. wait: " + queue.estimateMinutes(t) + " min"
                    + (t.hasPager() ? "\n  Pager  : issued" : "") + "\n\n----------------------------");
            refresh();
        } catch (SQLException ex) {
            view.showMessage("Database error: " + ex.getMessage());
        }
    }

    public void callNext() {
        try {
            Ticket t = queue.callNext(selected);
            int c = selected + 1;
            view.showCall("<html><center>Ticket " + t.getNumber() + ", please go to counter " + c
                    + "<br>Ticket " + t.getNumber() + ", veuillez aller au guichet " + c + "</center></html>");
            refresh();
            new Thread(new Announcer(t.hasPager() ? 4 : 2)).start();
            if (t.hasPager()) view.showMessage("PAGER " + t.getNumber() + " is vibrating and flashing.");
        } catch (QueueException | SQLException ex) {
            view.showMessage(ex.getMessage());
        }
    }

    public void finish(String rating) {
        try {
            queue.finish(selected, rating);
            refresh();
        } catch (QueueException | SQLException ex) {
            view.showMessage(ex.getMessage());
        }
    }

    public void showReport() {
        try {
            view.showReport(db.report());
        } catch (SQLException ex) {
            view.showMessage("Database error: " + ex.getMessage());
        }
    }

    private void refresh() {
        String[] numbers = new String[QueueManager.COUNTERS];
        for (int i = 0; i < numbers.length; i++) {
            Ticket t = queue.getServing(i);
            numbers[i] = t == null ? "---" : t.getNumber();
        }
        view.showCounters(numbers);
        Ticket mine = queue.getServing(selected);
        String kind = selected == QueueManager.SPECIALIZED_COUNTER ? "Specialized counter (documents)" : "General and Priority counter";
        view.showDesk("<html><center>" + (mine == null ? "Counter free" : "Serving " + mine.getNumber())
                + "<br><small>" + kind + "</small></center></html>");
        StringBuilder s = new StringBuilder("Waiting: " + queue.getWaiting().size()
                + "  (about " + queue.estimateClearMinutes() + " min to clear)\n");
        for (Ticket t : queue.getWaiting()) {
            s.append(String.format("%s  %-12s ~%d min%s%n", t.getNumber(), t.getServiceName(),
                    queue.estimateMinutes(t), t.hasPager() ? "  [pager]" : ""));
        }
        view.showWaiting(s.toString());
    }
}
