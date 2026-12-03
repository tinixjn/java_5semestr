package ua.kpi.comsys.polyglot;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import ua.kpi.comsys.polyglot.java.ConversionRequest;
import ua.kpi.comsys.polyglot.java.JavaRateRepository;
import ua.kpi.comsys.polyglot.java.RateFeePolicy;
import ua.kpi.comsys.polyglot.kotlin.CurrencyRiskProcessor;
import ua.kpi.comsys.polyglot.kotlin.RepositoryExtensionsKt;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PolyglotInteropTest {

	@Test
	void testConversionRequestValidation() {
		@Nullable String nullCurrency = null;

		assertThrows(NullPointerException.class,
				() -> new ConversionRequest(nullCurrency, "UAH", new BigDecimal("100.00")));
		assertThrows(NullPointerException.class,
				() -> new ConversionRequest("USD", nullCurrency, new BigDecimal("100.00")));
		assertThrows(IllegalArgumentException.class,
				() -> new ConversionRequest("USD", "UAH", BigDecimal.ZERO));
		assertThrows(IllegalArgumentException.class,
				() -> new ConversionRequest("USD", "UAH", new BigDecimal("-15.00")));
	}

	@Test
	void testExtensionAndFeePolicy() {
		JavaRateRepository repo = new JavaRateRepository();
		assertEquals("[PROVIDER: FX-RISK-25]", RepositoryExtensionsKt.formattedHeader(repo));

		RateFeePolicy vipPolicy = repo.getFeePolicy("VIP");
		assertTrue(vipPolicy.isVip());
		assertEquals(new BigDecimal("0.01"), vipPolicy.feePercent());
	}

	@Test
	void testConvertBatchAsyncWithKnownAndFallbackRates() {
		JavaRateRepository repo = new JavaRateRepository();
		CurrencyRiskProcessor processor = new CurrencyRiskProcessor(repo);

		List<ConversionRequest> requests = List.of(
				new ConversionRequest("USD", "UAH", new BigDecimal("100.00")),
				new ConversionRequest("JPY", "UAH", new BigDecimal("500.00"))
		);

		BigDecimal fallbackRate = new BigDecimal("0.27");
		List<BigDecimal> results = processor.convertBatchAsync(requests, fallbackRate, "STANDARD").join();

		assertEquals(2, results.size());
		assertEquals(0, new BigDecimal("4191.50").compareTo(results.get(0)));
		assertEquals(0, new BigDecimal("136.35").compareTo(results.get(1)));
	}
}