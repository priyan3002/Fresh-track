package freshtrack.ui;

import freshtrack.service.Notifier;

/** Prints alerts to the console. Synchronized so background-thread alerts don't interleave with menu output. */
public class ConsoleNotifier implements Notifier {
    @Override
    public synchronized void send(String message) {
        System.out.println();
        System.out.println(">> " + message);
    }
}
