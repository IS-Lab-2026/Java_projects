package queuesystem;

/** What the controller may ask the window (view) to show. */
public interface QueueView {
    void showTicket(String text);
    void showCall(String htmlText);
    void showWaiting(String text);
    void showCounters(String[] numbers);
    void showDesk(String text);
    void showReport(String text);
    void showMessage(String text);
}
