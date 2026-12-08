package src;
import java.math.BigDecimal;

// One parsed trade (README: Design → Data)
public class Trade {
    private final String side;          // "BUY" or "SELL"
    private final long quantity;        // full number, e.g. 10m → 10000000
    private final String instrument;    // uppercase, e.g. "EURUSD"
    private final BigDecimal price;     // exact decimal, e.g. 1.0850

    public Trade(String side, long quantity, String instrument, BigDecimal price) {
        this.side = side;
        this.quantity = quantity;
        this.instrument = instrument;
        this.price = price;
    }

    public String getSide() { return side; }
    public long getQuantity() { return quantity; }
    public String getInstrument() { return instrument; }
    public BigDecimal getPrice() { return price; }

    // One table row: side | quantity | instrument | price
    @Override
    public String toString() {
        return String.format("%-4s | %,13d | %-8s | %s", side, quantity, instrument, price.toPlainString());
    }
}