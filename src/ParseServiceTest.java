package src;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// JUnit tests based on README "4. Test cases" (T01–T24)
class ParseServiceTest {
    private ParseService service;

    @BeforeEach
    void setUp() {
        service = new ParseService();
    }

    // ---------- helpers ----------

    // Check all 4 values of a parsed trade
    private void assertTrade(String message, String side, long quantity, String instrument, String price) {
        Trade t = service.parse(message);
        assertEquals(side, t.getSide());
        assertEquals(quantity, t.getQuantity());
        assertEquals(instrument, t.getInstrument());
        assertEquals(new BigDecimal(price), t.getPrice());
    }

    // Check that the message is refused, and the error mentions the expected keyword
    private void assertError(String message, String keyword) {
        Exception e = assertThrows(IllegalArgumentException.class, () -> service.parse(message));
        assertTrue(e.getMessage().toLowerCase().contains(keyword.toLowerCase()),
                "Expected an error about '" + keyword + "' but got: " + e.getMessage());
    }

    // ---------- Normal ----------

    @Test
    void t01_goodMessage() {
        assertTrade("Buy 10m EURUSD @ 1.0850", "BUY", 10_000_000, "EURUSD", "1.0850");
    }

    @Test
    void t02_decimalPrice() {
        assertTrade("buy 1 EURUSD at 1.1", "BUY", 1, "EURUSD", "1.1");
    }

    // ---------- Variation ----------

    @Test
    void t03_lowerAndMixedCase() {
        assertTrade("sell 5k aapl at 190.2", "SELL", 5_000, "AAPL", "190.2");
    }

    @Test
    void t04_kMeansThousand() {
        assertEquals(5_000, service.parse("Sell 5k AAPL at 190.2").getQuantity());
    }

    @Test
    void t05_mWithDecimal() {
        assertEquals(2_500_000, service.parse("BUY 2.5m GBPUSD @1.2710").getQuantity());
    }

    @Test
    void t06_atSignWithoutSpace() {
        assertEquals(new BigDecimal("1.2710"), service.parse("BUY 2.5m GBPUSD @1.2710").getPrice());
    }

    @Test
    void t07_atInsteadOfAtSign() {
        assertTrade("Sell 300 TSLA at 245", "SELL", 300, "TSLA", "245");
    }

    // ---------- Boundary ----------

    @Test
    void t08_quantityMinValid() {
        assertEquals(1, service.parse("buy 1 EURUSD at 1.1").getQuantity());
    }

    @Test
    void t09_quantityMinInvalid() {
        assertError("buy 0 EURUSD at 1.1", "quantity");
    }

    @Test
    void t10_quantityMaxValid() {
        assertEquals(999_999_999, service.parse("buy 999999999 EURUSD at 1.1").getQuantity());
    }

    @Test
    void t11_quantityMaxInvalid() {
        assertError("buy 1000000000 EURUSD at 1.1", "quantity");
    }

    @Test
    void t12_maxViaSuffix() {
        assertError("buy 1000m EURUSD at 1.1", "quantity");
    }

    @Test
    void t13_priceMinValid() {
        assertEquals(new BigDecimal("1"), service.parse("buy 10m EURUSD at 1").getPrice());
    }

    @Test
    void t14_priceMinInvalid() {
        assertError("buy 10m EURUSD at 0", "price");
    }

    @Test
    void t15_priceNoUpperLimit() {
        assertEquals(new BigDecimal("10000000"), service.parse("buy 10m EURUSD at 10000000").getPrice());
    }

    // ---------- Error ----------

    @Test
    void t16_onlyThreeParts() {
        assertError("buy EURUSD 1.1", "format");
    }

    @Test
    void t17_quantityMissing() {
        assertError("buy EURUSD @ 1.08", "format");
    }

    @Test
    void t18_noAtSignOrAt() {
        assertError("buy 10m EURUSD for 1.1", "@ or at");   // 5 parts, but "for" instead of @/at
    }

    @Test
    void t19_notAWholeNumber() {
        assertError("buy 1.2345k EURUSD at 1.1", "quantity");
    }

    @Test
    void t20_wrongSide() {
        assertError("hold 10m EURUSD at 1.1", "side");
    }

    @Test
    void t21_wrongInstrument() {
        assertError("buy 10m EUR1 at 1.1", "instrument");
    }

    @Test
    void t22_wrongPrice() {
        assertError("buy 10m EURUSD at abc", "price");
    }

    @Test
    void t23_emptyMessage() {
        assertError("", "empty");
    }

    @Test
    void t24_randomText() {
        assertError("hello how are you", "format");
    }
}