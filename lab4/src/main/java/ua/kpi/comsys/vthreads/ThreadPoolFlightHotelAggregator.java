package ua.kpi.comsys.vthreads;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ThreadPoolFlightHotelAggregator implements FlightHotelAggregator {
    private final ExecutorService executor = Executors.newFixedThreadPool(10);

    @Override
    public AggregatedResult aggregateOffers(SearchQuery query) {
        if (query == null) {
            throw new IllegalArgumentException("query cannot be null");
        }
        long startNs = System.nanoTime();
        List<Callable<List<TravelOffer>>> tasks = new ArrayList<>();
        for (String provider : ProviderClient.providers()) {
            tasks.add(() -> ProviderClient.fetchFromProvider(provider, query));
        }

        List<TravelOffer> combined = Collections.synchronizedList(new ArrayList<>());
        try {
            List<Future<List<TravelOffer>>> futures = executor.invokeAll(tasks);
            for (Future<List<TravelOffer>> future : futures) {
                try {
                    combined.addAll(future.get());
                } catch (Exception ignored) {
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000;
        return new AggregatedResult(
                "TRACE-FLIGHT-" + UUID.randomUUID(),
                query,
                List.copyOf(combined),
                elapsedMs
        );
    }

    public void shutdown() {
        executor.shutdown();
    }
}