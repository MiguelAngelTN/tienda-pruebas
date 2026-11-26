package cl.ejemplo.tienda;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** Servidor HTTP mínimo: /health, /version, /api/total y una página web. */
public class App {

    private final HttpServer server;
    private final String version;

    public App(int port, String version) throws IOException {
        this.version = version;
        this.server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/health", ex -> send(ex, 200, "text/plain", "OK"));
        server.createContext("/version", ex -> send(ex, 200, "text/plain", this.version));
        server.createContext("/api/total", this::total);
        server.createContext("/", this::index);
    }

    public void start() { server.start(); }

    public void stop() { server.stop(0); }

    public int port() { return server.getAddress().getPort(); }

    private void total(HttpExchange ex) throws IOException {
        Map<String, String> q = parse(ex.getRequestURI().getRawQuery());
        try {
            BigDecimal t = PriceCalculator.total(
                    new BigDecimal(q.getOrDefault("monto", "")),
                    new BigDecimal(q.getOrDefault("descuento", "0")));
            send(ex, 200, "application/json", "{\"total\":" + t.toPlainString() + "}");
        } catch (IllegalArgumentException e) { // incluye NumberFormatException
            send(ex, 400, "application/json", "{\"error\":\"entrada inválida\"}");
        }
    }

    private void index(HttpExchange ex) throws IOException {
        try (InputStream in = App.class.getResourceAsStream("/static/index.html")) {
            send(ex, 200, "text/html", new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    private static Map<String, String> parse(String raw) {
        Map<String, String> m = new HashMap<>();
        if (raw == null) return m;
        for (String p : raw.split("&")) {
            String[] kv = p.split("=", 2);
            if (kv.length == 2) {
                m.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                      URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            }
        }
        return m;
    }

    private static void send(HttpExchange ex, int code, String type, String body) throws IOException {
        byte[] b = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        ex.sendResponseHeaders(code, b.length);
        try (var os = ex.getResponseBody()) { os.write(b); }
    }

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        String version = System.getenv().getOrDefault("APP_VERSION", "1.0.0");
        new App(port, version).start();
        System.out.println("Tienda escuchando en puerto " + port + " (v" + version + ")");
    }
}
