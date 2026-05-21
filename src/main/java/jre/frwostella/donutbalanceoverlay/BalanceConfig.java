package jre.frwostella.donutbalanceoverlay;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class BalanceConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("donut-balance-overlay.json");

    public boolean enabled = true;
    public String apiKey = "YOUR_API_KEY_HERE";
    public String endpoint = "https://api.donutsmp.net/v1/stats/%s";
    public int refreshSeconds = 60;
    public double maxDistance = 16.0;
    public boolean showSelf = false;
    public boolean showNameWithBalance = false;
    public boolean compactNumbers = true;

    public static BalanceConfig load() {
        if (!Files.exists(CONFIG_PATH)) {
            BalanceConfig config = new BalanceConfig();
            config.save();
            return config;
        }

        try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
            BalanceConfig config = GSON.fromJson(reader, BalanceConfig.class);
            return config == null ? new BalanceConfig() : config;
        } catch (IOException exception) {
            exception.printStackTrace();
            return new BalanceConfig();
        }
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }

    public boolean hasApiKey() {
        return apiKey != null && !apiKey.isBlank() && !apiKey.equals("YOUR_API_KEY_HERE");
    }

    public static Path getConfigPath() {
        return CONFIG_PATH;
    }
}
