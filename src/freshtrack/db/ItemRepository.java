package freshtrack.db;

import freshtrack.model.Category;
import freshtrack.model.GroceryItem;
import freshtrack.model.Status;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class ItemRepository {

    public void insert(GroceryItem item) {
        String sql = "INSERT INTO items (name, category, price, quantity, purchase_date, "
                + "expiry_date, status, wasted_quantity) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, item.getName());
            ps.setString(2, item.getCategory().name());
            ps.setDouble(3, item.getPrice());
            ps.setInt(4, item.getQuantity());
            ps.setDate(5, Date.valueOf(item.getPurchaseDate()));
            ps.setDate(6, Date.valueOf(item.getExpiryDate()));
            ps.setString(7, item.getStatus().name());
            ps.setInt(8, item.getWastedQuantity());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    item.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not save the item: " + e.getMessage(), e);
        }
    }

    public List<GroceryItem> findActive() {
        return query("SELECT * FROM items WHERE status = 'ACTIVE' ORDER BY expiry_date");
    }

    public void updateStatus(GroceryItem item) {
        String sql = "UPDATE items SET status = ?, wasted_quantity = ? WHERE id = ?";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, item.getStatus().name());
            ps.setInt(2, item.getWastedQuantity());
            ps.setInt(3, item.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Could not update the item: " + e.getMessage(), e);
        }
    }

    public double totalPurchasedIn(YearMonth month) {
        String sql = "SELECT COALESCE(SUM(price * quantity), 0) FROM items "
                + "WHERE purchase_date BETWEEN ? AND ?";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(month.atDay(1)));
            ps.setDate(2, Date.valueOf(month.atEndOfMonth()));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read purchases: " + e.getMessage(), e);
        }
    }

    private List<GroceryItem> query(String sql) {
        List<GroceryItem> items = new ArrayList<>();
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                items.add(map(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read items: " + e.getMessage(), e);
        }
        return items;
    }

    private GroceryItem map(ResultSet rs) throws SQLException {
        GroceryItem item = new GroceryItem(
                rs.getString("name"),
                Category.valueOf(rs.getString("category")),
                rs.getDouble("price"),
                rs.getInt("quantity"),
                rs.getDate("purchase_date").toLocalDate(),
                rs.getDate("expiry_date").toLocalDate());
        item.setId(rs.getInt("id"));
        item.setStatus(Status.valueOf(rs.getString("status")));
        item.setWastedQuantity(rs.getInt("wasted_quantity"));
        return item;
    }
}