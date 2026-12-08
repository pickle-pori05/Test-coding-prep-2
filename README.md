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
       - must be a whole number, 0 < quantity ≤ 999,999,999
     - instrument → uppercase
     - price → must be > 0 (no upper limit)
     → Add the trade to the table and update the valid / invalid count.
  4. If invalid → show the reason + "It was sent to AI analysis."
  
- **Components:**
  - Message input box (input)
  - Table (output): side, quantity, instrument, price
  - Pop-up: success / error

## 4. Test cases
| ID | Case | Input | Expected | Result |
|----|------|-------|----------|--------|

## 5. How to run / How to test

## 6. Build log (AI + my changes)

## 7. Not done / Next steps