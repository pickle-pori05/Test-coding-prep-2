package src;
import java.math.BigDecimal;

// Main logic (README: Design → Logic)
// Turn one chat message into a Trade, or throw an error with a clear reason.
public class ParseService {
    private static final long MAX_QUANTITY = 999_999_999L;
    private static final String NUMBER = "\\d+(\\.\\d+)?";   // 300, 2.5, 1.0850

    public Trade parse(String message) {
        // 0. Empty message
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Empty message.");
        }

        // 1. Replace "@" with " at ", then split by spaces (extra spaces ignored)
        String[] parts = message.replace("@", " at ").trim().split("\\s+");

        // 2. Validate the structure: <side> <quantity> <instrument> at <price> → 5 parts
        if (parts.length != 5) {
            throw new IllegalArgumentException(
                "Wrong format. Expected: <side> <quantity> <instrument> @ <price>.");
        }

        // 3. Convert each part (each method throws an error if the part is invalid)
        String side = parseSide(parts[0]);
        long quantity = parseQuantity(parts[1]);
        String instrument = parseInstrument(parts[2]);
        if (!parts[3].equalsIgnoreCase("at")) {
            throw new IllegalArgumentException("Price must come after @ or at.");
        }
        BigDecimal price = parsePrice(parts[4]);

        return new Trade(side, quantity, instrument, price);
    }

    // side → "BUY" / "SELL" (any case accepted)
    private String parseSide(String text) {
        String side = text.toUpperCase();
        if (!side.equals("BUY") && !side.equals("SELL")) {
            throw new IllegalArgumentException("Side must be BUY or SELL.");
        }
        return side;
    }

    // quantity → full number (k → × 1,000, m → × 1,000,000)
    // must be a whole number, 0 < quantity ≤ 999,999,999
    private long parseQuantity(String text) {
        String number = text.toLowerCase();
        BigDecimal multiplier = BigDecimal.ONE;
        if (number.endsWith("k")) {
            multiplier = new BigDecimal("1000");
            number = number.substring(0, number.length() - 1);
        } else if (number.endsWith("m")) {
            multiplier = new BigDecimal("1000000");
            number = number.substring(0, number.length() - 1);
        }
        if (!number.matches(NUMBER)) {
            throw new IllegalArgumentException("Invalid quantity: " + text);
        }

        BigDecimal value = new BigDecimal(number).multiply(multiplier);
        if (value.stripTrailingZeros().scale() > 0) {          // e.g. 1.2345k = 1234.5
            throw new IllegalArgumentException("Quantity must be a whole number: " + text);
        }
        if (value.signum() <= 0 || value.compareTo(BigDecimal.valueOf(MAX_QUANTITY)) > 0) {
            throw new IllegalArgumentException("Quantity must be between 1 and 999,999,999.");
        }
        return value.longValueExact();
    }

    // instrument → uppercase (letters only)
    private String parseInstrument(String text) {
        if (!text.matches("[A-Za-z]+")) {
            throw new IllegalArgumentException("Invalid instrument: " + text);
        }
        return text.toUpperCase();
    }

    // price → must be > 0 (no upper limit)
    private BigDecimal parsePrice(String text) {
        if (!text.matches(NUMBER)) {
            throw new IllegalArgumentException("Invalid price: " + text);
        }
        BigDecimal price = new BigDecimal(text);
        if (price.signum() <= 0) {
            throw new IllegalArgumentException("Price must be greater than 0.");
        }
        return price;
    }
}