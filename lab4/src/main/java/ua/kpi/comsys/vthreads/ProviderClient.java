package ua.kpi.comsys.vthreads;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

final class ProviderClient {
    private static final List<String> PROVIDERS = List.of("SkyScanner", "Booking", "Expedia");

    private ProviderClient() {}

    static List<String> providers() {
        return PROVIDERS;
    }

    static List<TravelOffer> fetchFromProvider(String providerName, SearchQuery query) {
        long delayMs = ThreadLocalRandom.current().nextLong(200, 801);
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Provider timeout", e);
        }

        if (ThreadLocalRandom.current().nextDouble() < 0.15) {
            throw new RuntimeException("Provider timeout");
        }

        double rawPrice = ThreadLocalRandom.current().nextDouble(50.0, 2500.01);
        BigDecimal price = BigDecimal.valueOf(rawPrice).setScale(2, RoundingMode.HALF_UP);
        double rating = Math.round(ThreadLocalRandom.current().nextDouble(1.0, 5.0) * 10.0) / 10.0;

        return List.of(new TravelOffer(
                providerName,
                price,
                rating,
                query.origin() + " -> " + query.destination() + " on " + query.date()
        ));
    }
}