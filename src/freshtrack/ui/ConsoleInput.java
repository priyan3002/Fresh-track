package freshtrack.ui;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/** All keyboard input with validation and re-asking. Throws NoSuchElementException if input ends. */
public class ConsoleInput {
    private final Scanner sc = new Scanner(System.in);

    public String readLine(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    public String readNonEmpty(String prompt) {
        while (true) {
            String s = readLine(prompt);
            if (!s.isEmpty()) return s;
            System.out.println("  Input cannot be empty.");
        }
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {
            try {
                int v = Integer.parseInt(readLine(prompt));
                if (v >= min && v <= max) return v;
            } catch (NumberFormatException ignored) { }
            System.out.printf("  Please enter a whole number between %d and %d.%n", min, max);
        }
    }

    public double readPositiveDouble(String prompt) {
        while (true) {
            try {
                double v = Double.parseDouble(readLine(prompt));
                if (v > 0) return v;
            } catch (NumberFormatException ignored) { }
            System.out.println("  Please enter a number greater than 0.");
        }
    }

    /** Returns null if the user presses Enter and allowBlank is true. */
    public LocalDate readDate(String prompt, boolean allowBlank) {
        while (true) {
            String s = readLine(prompt);
            if (s.isEmpty() && allowBlank) return null;
            try {
                return LocalDate.parse(s);
            } catch (DateTimeParseException e) {
                System.out.println("  Invalid date. Use yyyy-MM-dd, e.g. 2026-12-20.");
            }
        }
    }

    /** Returns null on blank input (meaning "current month"). */
    public YearMonth readOptionalMonth(String prompt) {
        while (true) {
            String s = readLine(prompt);
            if (s.isEmpty()) return null;
            try {
                return YearMonth.parse(s);
            } catch (DateTimeParseException e) {
                System.out.println("  Invalid month. Use yyyy-MM, e.g. 2026-11.");
            }
        }
    }

    public boolean confirm(String prompt) {
        while (true) {
            String s = readLine(prompt + " (y/n): ").toLowerCase();
            if (s.equals("y") || s.equals("yes")) return true;
            if (s.equals("n") || s.equals("no")) return false;
            System.out.println("  Please type y or n.");
        }
    }
}
