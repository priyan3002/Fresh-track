package freshtrack.service.impl;

import freshtrack.db.ItemRepository;
import freshtrack.db.WasteRepository;
import freshtrack.model.*;
import freshtrack.service.WasteService;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

public class WasteServiceImpl implements WasteService {
    private final ItemRepository items;
    private final WasteRepository wasteRepo;

    public WasteServiceImpl(ItemRepository items, WasteRepository wasteRepo) {
        this.items = items;
        this.wasteRepo = wasteRepo;
    }

    @Override
    public void markUsed(GroceryItem item) {
        item.setStatus(Status.USED);
        items.updateStatus(item);
    }

    @Override
    public WasteEntry markWasted(GroceryItem item, int wastedQty) {
        WasteEntry entry = new WasteEntry(item.getName(), item.getCategory(),
                wastedQty, item.getPrice() * wastedQty, LocalDate.now());
        wasteRepo.insert(entry);
        item.setWastedQuantity(wastedQty);
        item.setStatus(wastedQty >= item.getQuantity() ? Status.WASTED : Status.PARTIAL);
        items.updateStatus(item);
        return entry;
    }

    @Override
    public MonthlyReport monthlyReport(YearMonth month) {
        List<WasteEntry> entries = wasteRepo.findByMonth(month);
        double total = entries.stream().mapToDouble(WasteEntry::cost).sum();
        Map<Category, Double> byCategory = entries.stream().collect(
                Collectors.groupingBy(WasteEntry::category, TreeMap::new,
                        Collectors.summingDouble(WasteEntry::cost)));
        double purchased = items.totalPurchasedIn(month);
        double percent = purchased == 0 ? 0 : total * 100 / purchased;
        return new MonthlyReport(month, entries, total, byCategory, purchased, percent);
    }

    @Override
    public List<String> shoppingSuggestions() {
        List<String> tips = wasteRepo.findAll().stream()
                .collect(Collectors.groupingBy(WasteEntry::itemName, Collectors.counting()))
                .entrySet().stream()
                .filter(e -> e.getValue() >= 2)
                .map(e -> e.getKey() + " wasted " + e.getValue() + " times. Consider buying a smaller quantity.")
                .toList();
        return tips.isEmpty() ? List.of("No repeated waste yet. Keep it up!") : tips;
    }

    @Override
    public Optional<YearMonth> monthToAutoReport(LocalDate today) {
        YearMonth thisMonth = YearMonth.from(today);
        if (today.equals(thisMonth.atEndOfMonth()) && wasteRepo.markMonthReported(thisMonth)) {
            return Optional.of(thisMonth);
        }
        YearMonth previous = thisMonth.minusMonths(1);
        if (!wasteRepo.findByMonth(previous).isEmpty() && wasteRepo.markMonthReported(previous)) {
            return Optional.of(previous);
        }
        return Optional.empty();
    }
}