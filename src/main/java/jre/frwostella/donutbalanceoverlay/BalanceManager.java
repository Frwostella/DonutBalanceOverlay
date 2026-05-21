package jre.frwostella.donutbalanceoverlay;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public class BalanceManager {
    private final BalanceConfig config;
    private final BalanceApiClient apiClient;
    private final Map<String, CachedBalance> cache = new ConcurrentHashMap<>();
    private final Map<String, Long> retryAfter = new ConcurrentHashMap<>();
    private final Set<String> loading = ConcurrentHashMap.newKeySet();
    private static final long FAILED_LOOKUP_COOLDOWN_MILLIS = 120_000L;

    public BalanceManager(BalanceConfig config) {
        this.config = config;
        this.apiClient = new BalanceApiClient(config);
    }

    public String getBalance(String username) {
        if (!config.enabled || !config.hasApiKey() || username == null || username.isBlank()) {
            return null;
        }

        String key = username.toLowerCase();
        CachedBalance cached = cache.get(key);

        if (cached == null || cached.isExpired(config.refreshSeconds)) {
            long now = System.currentTimeMillis();
            if (now >= retryAfter.getOrDefault(key, 0L)) {
                requestBalance(username, key);
            }
        }

        return cached == null ? null : cached.value();
    }

    public void refresh(String username) {
        if (username == null || username.isBlank()) return;
        String key = username.toLowerCase();
        cache.remove(key);
        retryAfter.remove(key);
        requestBalance(username, key);
    }

    public void clearCache() {
        cache.clear();
        retryAfter.clear();
        loading.clear();
    }

    public CompletableFuture<String> testFetchBalance(String username) {
        return apiClient.fetchBalance(username);
    }

    private void requestBalance(String username, String key) {
        if (!loading.add(key)) return;

        apiClient.fetchBalance(username).whenComplete((balance, error) -> {
            loading.remove(key);

            if (error != null) {
                retryAfter.put(key, System.currentTimeMillis() + FAILED_LOOKUP_COOLDOWN_MILLIS);
                System.out.println("[DonutBalanceOverlay] Failed to fetch balance for " + username);
                error.printStackTrace();
                return;
            }

            if (balance != null && !balance.isBlank()) {
                retryAfter.remove(key);
                cache.put(key, new CachedBalance(balance, System.currentTimeMillis()));
            } else {
                retryAfter.put(key, System.currentTimeMillis() + FAILED_LOOKUP_COOLDOWN_MILLIS);
            }
        });
    }
}
