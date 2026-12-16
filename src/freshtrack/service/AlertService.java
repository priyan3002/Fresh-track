package freshtrack.service;

import freshtrack.model.Alert;
import java.util.List;

public interface AlertService {
    /** All ACTIVE items with their alert level (including FRESH). */
    List<Alert> checkAlerts();
    /** Starts the background ScheduledExecutorService that pushes alerts to the notifier. */
    void start(Notifier notifier);
    void stop();
}
