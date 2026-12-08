import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

// Low-level HTTP work (what Tomcat / Spring normally does for you).
// You don't need to read this file in detail.
public class HttpHelper {

    // Read parameters from the URL (?a=1&b=2) and from a POST form body.
    public static Map<String, String> readParams(HttpExchange ex) throws IOException {
        Map<String, String> params = parse(ex.getRequestURI().getRawQuery());
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        params.putAll(parse(body));
        return params;
    }

    // Send a JSON answer.
    public static void sendJson(HttpExchange ex, String json) throws IOException {
        send(ex, 200, "application/json", json.getBytes(StandardCharsets.UTF_8));
    }

    // Send page.html, page.css or page.js from the web/ folder.
    public static void sendStaticFile(HttpExchange ex) throws IOException {
        String name = ex.getRequestURI().getPath();
        if (name.equals("/")) name = "/page.html";

        Path webFolder = Path.of("web").toAbsolutePath().normalize();
        Path file = webFolder.resolve(name.substring(1)).normalize();
        if (!file.startsWith(webFolder) || !Files.exists(file)) {
            send(ex, 404, "text/plain", ("Not found: " + file).getBytes(StandardCharsets.UTF_8));
            return;
        }
        String type = name.endsWith(".css") ? "text/css"
                    : name.endsWith(".js") ? "text/javascript"
                    : "text/html";
        send(ex, 200, type, Files.readAllBytes(file));
    }

    // Make text safe inside JSON quotes.
    public static String escape(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static Map<String, String> parse(String text) {
        Map<String, String> map = new HashMap<>();
        if (text == null || text.isEmpty()) return map;
        for (String pair : text.split("&")) {
            String[] kv = pair.split("=", 2);
            String key = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String value = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            map.put(key, value);
        }
        return map;
    }

    private static void send(HttpExchange ex, int status, String type, byte[] body) throws IOException {
        ex.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        ex.sendResponseHeaders(status, body.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(body);
        }
    }
}