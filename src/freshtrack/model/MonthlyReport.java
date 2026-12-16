package freshtrack.model;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;

public record MonthlyReport(YearMonth month, List<WasteEntry> entries, double totalWaste,
                            Map<Category, Double> wasteByCategory, double totalPurchased,
                            double wastePercent) { }
