package freshtrack.ui;

import freshtrack.model.*;
import freshtrack.service.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.NoSuchElementException;

/** The complete console front end: menu loop and one handler per menu option. */
public class ConsoleUI {
    private final InventoryService inventory;
    private final AlertService alerts;
    private final WasteService waste;
    private final Notifier notifier;
    private final Runnable onExit;          // e.g. save data to file
    private final ConsoleInput in = new ConsoleInput();
    private final ConsoleOutput out = new ConsoleOutput();

    public ConsoleUI(InventoryService inventory, AlertService alerts, WasteService waste,
                     Notifier notifier, Runnable onExit) {
        this.inventory = inventory; this.alerts = alerts; this.waste = waste;
        this.notifier = notifier; this.onExit = onExit;
    }

    public void run() {
        out.banner();
        alerts.start(notifier);
        try {
            startupChecks();
            boolean running = true;
            while (running) {
                showAttentionLine();
                out.menu();
                int choice = in.readInt("Enter choice (1-8): ", 1, 8);
                switch (choice) {
                    case 1 -> addItem();
                    case 2 -> viewInventory();
                    case 3 -> showAlerts();
                    case 4 -> resolveExpired();
                    case 5 -> useFirst();
                    case 6 -> monthlyReport();
                    case 7 -> shoppingSuggestions();
                    case 8 -> running = false;
                }
            }
        } catch (NoSuchElementException endOfInput) {
            out.info("\nInput closed.");
        } finally {
            alerts.stop();
            onExit.run();
            out.info("Data saved. Goodbye!");
        }
    }

    // ---------- startup ----------
    private void startupChecks() {
        List<Alert> due = attentionAlerts();
        if (!due.isEmpty()) {
            out.heading("ALERTS");
            due.forEach(a -> notifier.send(a.message()));
        }
        waste.monthToAutoReport(LocalDate.now()).ifPresent(m -> {
            out.info("\nMonth-end report is ready:");
            out.monthlyReport(waste.monthlyReport(m));
        });
    }

    private void showAttentionLine() {
        int n = attentionAlerts().size();
        if (n > 0) out.info("\n* " + n + " item(s) need attention (expired or expiring within 7 days). See option 3.");
    }

    private List<Alert> attentionAlerts() {
        return alerts.checkAlerts().stream().filter(a -> a.level() != AlertLevel.FRESH).toList();
    }

    // ---------- 1. add ----------
    private void addItem() {
        out.heading("ADD GROCERY ITEM");
        String name = in.readNonEmpty("Item name: ");
        Category[] cats = Category.values();
        for (int i = 0; i < cats.length; i++) System.out.printf("  %d. %s%n", i + 1, cats[i].getLabel());
        Category cat = cats[in.readInt("Category (1-" + cats.length + "): ", 1, cats.length) - 1];
        double price = in.readPositiveDouble("Price per unit (Rs.): ");
        int qty = in.readInt("Quantity: ", 1, 100000);

        LocalDate today = LocalDate.now();
        LocalDate expiry = in.readDate("Expiry date (yyyy-MM-dd, Enter to get a suggestion): ", true);
        if (expiry == null) {
            LocalDate suggested = today.plusDays(cat.getDefaultShelfLifeDays());
            if (in.confirm("Suggested expiry for " + cat.getLabel() + " is " + suggested + ". Use it?")) {
                expiry = suggested;
            } else {
                expiry = in.readDate("Expiry date (yyyy-MM-dd): ", false);
            }
        }
        while (expiry.isBefore(today)) {
            out.error("Expiry date cannot be in the past.");
            expiry = in.readDate("Expiry date (yyyy-MM-dd): ", false);
        }
        try {
            GroceryItem item = inventory.addItem(name, cat, price, qty, expiry);
            out.info("Added: " + item.getName() + " x" + qty + " @ " + out.money(price) + ", expires " + expiry + ".");
        } catch (IllegalArgumentException e) {
            out.error(e.getMessage());
        }
    }

    // ---------- 2. inventory ----------
    private void viewInventory() {
        out.heading("INVENTORY (soonest expiry first)");
        out.inventoryTable(inventory.getActiveItems(), LocalDate.now());
    }

    // ---------- 3. alerts ----------
    private void showAlerts() {
        out.heading("TODAY'S ALERTS");
        List<Alert> due = attentionAlerts();
        if (due.isEmpty()) out.info("No alerts. Everything is fresh for the next 7 days.");
        else due.forEach(a -> out.info(a.message()));
    }

    // ---------- 4. resolve expired ----------
    private void resolveExpired() {
        out.heading("RESOLVE EXPIRED ITEMS");
        List<GroceryItem> expired = inventory.getExpiredActiveItems();
        if (expired.isEmpty()) { out.info("No expired items waiting for a decision."); return; }
        LocalDate today = LocalDate.now();
        for (GroceryItem it : expired) {
            System.out.printf("%n%s (expired %d day(s) ago) - %d x %s%n",
                    it.getName(), -it.daysLeft(today), it.getQuantity(), out.money(it.getPrice()));
            System.out.println("  1. Used   2. Wasted   3. Partly wasted   4. Decide later");
            int c = in.readInt("Choice (1-4): ", 1, 4);
            switch (c) {
                case 1 -> { waste.markUsed(it); out.info("Marked as used."); }
                case 2 -> recordWaste(waste.markWasted(it, it.getQuantity()));
                case 3 -> {
                    if (it.getQuantity() < 2) {
                        out.info("Only 1 unit - choose Used or Wasted. Skipped for now.");
                    } else {
                        int q = in.readInt("How many units were wasted (1-" + (it.getQuantity() - 1) + "): ", 1, it.getQuantity() - 1);
                        recordWaste(waste.markWasted(it, q));
                    }
                }
                default -> out.info("Skipped.");
            }
        }
    }

    private void recordWaste(WasteEntry e) {
        out.info(out.money(e.cost()) + " recorded as waste for " + e.itemName() + " (" + e.quantity() + " unit(s)).");
    }

    // ---------- 5. use first ----------
    private void useFirst() {
        out.heading("USE-FIRST LIST");
        out.useFirstList(inventory.getUseFirstList(), LocalDate.now());
    }

    // ---------- 6. monthly report ----------
    private void monthlyReport() {
        YearMonth m = in.readOptionalMonth("Month (yyyy-MM) or Enter for current month: ");
        out.monthlyReport(waste.monthlyReport(m == null ? YearMonth.now() : m));
    }

    // ---------- 7. suggestions ----------
    private void shoppingSuggestions() {
        out.heading("SHOPPING SUGGESTIONS");
        waste.shoppingSuggestions().forEach(s -> out.info(" - " + s));
    }
}
