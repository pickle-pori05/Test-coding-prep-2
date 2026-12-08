import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// Start the app here (Run ▶). Then open http://localhost:8080
// Controller: each route reads the input, calls ParseService, returns JSON.
// All parsing rules stay in ParseService.
public class ParseApplication {
    private static final ParseService service = new ParseService();
    private static final List<Trade> trades = new ArrayList<>();   // stored in memory
    private static int invalidCount = 0;

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Screen: page.html, page.css, page.js from the web/ folder
        server.createContext("/", HttpHelper::sendStaticFile);

        // API 1: parse one message
        server.createContext("/api/parse", ex -> {
            Map<String, String> p = HttpHelper.readParams(ex);
            String message = p.get("message");
            try {
                Trade t = service.parse(message);
                trades.add(t);
                HttpHelper.sendJson(ex, "{\"ok\":true}");
            } catch (IllegalArgumentException e) {
                invalidCount++;
                HttpHelper.sendJson(ex, "{\"ok\":false,\"error\":\""
                        + HttpHelper.escape(e.getMessage()) + " It was sent to AI analysis.\"}");
            }
        });

        // API 2: get the table + summary
        server.createContext("/api/trades", ex -> HttpHelper.sendJson(ex, toJson()));

        server.start();
        System.out.println("Open http://localhost:8080 in your browser");
    }

    // {"valid":4,"invalid":2,"trades":[{"side":"BUY","quantity":10000000,"instrument":"EURUSD","price":"1.0850"}, ...]}
    private static String toJson() {
        StringBuilder json = new StringBuilder();
        json.append("{\"valid\":").append(trades.size())
            .append(",\"invalid\":").append(invalidCount)
            .append(",\"trades\":[");
        for (int i = 0; i < trades.size(); i++) {
            Trade t = trades.get(i);
            if (i > 0) json.append(",");
            json.append("{\"side\":\"").append(t.getSide())
                .append("\",\"quantity\":").append(t.getQuantity())
                .append(",\"instrument\":\"").append(t.getInstrument())
                .append("\",\"price\":\"").append(t.getPrice().toPlainString())
                .append("\"}");
        }
        return json.append("]}").toString();
    }
}