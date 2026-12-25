package queuesystem;

import java.awt.Toolkit;

/** Runs in its own thread: beeps without freezing the window. */
public class Announcer implements Runnable {
    private final int beeps;

    public Announcer(int beeps) { this.beeps = beeps; }

    @Override
    public void run() {
        try {
            for (int i = 0; i < beeps; i++) {
                Toolkit.getDefaultToolkit().beep();
                Thread.sleep(400);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
