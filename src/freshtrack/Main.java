package freshtrack;

import freshtrack.db.Database;
import freshtrack.db.ItemRepository;
import freshtrack.db.WasteRepository;
import freshtrack.service.impl.AlertServiceImpl;
import freshtrack.service.impl.InventoryServiceImpl;

import freshtrack.service.impl.WasteServiceImpl;
import freshtrack.ui.ConsoleNotifier;
import freshtrack.ui.ConsoleUI;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
                try {
            Database.getConnection().close();
            System.out.println("Connected to the database.");
        } catch (SQLException e) {
            System.out.println("Cannot connect to the database: " + e.getMessage());
            System.out.println("Check that MySQL is running and the password in Database.java is correct.");
            return;
        }

        ItemRepository itemRepo = new ItemRepository();
        WasteRepository wasteRepo = new WasteRepository();

        ConsoleUI ui = new ConsoleUI(
                new InventoryServiceImpl(itemRepo),
                new AlertServiceImpl(itemRepo),
                new WasteServiceImpl(itemRepo, wasteRepo),
                new ConsoleNotifier(),
                () -> { }   // nothing to save on exit: the database saves every change immediately
        );
        ui.run();
    }
}