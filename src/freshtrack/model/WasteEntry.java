package freshtrack.model;

import java.time.LocalDate;

public record WasteEntry(String itemName, Category category, int quantity, double cost, LocalDate date) { }
