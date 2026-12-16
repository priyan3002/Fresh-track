package freshtrack.service.impl;

import freshtrack.db.ItemRepository;
import freshtrack.model.*;
import freshtrack.service.InventoryService;
import freshtrack.util.InvalidExpiryDateException;
import java.time.LocalDate;
import java.util.*;

public class InventoryServiceImpl implements InventoryService {
    private final ItemRepository repo;

    public InventoryServiceImpl(ItemRepository repo) {
        this.repo = repo;
    }

    @Override
    public GroceryItem addItem(String name, Category category, double price, int quantity, LocalDate expiry) {
        if (name.length() > 100) {
            throw new IllegalArgumentException("Item name must be 100 characters or less.");
        }
        if (price <= 0 || quantity <= 0) {
            throw new IllegalArgumentException("Price and quantity must be positive.");
        }
        if (expiry.isBefore(LocalDate.now())) {
            throw new InvalidExpiryDateException("Expiry date cannot be in the past.");
        }
        GroceryItem item = new GroceryItem(name, category, price, quantity, LocalDate.now(), expiry);
        repo.insert(item);
        return item;
    }

    @Override
    public List<GroceryItem> getActiveItems() {
        return repo.findActive();
    }

    @Override
    public List<GroceryItem> getExpiredActiveItems() {
        LocalDate today = LocalDate.now();
        return repo.findActive().stream().filter(i -> i.daysLeft(today) < 0).toList();
    }

    @Override
    public List<GroceryItem> getUseFirstList() {
        LocalDate today = LocalDate.now();
        PriorityQueue<GroceryItem> queue = new PriorityQueue<>(Comparator.comparing(GroceryItem::getExpiryDate));
        repo.findActive().stream().filter(i -> i.daysLeft(today) >= 0).forEach(queue::add);
        List<GroceryItem> result = new ArrayList<>();
        while (!queue.isEmpty()) {
            result.add(queue.poll());
        }
        return result;
    }
}