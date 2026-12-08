# Trader Chat Parser
A small app that parses traders' chat messages into structured trade data.

## 1. Requirements
- Build a page that parses chat messages into table data.

### Input examples
```text
Buy 10m EURUSD @ 1.0850
sell 5k AAPL at 190.2
BUY 2.5m GBPUSD @1.2710
Sell 300 TSLA at 245
hello how are you
buy EURUSD @ 1.08
```

### Must
- Parse a message into: side (BUY / SELL), quantity, instrument, price.
- Accept any case: buy, Buy, BUY.
- Quantity with k (thousand) and m (million): 10m → 10,000,000 · 5k → 5,000 · 2.5m → 2,500,000.
- Price after @ or at, with or without a space (@1.2710).
- Invalid messages → a clear error, never a crash.

### Nice to have
- Parse a list of messages → summary: number of valid / invalid messages.
- A small UI or command-line input.

## 2. Assumptions
- A valid message follows this structure (after replacing "@" with " at "):
  `<side> <quantity> <instrument> at <price>` → 5 parts separated by spaces (extra spaces are ignored).
  - side: "buy" or "sell" (any case)
  - quantity: a number (decimals allowed), with an optional "k" or "m" (e.g. 300, 5k, 2.5m)
  - instrument: letters only (e.g. EURUSD, AAPL)
  - price: a positive decimal number (e.g. 1.0850, 245)
- k = 1,000 and m = 1,000,000.
- The maximum quantity is 999,999,999.
- If a message is invalid, the app shows a message saying it was sent to AI analysis.
  (The AI part is outside this application.)

## 3. Design
- **Data:** Trade
  - side: String ("BUY" / "SELL")
  - quantity: long
  - instrument: String (uppercase)
  - price: BigDecimal (exact decimals)
- **Logic:** ParseService.parse(message) → Trade, or an error
  1. Replace "@" with " at ", then split by spaces.
  2. Validate the structure (5 parts, in the order above).
  3. If valid, convert:
     - side → "BUY" / "SELL"
     - quantity → full number (k → × 1,000, m → × 1,000,000)
       - must be a whole number,    
     - instrument → uppercase
     - price → must be > 0 (no upper limit)
     → Add the trade to the table and update the valid / invalid count.
  4. If invalid → show the reason + "It was sent to AI analysis."

- **Components:**
  - Message input box (input)
  - Table (output): side, quantity, instrument, price
  - Pop-up: success / error

## 4. Test cases
| ID | Category | Case | Input | Expected | Result |
|----|----------|------|-------|----------|--------|
| T01 | Normal | Good message | `Buy 10m EURUSD @ 1.0850` | BUY, 10000000, EURUSD, 1.0850 | |
| T02 | Normal | Decimal price | `buy 1 EURUSD at 1.1` | BUY, 1, EURUSD, 1.1 | |
| T03 | Variation | Lower / mixed case | `sell 5k aapl at 190.2` | SELL, 5000, AAPL, 190.2 | |
| T04 | Variation | k → thousand | `Sell 5k AAPL at 190.2` | quantity 5000 | |
| T05 | Variation | m + decimal | `BUY 2.5m GBPUSD @1.2710` | quantity 2500000 | |
| T06 | Variation | @ without space | `BUY 2.5m GBPUSD @1.2710` | price 1.2710 | |
| T07 | Variation | at instead of @ | `Sell 300 TSLA at 245` | SELL, 300, TSLA, 245 | |
| T08 | Boundary | Quantity min (valid) | `buy 1 EURUSD at 1.1` | quantity 1 | |
| T09 | Boundary | Quantity min (invalid) | `buy 0 EURUSD at 1.1` | Error: quantity | |
| T10 | Boundary | Quantity max (valid) | `buy 999999999 EURUSD at 1.1` | quantity 999999999 | |
| T11 | Boundary | Quantity max (invalid) | `buy 1000000000 EURUSD at 1.1` | Error: quantity | |
| T12 | Boundary | Max via suffix | `buy 1000m EURUSD at 1.1` | Error: quantity | |
| T13 | Boundary | Price min (valid) | `buy 10m EURUSD at 1` | price 1 | |
| T14 | Boundary | Price min (invalid) | `buy 10m EURUSD at 0` | Error: price | |
| T15 | Boundary | Price, no upper limit | `buy 10m EURUSD at 10000000` | price 10000000 | |
| T16 | Error | Only 3 parts | `buy EURUSD 1.1` | Error: format | |
| T17 | Error | Quantity missing | `buy EURUSD @ 1.08` | Error: format | |
| T18 | Error | No @ or at | `buy 10m EURUSD 1.1 now` | Error: @ / at | |
| T19 | Error | Not a whole number | `buy 1.2345k EURUSD at 1.1` | Error: quantity | |
| T20 | Error | Wrong side | `hold 10m EURUSD at 1.1` | Error: side | |
| T21 | Error | Wrong instrument | `buy 10m EUR1 at 1.1` | Error: instrument | |
| T22 | Error | Wrong price | `buy 10m EURUSD at abc` | Error: price | |
| T23 | Error | Empty message | *(empty)* | Error: empty | |
| T24 | Error | Random text | `hello how are you` | Error: format | |


### How to run
1. Open the project folder in VS Code.
2. Open `src/ParseApplication.java` and click **Run** above `main`.
3. Open http://localhost:8080 in your browser.
4. Type messages (one per line) and click **Parse**.

If you see "Address already in use", stop the old server first:

```bash
lsof -ti :8080 | xargs kill
```

### How to test
1. Open the Testing panel (flask icon) in VS Code.
2. Click **Run All Tests**.
3. All 24 tests (T01–T24) should pass. Each test name matches an ID in "4. Test cases"

