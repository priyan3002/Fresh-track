package freshtrack.model;

public record Alert(GroceryItem item, AlertLevel level, long daysLeft) {
    public String message() {
        String when;
        if (daysLeft < 0) when = "expired " + (-daysLeft) + " day(s) ago";
        else if (daysLeft == 0) when = "expires today";
        else if (daysLeft == 1) when = "expires tomorrow";
        else when = "expires in " + daysLeft + " days";
        return "[" + level + "] " + item.getName() + " " + when;
    }
}
