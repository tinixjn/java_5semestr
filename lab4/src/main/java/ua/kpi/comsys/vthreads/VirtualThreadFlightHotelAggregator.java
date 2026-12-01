package ua.kpi.comsys.vthreads;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class VirtualThreadFlightHotelAggregator implements FlightHotelAggregator {
    @Override
    public AggregatedResult aggregateOffers(SearchQuery query) {
        if (query == null) {
            throw new IllegalArgumentException("query cannot be null");
        }
        long startNs = System.nanoTime();
        List<TravelOffer> combined = Collections.synchronizedList(new ArrayList<>());

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<?>> futures = new ArrayList<>();
            for (String provider : ProviderClient.providers()) {
                futures.add(executor.submit(() -> {
                    try {
                        combined.addAll(ProviderClient.fetchFromProvider(provider, query));
                    } catch (RuntimeException ignored) {
                    }
                }));
            }
            for (Future<?> future : futures) {
                try {
                    future.get();
                } catch (Exception ignored) {
                }
            }
        }

        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000;
        return new AggregatedResult(
                "TRACE-FLIGHT-" + UUID.randomUUID(),
                query,
                List.copyOf(combined),
                elapsedMs
        );
    }
}