package freshtrack.ui;

import freshtrack.model.*;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

/** All printing: banner, menu, tables, reports. */
public class ConsoleOutput {
    private static final String LINE = "=".repeat(64);
    private static final String THIN = "-".repeat(64);

    public void banner() {
        System.out.println(LINE);
        System.out.println("   FreshTrack - Grocery Expiry & Waste Manager");
        System.out.println(LINE);
    }

    public void menu() {
        System.out.println();
        System.out.println("---------------- MAIN MENU ----------------");
        System.out.println(" 1. Add grocery item");
        System.out.println(" 2. View inventory (sorted by expiry)");
        System.out.println(" 3. Today's alerts");
        System.out.println(" 4. Resolve expired items (used / wasted)");
        System.out.println(" 5. Use-first list");
        System.out.println(" 6. Monthly waste report");
        System.out.println(" 7. Shopping suggestions");
        System.out.println(" 8. Exit");
        System.out.println("-------------------------------------------");
    }

    public void heading(String title) {
        System.out.println();
        System.out.println(THIN);
        System.out.println(" " + title);
        System.out.println(THIN);
    }

    public void info(String msg) { System.out.println(msg); }
    public void error(String msg) { System.out.println("  ! " + msg); }

    public String money(double amount) { return String.format("Rs.%.2f", amount); }

    public void inventoryTable(List<GroceryItem> items, LocalDate today) {
        if (items.isEmpty()) { info("No active items. Add some with option 1."); return; }
        System.out.printf("%-3s %-16s %-11s %3s %9s %-11s %5s  %-8s%n",
                "No", "Item", "Category", "Qty", "Price", "Expiry", "Days", "Level");
        System.out.println(THIN);
        int i = 1;
        for (GroceryItem it : items) {
            long d = it.daysLeft(today);
            System.out.printf("%-3d %-16s %-11s %3d %9s %-11s %5d  %-8s%n", i++,
                    trim(it.getName(), 16), trim(it.getCategory().getLabel(), 11), it.getQuantity(),
                    money(it.getPrice()), it.getExpiryDate(), d, AlertLevel.fromDaysLeft(d));
        }
    }

    public void useFirstList(List<GroceryItem> items, LocalDate today) {
        if (items.isEmpty()) { info("Nothing to use first (no unexpired items)."); return; }
        int i = 1;
        for (GroceryItem it : items) {
            long d = it.daysLeft(today);
            String when = d == 0 ? "today" : d == 1 ? "tomorrow" : "in " + d + " days";
            System.out.printf(" %d. %-16s x%-3d expires %s (%s)%n", i++, it.getName(), it.getQuantity(), it.getExpiryDate(), when);
        }
    }

    public void monthlyReport(MonthlyReport r) {
        String monthName = r.month().getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + r.month().getYear();
        heading("WASTE REPORT - " + monthName);
        if (r.entries().isEmpty()) {
            info("No waste recorded this month.");
        } else {
            System.out.printf("%-16s %-11s %3s %10s  %-10s%n", "Item", "Category", "Qty", "Cost", "Date");
            System.out.println(THIN);
            for (WasteEntry w : r.entries()) {
                System.out.printf("%-16s %-11s %3d %10s  %-10s%n", trim(w.itemName(), 16),
                        trim(w.category().getLabel(), 11), w.quantity(), money(w.cost()), w.date());
            }
            System.out.println(THIN);
            System.out.println("Waste by category:");
            r.wasteByCategory().forEach((c, v) -> System.out.printf("   %-12s %10s%n", c.getLabel(), money(v)));
        }
        System.out.println(THIN);
        System.out.printf(" TOTAL WASTED MONEY : %s%n", money(r.totalWaste()));
        System.out.printf(" Total purchased    : %s%n", money(r.totalPurchased()));
        System.out.printf(" Waste percentage   : %.1f%%%n", r.wastePercent());
        System.out.println(THIN);
    }

    private String trim(String s, int max) { return s.length() <= max ? s : s.substring(0, max - 1) + "."; }
}
