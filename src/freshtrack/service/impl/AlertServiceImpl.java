package freshtrack.service.impl;

import freshtrack.db.ItemRepository;
import freshtrack.model.*;
import freshtrack.service.*;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.*;

public class AlertServiceImpl implements AlertService {
    private static final int CHECK_EVERY_MINUTES = 60;

    private final ItemRepository repo;
    private ScheduledExecutorService scheduler;

    public AlertServiceImpl(ItemRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<Alert> checkAlerts() {
        LocalDate today = LocalDate.now();
        return repo.findActive().stream()
                .map(i -> {
                    long days = i.daysLeft(today);
                    return new Alert(i, AlertLevel.fromDaysLeft(days), days);
                })
                .sorted((a, b) -> Long.compare(a.daysLeft(), b.daysLeft()))
                .toList();
    }

    @Override
    public void start(Notifier notifier) {
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "alert-thread");
            t.setDaemon(true);
            return t;
        });
        scheduler.scheduleAtFixedRate(() -> {
            try {
                checkAlerts().stream()
                        .filter(a -> a.level() != AlertLevel.FRESH)
                        .forEach(a -> notifier.send(a.message()));
            } catch (RuntimeException e) {
                notifier.send("Could not check alerts: " + e.getMessage());
            }
        }, CHECK_EVERY_MINUTES, CHECK_EVERY_MINUTES, TimeUnit.MINUTES);
    }

    @Override
    public void stop() {
        if (scheduler != null) {
            scheduler.shutdownNow();
        }
    }
}