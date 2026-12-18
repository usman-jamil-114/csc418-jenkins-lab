package pk.edu.comsats.csc418;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class App {

    private static final Calculator CALC = new Calculator();

    public static void main(String[] args) throws IOException {
        String regNo = System.getenv().getOrDefault("REG_NO", "unknown");
        String build = System.getenv().getOrDefault("BUILD_NO", "local");

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", ex -> send(ex, 200,
                "CSC418 Calculator - RegNo: " + regNo + " - Jenkins build #" + build + "\n"));
        server.createContext("/add", ex -> calc(ex, "add"));
        server.createContext("/subtract", ex -> calc(ex, "subtract"));
        server.createContext("/multiply", ex -> calc(ex, "multiply"));
        server.createContext("/divide", ex -> calc(ex, "divide"));
        server.start();
        System.out.println("Calculator running on port 8080 (build " + build + ")");
    }

    private static void calc(HttpExchange ex, String op) throws IOException {
        try {
            Map<String, String> q = query(ex.getRequestURI().getRawQuery());
            int a = Integer.parseInt(q.get("a"));
            int b = Integer.parseInt(q.get("b"));
            int r = switch (op) {
                case "add" -> CALC.add(a, b);
                case "subtract" -> CALC.subtract(a, b);
                case "multiply" -> CALC.multiply(a, b);
                default -> CALC.divide(a, b);
            };
            send(ex, 200, String.valueOf(r) + "\n");
        } catch (RuntimeException e) {
            send(ex, 400, "Error: " + e.getMessage() + "\n");
        }
    }

    private static Map<String, String> query(String raw) {
        Map<String, String> m = new HashMap<>();
        if (raw == null) {
            return m;
        }
        for (String pair : raw.split("&")) {
            String[] kv = pair.split("=", 2);
            m.put(kv[0], kv.length > 1 ? kv[1] : "");
        }
        return m;
    }

    private static void send(HttpExchange ex, int code, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}
