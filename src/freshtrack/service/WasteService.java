package freshtrack.service;

import freshtrack.model.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

public interface WasteService {
    void markUsed(GroceryItem item);
    /** wastedQty == item quantity means fully wasted; less means partly wasted. Cost = price * wastedQty. */
    WasteEntry markWasted(GroceryItem item, int wastedQty);
    MonthlyReport monthlyReport(YearMonth month);
    List<String> shoppingSuggestions();
    /** Month that should be reported automatically today (month end, or a missed month); marks it as shown. */
    Optional<YearMonth> monthToAutoReport(LocalDate today);
}
