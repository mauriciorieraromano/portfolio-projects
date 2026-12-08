import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/** REST API: form-encoded input, JSON output. */
public class Server {
    private static final AppointmentBook BOOK = new AppointmentBook();

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/appointments", Server::handle);
        server.start();
        System.out.println("Running on http://localhost:" + port + "/appointments");
    }

    private static void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            String rest = exchange.getRequestURI().getPath().substring("/appointments".length());

            if (method.equals("GET") && rest.isEmpty()) {
                String json = BOOK.list().stream().map(Server::json).collect(Collectors.joining(",", "[", "]"));
                send(exchange, 200, json);
            } else if (method.equals("POST") && rest.isEmpty()) {
                Map<String, String> form = form(new String(exchange.getRequestBody().readNBytes(4096), StandardCharsets.UTF_8));
                var created = BOOK.book(form.get("professional"), form.get("client"),
                        LocalDateTime.parse(form.getOrDefault("start", "")), Integer.parseInt(form.getOrDefault("minutes", "30")));
                send(exchange, 201, json(created));
            } else if (method.equals("DELETE") && rest.matches("/\\d{1,18}")) {
                boolean removed = BOOK.cancel(Long.parseLong(rest.substring(1)));
                send(exchange, removed ? 200 : 404, "{\"cancelled\":" + removed + "}");
            } else {
                send(exchange, 404, error("Not found"));
            }
        } catch (AppointmentBook.ConflictException e) {
            send(exchange, 409, error(e.getMessage()));
        } catch (IllegalArgumentException | DateTimeParseException e) {
            send(exchange, 400, error("Invalid data: " + e.getMessage()));
        }
    }

    private static Map<String, String> form(String body) {
        Map<String, String> values = new HashMap<>();
        for (String pair : body.split("&")) {
            String[] parts = pair.split("=", 2);
            if (parts.length == 2) {
                values.put(parts[0], URLDecoder.decode(parts[1], StandardCharsets.UTF_8));
            }
        }
        return values;
    }

    private static String quote(String value) {
        StringBuilder out = new StringBuilder("\"");
        for (char c : value.toCharArray()) {
            if (c == '"' || c == '\\') out.append('\\').append(c);
            else if (c < 0x20) out.append(String.format("\\u%04x", (int) c));
            else out.append(c);
        }
        return out.append('"').toString();
    }

    private static String json(AppointmentBook.Appointment a) {
        return "{\"id\":" + a.id() + ",\"professional\":" + quote(a.professional()) + ",\"client\":" + quote(a.client())
                + ",\"start\":" + quote(a.start().toString()) + ",\"minutes\":" + a.minutes() + "}";
    }

    private static String error(String message) {
        return "{\"error\":" + quote(message) + "}";
    }

    private static void send(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (var out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
