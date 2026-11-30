package com.example.mobileapps2025_2401321047.data.repository

import com.example.mobileapps2025_2401321047.data.local.dao.ExchangeRateDao
import com.example.mobileapps2025_2401321047.data.local.entity.ExchangeRate
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Cached exchange rates (base EUR). For now only the Room part;
 * downloading from the REST API will be added in the next step and will write through [saveRates].
 */
interface ExchangeRateRepository {
    fun observeRate(currency: String): Flow<ExchangeRate?>
    suspend fun saveRates(rates: List<ExchangeRate>)
}

class RoomExchangeRateRepository @Inject constructor(
    private val dao: ExchangeRateDao,
) : ExchangeRateRepository {

    override fun observeRate(currency: String): Flow<ExchangeRate?> = dao.observe(currency.uppercase())

    override suspend fun saveRates(rates: List<ExchangeRate>) = dao.upsertAll(rates)
}
