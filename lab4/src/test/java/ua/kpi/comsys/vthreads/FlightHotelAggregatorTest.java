package ua.kpi.comsys.vthreads;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FlightHotelAggregatorTest {

    @Test
    void testSearchQueryValidation() {
        LocalDate validDate = LocalDate.now().plusDays(10);

        // Невалідний origin
        assertThrows(IllegalArgumentException.class, () -> new SearchQuery(null, "LHR", validDate));
        assertThrows(IllegalArgumentException.class, () -> new SearchQuery("kbp", "LHR", validDate));
        assertThrows(IllegalArgumentException.class, () -> new SearchQuery("KYIV", "LHR", validDate));

        // Невалідний destination або збіг з origin
        assertThrows(IllegalArgumentException.class, () -> new SearchQuery("KBP", null, validDate));
        assertThrows(IllegalArgumentException.class, () -> new SearchQuery("KBP", "KBP", validDate));
        assertThrows(IllegalArgumentException.class, () -> new SearchQuery("KBP", "12", validDate));

        // Невалідна дата (в минулому або більше ніж через 1 рік)
        assertThrows(IllegalArgumentException.class, () -> new SearchQuery("KBP", "LHR", null));
        assertThrows(IllegalArgumentException.class, () -> new SearchQuery("KBP", "LHR", LocalDate.now().minusDays(1)));
        assertThrows(IllegalArgumentException.class, () -> new SearchQuery("KBP", "LHR", LocalDate.now().plusYears(1).plusDays(1)));
    }

    @Test
    void testAggregatorsNullQueryThrowsException() {
        ThreadPoolFlightHotelAggregator threadPool = new ThreadPoolFlightHotelAggregator();
        try {
            assertThrows(IllegalArgumentException.class, () -> threadPool.aggregateOffers(null));
        } finally {
            threadPool.shutdown();
        }

        assertThrows(IllegalArgumentException.class, () -> new CompletableFutureFlightHotelAggregator().aggregateOffers(null));
        assertThrows(IllegalArgumentException.class, () -> new VirtualThreadFlightHotelAggregator().aggregateOffers(null));
    }

    @Test
    void testAllThreeAggregatorsExecution() {
        SearchQuery query = new SearchQuery("KBP", "LHR", LocalDate.now().plusDays(30));

        ThreadPoolFlightHotelAggregator threadPool = new ThreadPoolFlightHotelAggregator();
        try {
            verifyResult(threadPool.aggregateOffers(query), query);
        } finally {
            threadPool.shutdown();
        }

        verifyResult(new CompletableFutureFlightHotelAggregator().aggregateOffers(query), query);
        verifyResult(new VirtualThreadFlightHotelAggregator().aggregateOffers(query), query);
    }

    private void verifyResult(AggregatedResult result, SearchQuery expectedQuery) {
        assertNotNull(result);
        assertNotNull(result.traceId());
        assertTrue(result.traceId().startsWith("TRACE-FLIGHT-"));
        assertEquals(expectedQuery, result.query());
        assertNotNull(result.offers());
        assertTrue(result.offers().size() <= 3);

        for (TravelOffer offer : result.offers()) {
            assertTrue(List.of("SkyScanner", "Booking", "Expedia").contains(offer.providerName()));
            assertTrue(offer.price().compareTo(new BigDecimal("50.00")) >= 0);
            assertTrue(offer.price().compareTo(new BigDecimal("2500.00")) <= 0);
            assertTrue(offer.rating() >= 1.0 && offer.rating() <= 5.0);
        }
    }
}