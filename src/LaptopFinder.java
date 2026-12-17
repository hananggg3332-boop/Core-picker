import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Loads laptops and decides which ones suit a budget and a use. No JavaFX here, so it is easy to test. */
public class LaptopFinder {
    static final String API = System.getProperty("corepicker.api", "https://dummyjson.com/products/category/laptops");

    /** The store API gives names and prices only, so the hardware details come from specs.json. */
    static JsonObject loadSpecs() throws IOException {
        try (InputStream in = LaptopFinder.class.getResourceAsStream("/specs.json")) {
            if (in == null) throw new IOException("specs.json is missing");
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    static String download() throws IOException, InterruptedException {
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        HttpRequest request = HttpRequest.newBuilder(URI.create(API)).timeout(Duration.ofSeconds(15)).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) throw new IOException("The store answered with code " + response.statusCode());
        return response.body();
    }

    static List<Laptop> parse(String json, JsonObject specs, double usdToEgp) {
        JsonArray products = JsonParser.parseString(json).getAsJsonObject().getAsJsonArray("products");
        List<Laptop> laptops = new ArrayList<>();
        for (JsonElement element : products) {
            JsonObject product = element.getAsJsonObject();
            String title = product.get("title").getAsString();
            JsonObject spec = specs.has(title) ? specs.getAsJsonObject(title) : new JsonObject();
            laptops.add(new Laptop(
                    title,
                    product.get("price").getAsDouble() * usdToEgp,
                    text(spec, "cpu"),
                    spec.has("ramGb") ? spec.get("ramGb").getAsInt() : null,
                    spec.has("inches") ? spec.get("inches").getAsDouble() : null,
                    text(spec, "gpu"),
                    spec.has("dedicatedGpu") && spec.get("dedicatedGpu").getAsBoolean(),
                    text(spec, "storage")));
        }
        return laptops;
    }

    private static String text(JsonObject object, String key) {
        return object.has(key) ? object.get(key).getAsString() : null;
    }

    static boolean suits(Laptop laptop, String usage) {
        int ram = laptop.ramGb() == null ? 0 : laptop.ramGb();
        double screen = laptop.screen() == null ? 99 : laptop.screen();
        return switch (usage) {
            case "Gaming" -> laptop.hasDedicatedGpu() && ram >= 16;
            case "Work" -> ram >= 16;
            case "Student" -> ram >= 8 && screen <= 14.5;
            default -> true;
        };
    }

    /** Gaming and Work put the strongest (most RAM, then bigger screen) first. Student puts the cheapest first. */
    static Comparator<Laptop> order(String usage) {
        Comparator<Laptop> byPrice = Comparator.comparing(Laptop::getPrice);
        if (!usage.equals("Gaming") && !usage.equals("Work")) return byPrice;
        Comparator<Laptop> byRam = Comparator.comparing(l -> l.ramGb() == null ? 0 : l.ramGb());
        Comparator<Laptop> byScreen = Comparator.comparing(l -> l.screen() == null ? 0 : l.screen());
        return byRam.reversed().thenComparing(byScreen.reversed()).thenComparing(byPrice);
    }

    static List<Laptop> choose(List<Laptop> all, double maxBudget, String usage) {
        return all.stream()
                .filter(l -> l.getPrice() <= maxBudget)
                .filter(l -> suits(l, usage))
                .sorted(order(usage))
                .toList();
    }
}
