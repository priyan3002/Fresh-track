package freshtrack.model;

public enum AlertLevel {
    EXPIRED, CRITICAL, WARNING, NOTICE, FRESH;

    /** Below 0 = expired, 0-1 critical, 2-3 warning, 4-7 notice (the 7-day alert), more = fresh. */
    public static AlertLevel fromDaysLeft(long daysLeft) {
        if (daysLeft < 0) return EXPIRED;
        if (daysLeft <= 1) return CRITICAL;
        if (daysLeft <= 3) return WARNING;
        if (daysLeft <= 7) return NOTICE;
        return FRESH;
    }
}
