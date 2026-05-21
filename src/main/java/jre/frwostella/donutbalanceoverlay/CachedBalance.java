package jre.frwostella.donutbalanceoverlay;

public class CachedBalance {
    private final String value;
    private final long fetchedAt;

    public CachedBalance(String value, long fetchedAt) {
        this.value = value;
        this.fetchedAt = fetchedAt;
    }

    public String value() {
        return value;
    }

    public boolean isExpired(int refreshSeconds) {
        return System.currentTimeMillis() - fetchedAt >= refreshSeconds * 1000L;
    }
}
