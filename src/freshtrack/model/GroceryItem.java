package freshtrack.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class GroceryItem {
    private int id;
    private final String name;
    private final Category category;
    private final double price;          // per unit
    private final int quantity;
    private final LocalDate purchaseDate;
    private final LocalDate expiryDate;
    private Status status = Status.ACTIVE;
    private int wastedQuantity;

    public GroceryItem(String name, Category category, double price, int quantity,
                       LocalDate purchaseDate, LocalDate expiryDate) {
        this.name = name; this.category = category; this.price = price;
        this.quantity = quantity; this.purchaseDate = purchaseDate; this.expiryDate = expiryDate;
    }
    
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public Category getCategory() { return category; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public LocalDate getPurchaseDate() { return purchaseDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public Status getStatus() { return status; }
    public int getWastedQuantity() { return wastedQuantity; }
    public void setStatus(Status status) { this.status = status; }
    public void setWastedQuantity(int wastedQuantity) { this.wastedQuantity = wastedQuantity; }

    public long daysLeft(LocalDate today) { return ChronoUnit.DAYS.between(today, expiryDate); }
    public double totalCost() { return price * quantity; }
}
