package freshtrack.service;

import freshtrack.model.Category;
import freshtrack.model.GroceryItem;
import java.time.LocalDate;
import java.util.List;

public interface InventoryService {
    /** Throws IllegalArgumentException for invalid price, quantity or date. */
    GroceryItem addItem(String name, Category category, double price, int quantity, LocalDate expiry);
    /** ACTIVE items sorted by expiry date (soonest first). */
    List<GroceryItem> getActiveItems();
    /** ACTIVE items whose expiry date has passed. */
    List<GroceryItem> getExpiredActiveItems();
    /** Non-expired ACTIVE items, soonest expiry first (PriorityQueue order). */
    List<GroceryItem> getUseFirstList();
}
