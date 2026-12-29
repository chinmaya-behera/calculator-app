package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.pow

private enum class BusinessTool(val label: String) {
    PROFIT("Profit & Pricing"),
    TAX("Tax & GST"),
    ACCOUNTING("Accounting"),
    ECOMMERCE("E-commerce"),
    MARKETING("Marketing"),
    INVENTORY("Inventory & Logistics"),
    HOSPITALITY("Hospitality"),
    FREELANCE("Freelancing")
}

private fun businessMoney(value: Double): String =
    NumberFormat.getCurrencyInstance(Locale("en", "IN")).format(value.coerceAtLeast(0.0))

@Composable
private fun BusinessField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
}

@Composable
private fun BusinessResult(title: String, value: String, detail: String) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text(value, style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text(detail, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun BusinessHomeScreen() {
    var selected by remember { mutableStateOf(BusinessTool.PROFIT) }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Business", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Practical calculators for business owners, sellers and freelancers",
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            BusinessTool.values().toList().chunked(2).forEach { tools ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    tools.forEach { tool ->
                        FilterChip(selected = selected == tool, onClick = { selected = tool },
                            label = { Text(tool.label) })
                    }
                }
            }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            when (selected) {
                BusinessTool.PROFIT -> ProfitPricingTool()
                BusinessTool.TAX -> TaxGstTool()
                BusinessTool.ACCOUNTING -> AccountingTool()
                BusinessTool.ECOMMERCE -> EcommerceTool()
                BusinessTool.MARKETING -> MarketingTool()
                BusinessTool.INVENTORY -> InventoryTool()
                BusinessTool.HOSPITALITY -> HospitalityTool()
                BusinessTool.FREELANCE -> FreelanceTool()
            }
        }
    }
}

@Composable
private fun ProfitPricingTool() {
    var cost by remember { mutableStateOf("500") }
    var margin by remember { mutableStateOf("25") }
    var quantity by remember { mutableStateOf("100") }
    val c = cost.toDoubleOrNull() ?: 0.0
    val m = (margin.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 99.99)
    val price = if (m < 100) c / (1 - m / 100) else 0.0
    val units = quantity.toDoubleOrNull() ?: 0.0
    Text("Profit & Pricing", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
    BusinessField("Cost per item (₹)", cost) { cost = it }
    BusinessField("Target profit margin (%)", margin) { margin = it }
    BusinessField("Units sold", quantity) { quantity = it }
    BusinessResult("Suggested selling price", businessMoney(price),
        "Profit per item ${businessMoney(price-c)} • Total projected profit ${businessMoney((price-c)*units)}")
    Text("Margin is profit divided by selling price. Markup is calculated on cost and will be different.",
        style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun TaxGstTool() {
    var amount by remember { mutableStateOf("10000") }
    var rate by remember { mutableStateOf("18") }
    var included by remember { mutableStateOf(false) }
    val gross = amount.toDoubleOrNull() ?: 0.0
    val taxRate = (rate.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    val base = if (included && taxRate >= 0) gross / (1 + taxRate / 100) else gross
    val tax = if (included) gross - base else gross * taxRate / 100
    Text("Tax & GST", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
    BusinessField("Amount (₹)", amount) { amount = it }
    BusinessField("GST rate (%)", rate) { rate = it }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = !included, onClick = { included = false }, label = { Text("Add GST") })
        FilterChip(selected = included, onClick = { included = true }, label = { Text("GST included") })
    }
    BusinessResult(if (included) "Base amount before GST" else "Final amount including GST",
        businessMoney(if (included) base else base + tax),
        "Tax amount ${businessMoney(tax)} • CGST ${businessMoney(tax/2)} • SGST ${businessMoney(tax/2)}")
    Text("Illustrative calculation only. Confirm applicable rates, place-of-supply rules and tax treatment with official guidance.",
        style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun AccountingTool() {
    var asset by remember { mutableStateOf("500000") }
    var salvage by remember { mutableStateOf("50000") }
    var years by remember { mutableStateOf("5") }
    var cash by remember { mutableStateOf("300000") }
    var monthlyCost by remember { mutableStateOf("60000") }
    var fixed by remember { mutableStateOf("100000") }
    var price by remember { mutableStateOf("500") }
    var variable by remember { mutableStateOf("250") }
    val a=asset.toDoubleOrNull()?:0.0; val s=salvage.toDoubleOrNull()?:0.0
    val y=(years.toDoubleOrNull()?:0.0); val c=cash.toDoubleOrNull()?:0.0
    val mc=monthlyCost.toDoubleOrNull()?:0.0; val f=fixed.toDoubleOrNull()?:0.0
    val p=price.toDoubleOrNull()?:0.0; val v=variable.toDoubleOrNull()?:0.0
    Text("Accounting", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
    Text("Straight-line depreciation", fontWeight = FontWeight.SemiBold)
    BusinessField("Asset purchase cost (₹)",asset){asset=it}
    BusinessField("Estimated salvage value (₹)",salvage){salvage=it}
    BusinessField("Useful life (years)",years){years=it}
    BusinessResult("Annual depreciation",businessMoney(if(y>0)(a-s).coerceAtLeast(0.0)/y else 0.0),
        "Straight-line estimate; actual accounting and tax treatment may differ.")
    HorizontalDivider()
    Text("Cash runway", fontWeight = FontWeight.SemiBold)
    BusinessField("Available cash (₹)",cash){cash=it}
    BusinessField("Monthly cash expenses (₹)",monthlyCost){monthlyCost=it}
    BusinessResult("Estimated runway",if(mc>0)String.format(Locale.US,"%.1f months",c/mc) else "—",
        "Based on a constant monthly cash burn, before future income or one-off costs.")
    HorizontalDivider()
    Text("Break-even sales", fontWeight = FontWeight.SemiBold)
    BusinessField("Monthly fixed costs (₹)",fixed){fixed=it}
    BusinessField("Selling price per unit (₹)",price){price=it}
    BusinessField("Variable cost per unit (₹)",variable){variable=it}
    val contribution=p-v
    BusinessResult("Break-even quantity",if(contribution>0) "${ceil(f/contribution).toLong()} units" else "Not available",
        "Contribution per unit ${businessMoney(contribution)}.")
}

@Composable
private fun EcommerceTool() {
    var sale by remember { mutableStateOf("1499") }
    var fee by remember { mutableStateOf("12") }
    var shipping by remember { mutableStateOf("60") }
    var other by remember { mutableStateOf("20") }
    val s=sale.toDoubleOrNull()?:0.0
    val f=s*(fee.toDoubleOrNull()?:0.0)/100
    val ship=shipping.toDoubleOrNull()?:0.0
    val extra=other.toDoubleOrNull()?:0.0
    Text("E-commerce Seller Payout",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.SemiBold)
    BusinessField("Order selling price (₹)",sale){sale=it}
    BusinessField("Platform fee (%)",fee){fee=it}
    BusinessField("Shipping charge (₹)",shipping){shipping=it}
    BusinessField("Other deductions (₹)",other){other=it}
    BusinessResult("Estimated seller payout",businessMoney(s-f-ship-extra),
        "Platform fee ${businessMoney(f)} • Total deductions ${businessMoney(f+ship+extra)}. Excludes any unentered taxes, refunds or promotional charges.")
}

@Composable
private fun MarketingTool() {
    var spend by remember { mutableStateOf("10000") }
    var revenue by remember { mutableStateOf("35000") }
    var clicks by remember { mutableStateOf("2000") }
    var impressions by remember { mutableStateOf("50000") }
    var conversions by remember { mutableStateOf("80") }
    val s=spend.toDoubleOrNull()?:0.0; val r=revenue.toDoubleOrNull()?:0.0
    val cl=clicks.toDoubleOrNull()?:0.0; val im=impressions.toDoubleOrNull()?:0.0
    val cv=conversions.toDoubleOrNull()?:0.0
    Text("Marketing Metrics",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.SemiBold)
    BusinessField("Ad spend (₹)",spend){spend=it}
    BusinessField("Revenue attributed to ads (₹)",revenue){revenue=it}
    BusinessField("Clicks",clicks){clicks=it}
    BusinessField("Impressions",impressions){impressions=it}
    BusinessField("Conversions",conversions){conversions=it}
    BusinessResult("ROAS",String.format(Locale.US,"%.2fx",if(s>0)r/s else 0.0),
        "CPC ${businessMoney(if(cl>0)s/cl else 0.0)} • CTR ${String.format(Locale.US,"%.2f%%",if(im>0)cl/im*100 else 0.0)} • Conversion rate ${String.format(Locale.US,"%.2f%%",if(cl>0)cv/cl*100 else 0.0)}")
}

@Composable
private fun InventoryTool() {
    var daily by remember { mutableStateOf("25") }
    var lead by remember { mutableStateOf("7") }
    var safety by remember { mutableStateOf("50") }
    var units by remember { mutableStateOf("500") }
    var freight by remember { mutableStateOf("2500") }
    val d=daily.toDoubleOrNull()?:0.0; val l=lead.toDoubleOrNull()?:0.0
    val safe=safety.toDoubleOrNull()?:0.0; val u=units.toDoubleOrNull()?:0.0
    val cost=freight.toDoubleOrNull()?:0.0
    Text("Inventory & Logistics",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.SemiBold)
    BusinessField("Average units sold per day",daily){daily=it}
    BusinessField("Supplier lead time (days)",lead){lead=it}
    BusinessField("Safety stock (units)",safety){safety=it}
    BusinessResult("Reorder point","${(d*l+safe).coerceAtLeast(0.0)} units",
        "Reorder when stock reaches expected lead-time demand plus safety stock.")
    HorizontalDivider()
    BusinessField("Shipment quantity (units)",units){units=it}
    BusinessField("Total freight cost (₹)",freight){freight=it}
    BusinessResult("Freight cost per unit",businessMoney(if(u>0)cost/u else 0.0),
        "Estimated freight per unit for the entered shipment quantity.")
}

@Composable
private fun HospitalityTool() {
    var rooms by remember { mutableStateOf("40") }
    var occupied by remember { mutableStateOf("30") }
    var rate by remember { mutableStateOf("2500") }
    var foodCost by remember { mutableStateOf("45000") }
    var covers by remember { mutableStateOf("150") }
    val total=rooms.toDoubleOrNull()?:0.0; val used=occupied.toDoubleOrNull()?:0.0
    val price=rate.toDoubleOrNull()?:0.0; val fc=foodCost.toDoubleOrNull()?:0.0
    val guests=covers.toDoubleOrNull()?:0.0
    val occupancy=if(total>0)used/total*100 else 0.0
    Text("Hospitality",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.SemiBold)
    BusinessField("Available rooms",rooms){rooms=it}
    BusinessField("Occupied rooms",occupied){occupied=it}
    BusinessField("Average daily room rate (₹)",rate){rate=it}
    BusinessResult("Room occupancy",String.format(Locale.US,"%.2f%%",occupancy),
        "Estimated RevPAR ${businessMoney(if(total>0)(used*price)/total else 0.0)} • Room revenue ${businessMoney(used*price)} for the entered period.")
    HorizontalDivider()
    BusinessField("Food cost for period (₹)",foodCost){foodCost=it}
    BusinessField("Meals / covers served",covers){covers=it}
    BusinessResult("Food cost per cover",businessMoney(if(guests>0)fc/guests else 0.0),
        "Average food cost per meal or cover.")
}

@Composable
private fun FreelanceTool() {
    var target by remember { mutableStateOf("80000") }
    var hours by remember { mutableStateOf("120") }
    var expenses by remember { mutableStateOf("10000") }
    var buffer by remember { mutableStateOf("20") }
    val t=target.toDoubleOrNull()?:0.0; val h=hours.toDoubleOrNull()?:0.0
    val e=expenses.toDoubleOrNull()?:0.0; val b=(buffer.toDoubleOrNull()?:0.0)/100
    val rate=if(h>0)(t+e)*(1+b)/h else 0.0
    Text("Freelancing",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.SemiBold)
    BusinessField("Target monthly take-home income (₹)",target){target=it}
    BusinessField("Billable hours per month",hours){hours=it}
    BusinessField("Monthly business expenses (₹)",expenses){expenses=it}
    BusinessField("Buffer for leave / unpaid time (%)",buffer){buffer=it}
    BusinessResult("Suggested hourly rate",businessMoney(rate),
        "Suggested monthly quote for the target: ${businessMoney((t+e)*(1+b))}. Adjust for taxes, platform fees and market rates.")
}
