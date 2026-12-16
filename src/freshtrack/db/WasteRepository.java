package freshtrack.db;

import freshtrack.model.Category;
import freshtrack.model.WasteEntry;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class WasteRepository {

    public void insert(WasteEntry w) {
        String sql = "INSERT INTO waste_log (item_name, category, quantity, cost, waste_date) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, w.itemName());
            ps.setString(2, w.category().name());
            ps.setInt(3, w.quantity());
            ps.setDouble(4, w.cost());
            ps.setDate(5, Date.valueOf(w.date()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Could not save the waste record: " + e.getMessage(), e);
        }
    }

    public List<WasteEntry> findAll() {
        return read("SELECT * FROM waste_log ORDER BY waste_date", null);
    }

    public List<WasteEntry> findByMonth(YearMonth month) {
        return read("SELECT * FROM waste_log WHERE waste_date BETWEEN ? AND ? ORDER BY waste_date", month);
    }

    public boolean markMonthReported(YearMonth month) {
        String sql = "INSERT IGNORE INTO reported_months (month_value) VALUES (?)";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, month.toString());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DatabaseException("Could not save the report month: " + e.getMessage(), e);
        }
    }

    private List<WasteEntry> read(String sql, YearMonth month) {
        List<WasteEntry> list = new ArrayList<>();
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (month != null) {
                ps.setDate(1, Date.valueOf(month.atDay(1)));
                ps.setDate(2, Date.valueOf(month.atEndOfMonth()));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new WasteEntry(
                            rs.getString("item_name"),
                            Category.valueOf(rs.getString("category")),
                            rs.getInt("quantity"),
                            rs.getDouble("cost"),
                            rs.getDate("waste_date").toLocalDate()));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read waste records: " + e.getMessage(), e);
        }
        return list;
    }
}
