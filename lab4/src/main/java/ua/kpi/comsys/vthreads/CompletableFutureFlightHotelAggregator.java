package ua.kpi.comsys.vthreads;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class CompletableFutureFlightHotelAggregator implements FlightHotelAggregator {
    @Override
    public AggregatedResult aggregateOffers(SearchQuery query) {
        if (query == null) {
            throw new IllegalArgumentException("query cannot be null");
        }
        long startNs = System.nanoTime();
        List<TravelOffer> combined = Collections.synchronizedList(new ArrayList<>());

        List<CompletableFuture<Void>> futures = ProviderClient.providers().stream()
                .map(provider -> CompletableFuture
                        .supplyAsync(() -> ProviderClient.fetchFromProvider(provider, query))
                        .thenAccept(combined::addAll)
                        .exceptionally(ex -> null))
                .toList();

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000;
        return new AggregatedResult(
                "TRACE-FLIGHT-" + UUID.randomUUID(),
                query,
                List.copyOf(combined),
                elapsedMs
        );
    }
}