package freshtrack.model;

/** Grocery categories with a default shelf life (days) used to suggest an expiry date. */
public enum Category {
    DAIRY("Dairy", 5), BAKERY("Bakery", 3), FRUITS("Fruits", 7), VEGETABLES("Vegetables", 7),
    MEAT_FISH("Meat/Fish", 3), GRAINS("Grains", 180), BEVERAGES("Beverages", 30),
    SNACKS("Snacks", 60), OTHER("Other", 14);

    private final String label;
    private final int defaultShelfLifeDays;

    Category(String label, int defaultShelfLifeDays) {
        this.label = label;
        this.defaultShelfLifeDays = defaultShelfLifeDays;
    }
    public String getLabel() { return label; }
    public int getDefaultShelfLifeDays() { return defaultShelfLifeDays; }
    @Override public String toString() { return label; }
}
