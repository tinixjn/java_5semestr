package ua.kpi.comsys.polyglot.java;

import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

public class JavaRateRepository {
    public static final String MODULE_CODE = "FX-RISK-25";

    private final Map<String, @Nullable BigDecimal> rates = Map.<String, @Nullable BigDecimal>of(
            "USD->UAH", new BigDecimal("41.50"),
            "EUR->UAH", new BigDecimal("44.80"),
            "EUR->USD", new BigDecimal("1.08")
    );

    public @Nullable BigDecimal findExchangeRate(String from, String to) {
        Objects.requireNonNull(from, "Source currency required");
        Objects.requireNonNull(to, "Target currency required");

        long delayMs = ThreadLocalRandom.current().nextLong(150, 251);
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while fetching exchange rate", e);
        }

        if (from.equalsIgnoreCase(to)) {
            return BigDecimal.ONE;
        }
        return rates.get(from.toUpperCase() + "->" + to.toUpperCase());
    }

    public RateFeePolicy getFeePolicy(String clientTier) {
        Objects.requireNonNull(clientTier, "Client tier required");
        return new RateFeePolicy(new BigDecimal("0.01"), "VIP".equalsIgnoreCase(clientTier));
    }
}