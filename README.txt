FreshTrack - console front end

Compile:  javac -d out $(find src -name '*.java')      (Windows: dir /s /b src\*.java > files.txt, then javac -d out @files.txt)
Run demo: java -cp out freshtrack.demo.DemoMain
Needs JDK 17 or newer.

ui/        ConsoleUI (menu loop + 8 handlers), ConsoleInput, ConsoleOutput, ConsoleNotifier  <- the front end
model/     GroceryItem, Category, Status, AlertLevel, Alert, WasteEntry, MonthlyReport
service/   InventoryService, AlertService, WasteService, Notifier  <- contracts your backend implements
demo/      DemoMain: in-memory backend with sample data (replace with real services + file storage)
