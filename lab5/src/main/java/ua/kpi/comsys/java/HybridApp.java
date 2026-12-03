package ua.kpi.comsys.java;

import ua.kpi.comsys.polyglot.java.ConversionRequest;
import ua.kpi.comsys.polyglot.java.JavaRateRepository;
import ua.kpi.comsys.polyglot.kotlin.CurrencyRiskProcessor;
import ua.kpi.comsys.polyglot.kotlin.RepositoryExtensionsKt;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class HybridApp {
    public static void main(String[] args) {
        System.out.println("=== Java 25 & Kotlin Polyglot Interop ===");

        var repo = new JavaRateRepository();
        String badge = RepositoryExtensionsKt.formattedHeader(repo);
        System.out.println("Extension Result: " + badge);

        var service = new CurrencyRiskProcessor(repo);
        List<ConversionRequest> requests = List.of(
                new ConversionRequest("USD", "UAH", new BigDecimal("100.00")),
                new ConversionRequest("JPY", "UAH", new BigDecimal("500.00"))
        );

        CompletableFuture<List<BigDecimal>> future = service.convertBatchAsync(requests);
        List<BigDecimal> result = future.join();
        System.out.println("Processed result: " + result);
    }
}