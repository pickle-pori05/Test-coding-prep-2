import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// Command-line version (to check quickly without the browser).
// Run ▶, type a message in the terminal and press Enter. Type "exit" to quit.
public class ParseCli {
    public static void main(String[] args) {
        ParseService service = new ParseService();
        List<Trade> trades = new ArrayList<>();
        int invalid = 0;

        // try-with-resources: the Scanner is closed automatically (no "resource leak" warning)
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("Type a trade message (or 'exit'):");

            while (scanner.hasNextLine()) {
                String message = scanner.nextLine();
                if (message.equalsIgnoreCase("exit")) break;

                try {
                    trades.add(service.parse(message));
                    System.out.println("✅ Parsed.");
                } catch (IllegalArgumentException e) {
                    invalid++;
                    System.out.println("❌ " + e.getMessage() + " It was sent to AI analysis.");
                }
                printTable(trades, invalid);
            }
        }
    }

    // Output: table of valid trades + summary (valid / invalid)
    private static void printTable(List<Trade> trades, int invalid) {
        System.out.println("SIDE |      QUANTITY | INSTR    | PRICE");
        for (Trade t : trades) {
            System.out.println(t);
        }
        System.out.println("Valid: " + trades.size() + " / Invalid: " + invalid);
        System.out.println();
    }
}