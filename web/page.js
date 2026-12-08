// Screen behaviour: send messages to the Java API and show the results.
// All parsing rules are checked in Java (ParseService).

const messages = document.getElementById("messages");
const results = document.getElementById("results");
const summary = document.getElementById("summary");
const table = document.getElementById("table");

// Parse button: send each line to POST /api/parse
document.getElementById("parseButton").addEventListener("click", async () => {
  results.innerHTML = "";
  const lines = messages.value.split("\n").filter((line) => line.trim() !== "");

  for (const line of lines) {
    const response = await fetch("/api/parse", {
      method: "POST",
      body: new URLSearchParams({ message: line }),
    });
    const result = await response.json();
    addResult(line, result);
  }
  loadTrades();
});

// Show one result line: green (parsed) or red (error + reason)
function addResult(line, result) {
  const li = document.createElement("li");
  li.className = result.ok ? "ok" : "error";
  li.textContent = result.ok ? `✅ ${line}` : `❌ ${line} → ${result.error}`;
  results.appendChild(li);
}

// Load the table + summary from GET /api/trades
async function loadTrades() {
  const response = await fetch("/api/trades");
  const data = await response.json();

  summary.textContent = `Valid: ${data.valid} / Invalid: ${data.invalid}`;
  table.innerHTML = "";
  for (const t of data.trades) {
    const row = document.createElement("tr");
    row.innerHTML = `<td></td><td class="number"></td><td></td><td class="number"></td>`;
    row.children[0].textContent = t.side;
    row.children[1].textContent = t.quantity.toLocaleString("en-US");
    row.children[2].textContent = t.instrument;
    row.children[3].textContent = t.price;
    table.appendChild(row);
  }
}

loadTrades();