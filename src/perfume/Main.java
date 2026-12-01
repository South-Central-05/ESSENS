package perfume;

import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class Main {
    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        var catalog = new Catalog(Path.of(args.length > 1 ? args[1] : "data/catalog.tsv"));
        var bottles = new Bottles();
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/", ex -> handle(ex, catalog, bottles));
        server.start();
        System.out.println("ESSENS: http://127.0.0.1:" + server.getAddress().getPort() + "/");
    }

    private static void handle(HttpExchange ex, Catalog catalog, Bottles bottles) throws IOException {
        try (ex) {
            String path = ex.getRequestURI().getPath();
            if (path.startsWith("/assets/")) {
                serveAsset(ex, path.substring(8));
                return;
            }
            if ((path.equals("/atlas") || path.equals("/atlas-panel") || path.equals("/compass")) && ex.getRequestMethod().equals("GET")) {
                var fields = parse(ex.getRequestURI().getRawQuery());
                String page = path.equals("/compass")
                        ? bottles.compass(fields.getOrDefault("first",""),fields.getOrDefault("second",""))
                        : bottles.render(fields.getOrDefault("q",""),fields.getOrDefault("group",""),fields.getOrDefault("character",""), path.equals("/atlas-panel"));
                byte[] html = page.getBytes(StandardCharsets.UTF_8);
                ex.getResponseHeaders().set("Content-Type","text/html; charset=utf-8");
                ex.sendResponseHeaders(200,html.length);
                ex.getResponseBody().write(html);
                return;
            }
            String message = "";
            List<Catalog.Sample> result = List.of();
            String family = "Древесные";
            String note = "";
            int count = 3, budget = 1500;
            int status = 200;
            try {
                if (path.equals("/add") && ex.getRequestMethod().equals("POST")) {
                    var fields = parse(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
                    String name = fields.getOrDefault("name", "");
                    var sample = fields.containsKey("top")
                            ? new Catalog.Sample(name, fields.get("family"), number(fields,"price"),
                                String.join(",", fields.getOrDefault("top",""), fields.getOrDefault("heart",""), fields.getOrDefault("base","")))
                            : new Catalog.Sample(name, fields.get("family"), number(fields,"price"));
                    catalog.add(sample);
                    ex.getResponseHeaders().add("Location", "/studio?added=1#collection");
                    ex.sendResponseHeaders(303, -1);
                    return;
                } else if (path.equals("/select") && ex.getRequestMethod().equals("GET")) {
                    var fields = parse(ex.getRequestURI().getRawQuery());
                    family = fields.getOrDefault("family", "");
                    count = number(fields,"count");
                    budget = number(fields,"budget");
                    note = fields.getOrDefault("note", "");
                    result = catalog.select(family,count,budget,note);
                } else if ((path.equals("/studio") || path.equals("/")) && ex.getRequestMethod().equals("GET")) {
                    if ("added=1".equals(ex.getRequestURI().getRawQuery())) message = "Аромат добавлен в каталог.";
                } else {
                    ex.sendResponseHeaders(404, -1);
                    return;
                }
            } catch (IllegalArgumentException e) {
                message = e.getMessage(); status = 400;
            } catch (IOException e) {
                message = "Не удалось сохранить каталог. Проверьте доступ к папке данных."; status = 500;
            }
            byte[] data = Page.render(catalog.all(), result, message, family, count, budget, note).getBytes(StandardCharsets.UTF_8);
            ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
            ex.sendResponseHeaders(status, data.length);
            ex.getResponseBody().write(data);
        }
    }

    private static void serveAsset(HttpExchange ex, String name) throws IOException {
        String type = switch (name) {
            case "index.css", "navigation.css", "atlas.css", "studio.css", "theme.css" -> "text/css; charset=utf-8";
            case "studio.js", "theme.js" -> "text/javascript; charset=utf-8";
            case "atelier.jpg", "wood.jpg", "floral.jpg", "citrus.jpg", "amber.jpg" -> "image/jpeg";
            default -> name.matches("bottles/[0-9]+\\.jpg") ? "image/jpeg" : null;
        };
        if (type == null) { ex.sendResponseHeaders(404, -1); return; }
        try (var input = Main.class.getResourceAsStream("web/" + name)) {
            if (input == null) { ex.sendResponseHeaders(404, -1); return; }
            byte[] bytes = input.readAllBytes();
            ex.getResponseHeaders().set("Content-Type", type);
            ex.sendResponseHeaders(200, bytes.length);
            ex.getResponseBody().write(bytes);
        }
    }

    private static Map<String,String> parse(String encoded) {
        Map<String,String> map = new HashMap<>();
        if (encoded == null) return map;
        for (String entry : encoded.split("&")) {
            String[] pair = entry.split("=", 2);
            if (pair.length == 2) map.put(pair[0], URLDecoder.decode(pair[1], StandardCharsets.UTF_8));
        }
        return map;
    }

    private static int number(Map<String,String> fields, String key) {
        try { return Integer.parseInt(fields.get(key)); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Введите целое число."); }
    }
}
