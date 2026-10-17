package com.example.model

data class CurrencyItem(
    val code: String,
    val name: String,
    val symbol: String,
    val flagEmoji: String,
    val rateToUsd: Double // 1 USD = rateToUsd of this currency
)

object DefaultCurrencies {
    val list = listOf(
        CurrencyItem("USD", "US Dollar", "$", "🇺🇸", 1.00),
        CurrencyItem("EUR", "Euro", "€", "🇪🇺", 0.92),
        CurrencyItem("GBP", "British Pound", "£", "🇬🇧", 0.79),
        CurrencyItem("JPY", "Japanese Yen", "¥", "🇯🇵", 154.50),
        CurrencyItem("CAD", "Canadian Dollar", "CA$", "🇨🇦", 1.36),
        CurrencyItem("AUD", "Australian Dollar", "A$", "🇦🇺", 1.52),
        CurrencyItem("CHF", "Swiss Franc", "CHF", "🇨🇭", 0.90),
        CurrencyItem("CNY", "Chinese Yuan", "¥", "🇨🇳", 7.24),
        CurrencyItem("INR", "Indian Rupee", "₹", "🇮🇳", 83.45),
        CurrencyItem("BRL", "Brazilian Real", "R$", "🇧🇷", 5.25),
        CurrencyItem("KRW", "South Korean Won", "₩", "🇰🇷", 1370.0),
        CurrencyItem("SGD", "Singapore Dollar", "S$", "🇸🇬", 1.35),
        CurrencyItem("NZD", "New Zealand Dollar", "NZ$", "🇳🇿", 1.66),
        CurrencyItem("MXN", "Mexican Peso", "Mex$", "🇲🇽", 17.10),
        CurrencyItem("HKD", "Hong Kong Dollar", "HK$", "🇭🇰", 7.82),
        CurrencyItem("SEK", "Swedish Krona", "kr", "🇸🇪", 10.75),
        CurrencyItem("NOK", "Norwegian Krone", "kr", "🇳🇴", 10.85),
        CurrencyItem("DKK", "Danish Krone", "kr", "🇩🇰", 6.89),
        CurrencyItem("ZAR", "South African Rand", "R", "🇿🇦", 18.40),
        CurrencyItem("AED", "UAE Dirham", "AED", "🇦🇪", 3.67),
        CurrencyItem("SAR", "Saudi Riyal", "SAR", "🇸🇦", 3.75),
        CurrencyItem("THB", "Thai Baht", "฿", "🇹🇭", 36.80),
        CurrencyItem("IDR", "Indonesian Rupiah", "Rp", "🇮🇩", 16250.0),
        CurrencyItem("TRY", "Turkish Lira", "₺", "🇹🇷", 32.20),
        CurrencyItem("PLN", "Polish Zloty", "zł", "🇵🇱", 3.98),
        CurrencyItem("ILS", "Israeli Shekel", "₪", "🇮🇱", 3.72),
        CurrencyItem("PHP", "Philippine Peso", "₱", "🇵🇭", 57.50),
        CurrencyItem("CZK", "Czech Koruna", "Kč", "🇨🇿", 23.20),
        CurrencyItem("CLP", "Chilean Peso", "CLP$", "🇨🇱", 930.0),
        CurrencyItem("COP", "Colombian Peso", "COL$", "🇨🇴", 3900.0),
        CurrencyItem("EGP", "Egyptian Pound", "E£", "🇪🇬", 47.80),
        CurrencyItem("PKR", "Pakistani Rupee", "₨", "🇵🇰", 278.50),
        CurrencyItem("VND", "Vietnamese Dong", "₫", "🇻🇳", 25400.0),
        CurrencyItem("NGN", "Nigerian Naira", "₦", "🇳🇬", 1450.0),
        CurrencyItem("MYR", "Malaysian Ringgit", "RM", "🇲🇾", 4.73),
        CurrencyItem("TWD", "New Taiwan Dollar", "NT$", "🇹🇼", 32.40),
        CurrencyItem("HUF", "Hungarian Forint", "Ft", "🇭🇺", 360.0),
        CurrencyItem("ARS", "Argentine Peso", "ARS$", "🇦🇷", 880.0)
    )
}
