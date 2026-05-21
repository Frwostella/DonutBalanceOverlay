package jre.frwostella.donutbalanceoverlay;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.util.concurrent.CompletableFuture;

public class BalanceApiClient {
    private static final DecimalFormat FULL_FORMAT = new DecimalFormat("#,###.##");

    private final BalanceConfig config;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public BalanceApiClient(BalanceConfig config) {
        this.config = config;
    }

    public CompletableFuture<String> fetchBalance(String username) {
        String encodedUser = URLEncoder.encode(username, StandardCharsets.UTF_8);
        String url = String.format(config.endpoint, encodedUser);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("accept", "application/json")
                .header("Authorization", "Bearer " + config.apiKey)
                .GET()
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() < 200 || response.statusCode() >= 300) {
                        System.out.println("[DonutBalanceOverlay] API returned HTTP " + response.statusCode() + " for " + username);
                        return null;
                    }

                    return parseBalance(response.body());
                });
    }

    private String parseBalance(String json) {
        JsonElement root = JsonParser.parseString(json);
        if (!root.isJsonObject()) return null;

        JsonObject object = root.getAsJsonObject();

        String direct = getMoneyLikeValue(object);
        if (direct != null) return direct;

        String fromStats = getMoneyLikeValue(getObject(object, "stats"));
        if (fromStats != null) return fromStats;

        String fromData = getMoneyLikeValue(getObject(object, "data"));
        if (fromData != null) return fromData;

        String fromResult = getMoneyLikeValue(getObject(object, "result"));
        if (fromResult != null) return fromResult;

        return null;
    }

    private JsonObject getObject(JsonObject object, String key) {
        if (object == null || !object.has(key) || !object.get(key).isJsonObject()) return null;
        return object.getAsJsonObject(key);
    }

    private String getMoneyLikeValue(JsonObject object) {
        if (object == null) return null;

        String[] possibleKeys = {"money", "balance", "bal", "cash"};
        for (String key : possibleKeys) {
            if (object.has(key) && !object.get(key).isJsonNull()) {
                return formatValue(object.get(key));
            }
        }

        return null;
    }

    private String formatValue(JsonElement element) {
        try {
            if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
                return config.compactNumbers
                        ? compact(element.getAsDouble())
                        : FULL_FORMAT.format(element.getAsDouble());
            }

            String raw = element.getAsString();
            try {
                double value = Double.parseDouble(raw);
                return config.compactNumbers ? compact(value) : FULL_FORMAT.format(value);
            } catch (NumberFormatException ignored) {
                return raw;
            }
        } catch (Exception exception) {
            return null;
        }
    }

    private String compact(double value) {
        double abs = Math.abs(value);
        if (abs >= 1_000_000_000_000.0) return trim(value / 1_000_000_000_000.0) + "T";
        if (abs >= 1_000_000_000.0) return trim(value / 1_000_000_000.0) + "B";
        if (abs >= 1_000_000.0) return trim(value / 1_000_000.0) + "M";
        if (abs >= 1_000.0) return trim(value / 1_000.0) + "K";
        return FULL_FORMAT.format(value);
    }

    private String trim(double value) {
        String formatted = new DecimalFormat("#.##").format(value);
        return formatted.endsWith(".0") ? formatted.substring(0, formatted.length() - 2) : formatted;
    }
}
