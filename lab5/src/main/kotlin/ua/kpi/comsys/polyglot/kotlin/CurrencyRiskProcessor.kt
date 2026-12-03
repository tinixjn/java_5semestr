package ua.kpi.comsys.polyglot.kotlin

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.future.future
import ua.kpi.comsys.polyglot.java.ConversionRequest
import ua.kpi.comsys.polyglot.java.JavaRateRepository
import java.math.BigDecimal
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executors

class CurrencyRiskProcessor(
    private val repository: JavaRateRepository
) {
    private val loomDispatcher = Executors.newVirtualThreadPerTaskExecutor().asCoroutineDispatcher()

    suspend fun processBatchConversions(
        requests: List<ConversionRequest>,
        fallbackRate: BigDecimal,
        clientTier: String = "STANDARD"
    ): List<BigDecimal> = coroutineScope {
        require(fallbackRate > BigDecimal.ZERO) { "Fallback rate must be positive" }

        val feePolicy = repository.getFeePolicy(clientTier)
        val feeMultiplier = BigDecimal.ONE.add(feePolicy.feePercent())

        requests.map { req ->
            async(loomDispatcher) {
                val rate = repository.findExchangeRate(req.sourceCurrency(), req.targetCurrency()) ?: fallbackRate
                val baseAmount = req.amount().multiply(rate)
                baseAmount.multiply(feeMultiplier)
            }
        }.awaitAll()
    }

    @JvmOverloads
    @Throws(IllegalArgumentException::class)
    fun convertBatchAsync(
        requests: List<ConversionRequest>,
        fallbackRate: BigDecimal = BigDecimal.ONE,
        clientTier: String = "STANDARD"
    ): CompletableFuture<List<BigDecimal>> {
        require(fallbackRate > BigDecimal.ZERO) { "Fallback rate must be positive" }
        return kotlinx.coroutines.CoroutineScope(loomDispatcher).future {
            processBatchConversions(requests, fallbackRate, clientTier)
        }
    }
}