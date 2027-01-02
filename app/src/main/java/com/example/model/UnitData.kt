package com.example.model

enum class UnitCategory(val displayName: String, val iconName: String) {
    LENGTH("Length", "Straighten"),
    MASS("Mass & Weight", "FitnessCenter"),
    TEMPERATURE("Temperature", "DeviceThermostat"),
    AREA("Area", "AspectRatio"),
    VOLUME("Volume", "LocalDrink"),
    SPEED("Speed", "Speed"),
    TIME("Time", "Schedule"),
    DIGITAL("Digital Storage", "SdCard"),
    PRESSURE("Pressure", "Compress"),
    ENERGY("Energy", "Bolt"),
    POWER("Power", "FlashOn")
}

data class UnitDefinition(
    val id: String,
    val name: String,
    val symbol: String,
    val toBaseFactor: Double = 1.0 // ratio to base unit in category
)

object UnitRegistry {
    val categories: Map<UnitCategory, List<UnitDefinition>> = mapOf(
        UnitCategory.LENGTH to listOf(
            UnitDefinition("m", "Meter", "m", 1.0),
            UnitDefinition("km", "Kilometer", "km", 1000.0),
            UnitDefinition("cm", "Centimeter", "cm", 0.01),
            UnitDefinition("mm", "Millimeter", "mm", 0.001),
            UnitDefinition("mi", "Mile", "mi", 1609.344),
            UnitDefinition("yd", "Yard", "yd", 0.9144),
            UnitDefinition("ft", "Foot", "ft", 0.3048),
            UnitDefinition("in", "Inch", "in", 0.0254),
            UnitDefinition("nmi", "Nautical Mile", "NM", 1852.0)
        ),
        UnitCategory.MASS to listOf(
            UnitDefinition("kg", "Kilogram", "kg", 1.0),
            UnitDefinition("g", "Gram", "g", 0.001),
            UnitDefinition("mg", "Milligram", "mg", 0.000001),
            UnitDefinition("t", "Metric Ton", "t", 1000.0),
            UnitDefinition("lb", "Pound", "lb", 0.45359237),
            UnitDefinition("oz", "Ounce", "oz", 0.028349523),
            UnitDefinition("st", "Stone", "st", 6.35029)
        ),
        UnitCategory.TEMPERATURE to listOf(
            UnitDefinition("c", "Celsius", "°C", 1.0),
            UnitDefinition("f", "Fahrenheit", "°F", 1.0),
            UnitDefinition("k", "Kelvin", "K", 1.0)
        ),
        UnitCategory.AREA to listOf(
            UnitDefinition("sqm", "Square Meter", "m²", 1.0),
            UnitDefinition("sqkm", "Square Kilometer", "km²", 1_000_000.0),
            UnitDefinition("sqft", "Square Foot", "ft²", 0.092903),
            UnitDefinition("sqyd", "Square Yard", "yd²", 0.836127),
            UnitDefinition("sqmi", "Square Mile", "mi²", 2_589_988.11),
            UnitDefinition("acre", "Acre", "ac", 4046.856),
            UnitDefinition("ha", "Hectare", "ha", 10_000.0)
        ),
        UnitCategory.VOLUME to listOf(
            UnitDefinition("l", "Liter", "L", 1.0),
            UnitDefinition("ml", "Milliliter", "mL", 0.001),
            UnitDefinition("cum", "Cubic Meter", "m³", 1000.0),
            UnitDefinition("gal", "US Gallon", "gal", 3.78541),
            UnitDefinition("qt", "US Quart", "qt", 0.946353),
            UnitDefinition("pt", "US Pint", "pt", 0.473176),
            UnitDefinition("cup", "US Cup", "cup", 0.236588),
            UnitDefinition("floz", "US Fluid Ounce", "fl oz", 0.0295735)
        ),
        UnitCategory.SPEED to listOf(
            UnitDefinition("kmh", "Kilometer/Hour", "km/h", 1.0),
            UnitDefinition("ms", "Meter/Second", "m/s", 3.6),
            UnitDefinition("mph", "Mile/Hour", "mph", 1.60934),
            UnitDefinition("knot", "Knot", "kn", 1.852),
            UnitDefinition("fts", "Foot/Second", "ft/s", 1.09728)
        ),
        UnitCategory.TIME to listOf(
            UnitDefinition("s", "Second", "s", 1.0),
            UnitDefinition("ms", "Millisecond", "ms", 0.001),
            UnitDefinition("min", "Minute", "min", 60.0),
            UnitDefinition("h", "Hour", "hr", 3600.0),
            UnitDefinition("d", "Day", "d", 86400.0),
            UnitDefinition("wk", "Week", "wk", 604800.0),
            UnitDefinition("mo", "Month (30d)", "mo", 2592000.0),
            UnitDefinition("yr", "Year (365d)", "yr", 31536000.0)
        ),
        UnitCategory.DIGITAL to listOf(
            UnitDefinition("b", "Byte", "B", 1.0),
            UnitDefinition("kb", "Kilobyte", "KB", 1024.0),
            UnitDefinition("mb", "Megabyte", "MB", 1024.0 * 1024),
            UnitDefinition("gb", "Gigabyte", "GB", 1024.0 * 1024 * 1024),
            UnitDefinition("tb", "Terabyte", "TB", 1024.0 * 1024 * 1024 * 1024),
            UnitDefinition("pb", "Petabyte", "PB", 1024.0 * 1024 * 1024 * 1024 * 1024)
        ),
        UnitCategory.PRESSURE to listOf(
            UnitDefinition("pa", "Pascal", "Pa", 1.0),
            UnitDefinition("kpa", "Kilopascal", "kPa", 1000.0),
            UnitDefinition("bar", "Bar", "bar", 100000.0),
            UnitDefinition("psi", "Pound/Sq Inch", "psi", 6894.757),
            UnitDefinition("atm", "Atmosphere", "atm", 101325.0),
            UnitDefinition("mmhg", "Millimeter of Mercury", "mmHg", 133.322)
        ),
        UnitCategory.ENERGY to listOf(
            UnitDefinition("j", "Joule", "J", 1.0),
            UnitDefinition("kj", "Kilojoule", "kJ", 1000.0),
            UnitDefinition("cal", "Calorie", "cal", 4.184),
            UnitDefinition("kcal", "Kilocalorie", "kcal", 4184.0),
            UnitDefinition("wh", "Watt-hour", "Wh", 3600.0),
            UnitDefinition("kwh", "Kilowatt-hour", "kWh", 3600000.0),
            UnitDefinition("btu", "BTU", "BTU", 1055.06)
        ),
        UnitCategory.POWER to listOf(
            UnitDefinition("w", "Watt", "W", 1.0),
            UnitDefinition("kw", "Kilowatt", "kW", 1000.0),
            UnitDefinition("hp", "Mechanical Horsepower", "hp", 745.7),
            UnitDefinition("mw", "Megawatt", "MW", 1000000.0)
        )
    )

    fun convert(
        category: UnitCategory,
        fromUnit: UnitDefinition,
        toUnit: UnitDefinition,
        value: Double
    ): Double {
        if (category == UnitCategory.TEMPERATURE) {
            // Temperature special conversion
            val inCelsius = when (fromUnit.id) {
                "c" -> value
                "f" -> (value - 32.0) * 5.0 / 9.0
                "k" -> value - 273.15
                else -> value
            }
            return when (toUnit.id) {
                "c" -> inCelsius
                "f" -> inCelsius * 9.0 / 5.0 + 32.0
                "k" -> inCelsius + 273.15
                else -> inCelsius
            }
        }

        // Standard linear conversion: Value * FromFactor / ToFactor
        val inBase = value * fromUnit.toBaseFactor
        return inBase / toUnit.toBaseFactor
    }
}
