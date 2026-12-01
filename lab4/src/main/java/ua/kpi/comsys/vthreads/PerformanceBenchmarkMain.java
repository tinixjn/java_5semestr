package ua.kpi.comsys.vthreads;

import java.lang.management.ManagementFactory;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class PerformanceBenchmarkMain {

    private static final int WARMUP_REQUESTS = 1_000;
    private static final int BENCHMARK_REQUESTS = 10_000;

    public static void main(String[] args) throws Exception {
        SearchQuery sampleQuery = new SearchQuery("KBP", "LHR", LocalDate.now().plusDays(14));

        ThreadPoolFlightHotelAggregator threadPoolAggregator = new ThreadPoolFlightHotelAggregator();
        try {
            runBenchmark("ThreadPoolExecutor (10)", threadPoolAggregator, sampleQuery);
        } finally {
            threadPoolAggregator.shutdown();
        }

        runBenchmark("CompletableFuture", new CompletableFutureFlightHotelAggregator(), sampleQuery);
        runBenchmark("Virtual Threads", new VirtualThreadFlightHotelAggregator(), sampleQuery);
    }

    private static void runBenchmark(String name, FlightHotelAggregator aggregator, SearchQuery query) throws Exception {
        runBatch(aggregator, query, WARMUP_REQUESTS);

        List<Long> latenciesMs = Collections.synchronizedList(new ArrayList<>(BENCHMARK_REQUESTS));
        long startNs = System.nanoTime();

        try (ExecutorService callerPool = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Callable<Void>> tasks = new ArrayList<>(BENCHMARK_REQUESTS);
            for (int i = 0; i < BENCHMARK_REQUESTS; i++) {
                tasks.add(() -> {
                    long reqStart = System.nanoTime();
                    aggregator.aggregateOffers(query);
                    latenciesMs.add((System.nanoTime() - reqStart) / 1_000_000);
                    return null;
                });
            }
            for (Future<Void> future : callerPool.invokeAll(tasks)) {
                future.get();
            }
        }

        long totalDurationNs = System.nanoTime() - startNs;
        double seconds = totalDurationNs / 1_000_000_000.0;
        double throughput = BENCHMARK_REQUESTS / seconds;

        List<Long> sorted = new ArrayList<>(latenciesMs);
        Collections.sort(sorted);
        long p50 = percentile(sorted, 50);
        long p95 = percentile(sorted, 95);
        long p99 = percentile(sorted, 99);

        int peakThreads = ManagementFactory.getThreadMXBean().getPeakThreadCount();
        Runtime runtime = Runtime.getRuntime();
        long heapUsedMb = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024);

        System.out.printf(
                "%s -> Throughput: %.2f ops/sec | p50: %d ms, p95: %d ms, p99: %d ms | Peak Threads: %d | Heap: %d MB%n",
                name, throughput, p50, p95, p99, peakThreads, heapUsedMb
        );
    }

    private static void runBatch(FlightHotelAggregator aggregator, SearchQuery query, int count) throws Exception {
        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Callable<Void>> tasks = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                tasks.add(() -> {
                    aggregator.aggregateOffers(query);
                    return null;
                });
            }
            for (Future<Void> future : pool.invokeAll(tasks)) {
                future.get();
            }
        }
    }

    private static long percentile(List<Long> sortedValues, int percentile) {
        if (sortedValues.isEmpty()) {
            return 0;
        }
        int index = (int) Math.ceil((percentile / 100.0) * sortedValues.size()) - 1;
        return sortedValues.get(Math.max(0, Math.min(index, sortedValues.size() - 1)));
    }
}