package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.CurrencyItem
import com.example.model.DefaultCurrencies
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class CurrencyViewModel : ViewModel() {

    private val _currencies = MutableStateFlow(DefaultCurrencies.list)
    val currencies: StateFlow<List<CurrencyItem>> = _currencies.asStateFlow()

    private val _fromCurrency = MutableStateFlow(DefaultCurrencies.list.first { it.code == "USD" })
    val fromCurrency: StateFlow<CurrencyItem> = _fromCurrency.asStateFlow()

    private val _toCurrency = MutableStateFlow(DefaultCurrencies.list.first { it.code == "EUR" })
    val toCurrency: StateFlow<CurrencyItem> = _toCurrency.asStateFlow()

    private val _inputAmount = MutableStateFlow("1")
    val inputAmount: StateFlow<String> = _inputAmount.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _lastUpdated = MutableStateFlow("Bundled rates")
    val lastUpdated: StateFlow<String> = _lastUpdated.asStateFlow()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .build()

    init {
        fetchLiveExchangeRates()
    }

    fun onAmountChanged(amount: String) {
        val sanitized = amount.filter { it.isDigit() || it == '.' }
        // Prevent multiple decimals
        if (sanitized.count { it == '.' } <= 1) {
            _inputAmount.value = sanitized
        }
    }

    fun setFromCurrency(curr: CurrencyItem) {
        _fromCurrency.value = curr
    }

    fun setToCurrency(curr: CurrencyItem) {
        _toCurrency.value = curr
    }

    fun swapCurrencies() {
        val temp = _fromCurrency.value
        _fromCurrency.value = _toCurrency.value
        _toCurrency.value = temp
    }

    fun calculateConverted(amountStr: String, from: CurrencyItem, to: CurrencyItem): Double {
        val value = amountStr.toDoubleOrNull() ?: 0.0
        if (from.rateToUsd <= 0.0 || to.rateToUsd <= 0.0) return 0.0
        // Convert to USD base first, then to target currency
        val inUsd = value / from.rateToUsd
        return inUsd * to.rateToUsd
    }

    fun getTopTargetPreviews(): List<Pair<CurrencyItem, Double>> {
        val currentFrom = _fromCurrency.value
        val targets = listOf("EUR", "GBP", "JPY", "INR", "CAD", "AUD", "CNY", "CHF")
            .filter { it != currentFrom.code }
            .take(5)

        val amount = _inputAmount.value.toDoubleOrNull() ?: 1.0

        return targets.mapNotNull { code ->
            _currencies.value.find { it.code == code }?.let { targetCurr ->
                val converted = calculateConverted(_inputAmount.value, currentFrom, targetCurr)
                targetCurr to converted
            }
        }
    }

    fun fetchLiveExchangeRates() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val updatedList = withContext(Dispatchers.IO) {
                    val request = Request.Builder()
                        .url("https://open.er-api.com/v6/latest/USD")
                        .build()

                    val response = okHttpClient.newCall(request).execute()
                    if (response.isSuccessful) {
                        val body = response.body?.string() ?: return@withContext null
                        val json = JSONObject(body)
                        val rates = json.optJSONObject("rates") ?: return@withContext null

                        _currencies.value.map { item ->
                            if (rates.has(item.code)) {
                                val rate = rates.getDouble(item.code)
                                item.copy(rateToUsd = rate)
                            } else {
                                item
                            }
                        }
                    } else {
                        null
                    }
                }

                if (updatedList != null) {
                    _currencies.value = updatedList
                    // Sync active selections with updated rates
                    _fromCurrency.value = updatedList.find { it.code == _fromCurrency.value.code } ?: _fromCurrency.value
                    _toCurrency.value = updatedList.find { it.code == _toCurrency.value.code } ?: _toCurrency.value
                    val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                    _lastUpdated.value = "Updated $time"
                }
            } catch (e: Exception) {
                // Silently keep default rates on network failure
                _lastUpdated.value = "Offline rates"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
