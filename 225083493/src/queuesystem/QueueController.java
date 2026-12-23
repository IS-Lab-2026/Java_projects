package queuesystem;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;

/** Controller: receives actions from the view, uses the model, and tells the view what to show. */
public class QueueController {
    private final QueueManager queue;
    private final Database db;
    private QueueView view;
    private int selected = 0;

    public QueueController(QueueManager queue, Database db) {
        this.queue = queue;
        this.db = db;
    }

    public void setView(QueueView view) {
        this.view = view;
        refresh();
    }

    public void selectCounter(int counter) {
        selected = counter;
        refresh();
    }

    public void issue(int type, boolean pager) {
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
        view.showDesk(mine == null ? "Counter free" : "Serving " + mine.getNumber());
        StringBuilder s = new StringBuilder("Waiting: " + queue.getWaiting().size() + "\n");
        for (Ticket t : queue.getWaiting()) {
            s.append(t.getNumber()).append("  ").append(t.getServiceName())
             .append("  ~").append(queue.estimateMinutes(t)).append(" min\n");
        }
        view.showWaiting(s.toString());
    }
}
