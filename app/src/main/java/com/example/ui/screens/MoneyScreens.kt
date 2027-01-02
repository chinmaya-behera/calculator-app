package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.pow

private enum class MoneyTool(val title: String, val description: String) {
    LOAN("Loans & EMI", "Estimate monthly payments, total interest and loan duration."),
    SAVINGS("Savings", "Find how much to save each month to reach a target."),
    INVESTMENT("Investments", "Project SIP growth, annual returns and inflation impact."),
    SCHEMES("Indian Financial Schemes", "Estimate maturity amounts for FD, RD and PPF accounts."),
    SALARY("Salary & Income", "Calculate pay raises, overtime and hourly or monthly earnings."),
    PROPERTY("Property", "Estimate rental yield, down payments and price per square foot."),
    BUDGET("Personal Budget", "Divide income across expenses and estimate emergency savings.")
}

@Composable
fun MoneyHomeScreen(modifier: Modifier = Modifier) {
    var selected by remember { mutableStateOf<MoneyTool?>(null) }
    BackHandler(enabled = selected != null) { selected = null }
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp)) {
        if (selected == null) {
            Text("Money", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Practical calculators for everyday financial planning.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(14.dp))
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MoneyTool.values().forEach { tool ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable { selected = tool },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    ) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(when(tool) {
                                MoneyTool.LOAN -> Icons.Default.AccountBalance
                                MoneyTool.SAVINGS -> Icons.Default.Savings
                                MoneyTool.INVESTMENT -> Icons.Default.TrendingUp
                                MoneyTool.SCHEMES -> Icons.Default.AssuredWorkload
                                MoneyTool.SALARY -> Icons.Default.Payments
                                MoneyTool.PROPERTY -> Icons.Default.Home
                                MoneyTool.BUDGET -> Icons.Default.PieChart
                            }, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                            Column(Modifier.weight(1f)) {
                                Text(tool.title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
                                Text(tool.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Default.ChevronRight, "Open")
                        }
                    }
                }
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { selected = null }) { Icon(Icons.Default.ArrowBack, "Back") }
                Text(selected!!.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (selected!!) {
                    MoneyTool.LOAN -> LoanMoneyTool()
                    MoneyTool.SAVINGS -> SavingsMoneyTool()
                    MoneyTool.INVESTMENT -> InvestmentMoneyTool()
                    MoneyTool.SCHEMES -> SchemesMoneyTool()
                    MoneyTool.SALARY -> SalaryMoneyTool()
                    MoneyTool.PROPERTY -> PropertyMoneyTool()
                    MoneyTool.BUDGET -> BudgetMoneyTool()
                }
            }
        }
    }
}

@Composable
private fun MoneyInput(label: String, value: String, onValue: (String) -> Unit) {
    OutlinedTextField(value, onValue, label = { Text(label) }, singleLine = true, modifier = Modifier.fillMaxWidth())
}

@Composable
private fun MoneyResult(label: String, value: Double, note: String = "", percentage: Boolean = false) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.primaryContainer) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, color = MaterialTheme.colorScheme.onPrimaryContainer)
            val formatted = "%,.2f".format(java.util.Locale("en", "IN"), value)
            Text(if (percentage) "$formatted%" else "₹$formatted", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            if (note.isNotBlank()) Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
        }
    }
}

@Composable
private fun LoanMoneyTool() {
    var principal by remember { mutableStateOf("500000") }; var rate by remember { mutableStateOf("9") }; var years by remember { mutableStateOf("5") }
    val p=principal.toDoubleOrNull()?:0.0; val r=(rate.toDoubleOrNull()?:0.0)/1200; val n=((years.toDoubleOrNull()?:0.0)*12).toInt()
    val emi=if(p>0 && n>0) if(r==0.0) p/n else p*r*(1+r).pow(n)/( (1+r).pow(n)-1) else 0.0
    MoneyInput("Loan amount (₹)",principal){principal=it.filter{c->c.isDigit()||c=='.'}}
    MoneyInput("Annual interest rate (%)",rate){rate=it.filter{c->c.isDigit()||c=='.'}}
    MoneyInput("Duration (years)",years){years=it.filter(Char::isDigit)}
    MoneyResult("Monthly EMI",emi,"Total payment ₹%,.2f · Interest ₹%,.2f".format(java.util.Locale("en","IN"),emi*n, (emi*n-p).coerceAtLeast(0.0)))
}

@Composable
private fun SavingsMoneyTool() {
    var target by remember { mutableStateOf("100000") }; var saved by remember { mutableStateOf("20000") }; var months by remember { mutableStateOf("12") }
    val t=target.toDoubleOrNull()?:0.0; val s=saved.toDoubleOrNull()?:0.0; val m=months.toDoubleOrNull()?:0.0
    MoneyInput("Savings target (₹)",target){target=it.filter{c->c.isDigit()||c=='.'}}
    MoneyInput("Already saved (₹)",saved){saved=it.filter{c->c.isDigit()||c=='.'}}
    MoneyInput("Months to target",months){months=it.filter(Char::isDigit)}
    MoneyResult("Save each month",if(m>0)((t-s).coerceAtLeast(0.0)/m) else 0.0,"Remaining target: ₹%,.2f".format(java.util.Locale("en","IN"),(t-s).coerceAtLeast(0.0)))
}

@Composable
private fun InvestmentMoneyTool() {
    var monthly by remember { mutableStateOf("5000") }; var rate by remember { mutableStateOf("12") }; var years by remember { mutableStateOf("10") }; var inflation by remember { mutableStateOf("6") }
    val p=monthly.toDoubleOrNull()?:0.0; val n=((years.toDoubleOrNull()?:0.0)*12).toInt(); val r=(rate.toDoubleOrNull()?:0.0)/1200
    val fv=if(n>0) if(r==0.0)p*n else p*((1+r).pow(n)-1)/r*(1+r) else 0.0
    val infl=(inflation.toDoubleOrNull()?:0.0)/100
    val real=if((years.toDoubleOrNull() ?: 0.0) > 0) fv/(1+infl).pow(years.toDoubleOrNull()?:0.0) else fv
    MoneyInput("Monthly SIP (₹)",monthly){monthly=it.filter{c->c.isDigit()||c=='.'}}
    MoneyInput("Expected annual return (%)",rate){rate=it.filter{c->c.isDigit()||c=='.'}}
    MoneyInput("Years",years){years=it.filter(Char::isDigit)}
    MoneyInput("Inflation rate (%)",inflation){inflation=it.filter{c->c.isDigit()||c=='.'}}
    MoneyResult("Projected SIP value",fv,"Invested ₹%,.2f · Inflation-adjusted value ₹%,.2f".format(java.util.Locale("en","IN"),p*n,real))
}

@Composable
private fun SchemesMoneyTool() {
    var scheme by remember { mutableStateOf("FD") }; var amount by remember { mutableStateOf("100000") }; var rate by remember { mutableStateOf("7") }; var years by remember { mutableStateOf("5") }; var monthly by remember { mutableStateOf("2000") }
    val p=amount.toDoubleOrNull()?:0.0; val r=(rate.toDoubleOrNull()?:0.0)/100; val y=years.toDoubleOrNull()?:0.0; val m=monthly.toDoubleOrNull()?:0.0
    val maturity=when(scheme) { "RD" -> { val months=(y*12).toInt(); val mr=r/4; (1..months).sumOf { m*(1+mr).pow((months-it+1).toDouble()/3.0) } }; "PPF" -> { var balance=0.0; repeat((y.toInt()).coerceIn(0,100)){balance=(balance+p)* (1+r)}; balance }; else -> p*(1+r/4).pow(4*y) }
    Text("Scheme")
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) { listOf("FD","RD","PPF").forEach { FilterChip(scheme==it,{scheme=it},label={Text(it)}) } }
    if(scheme=="RD") MoneyInput("Monthly deposit (₹)",monthly){monthly=it.filter{c->c.isDigit()||c=='.'}} else MoneyInput("Deposit / annual PPF contribution (₹)",amount){amount=it.filter{c->c.isDigit()||c=='.'}}
    MoneyInput("Annual interest rate (%)",rate){rate=it.filter{c->c.isDigit()||c=='.'}}
    MoneyInput("Years",years){years=it.filter(Char::isDigit)}
    MoneyResult("Estimated maturity amount",maturity,"Illustrative estimate; actual scheme rates and rules may differ.")
}

@Composable
private fun SalaryMoneyTool() {
    var salary by remember { mutableStateOf("30000") }; var raise by remember { mutableStateOf("10") }; var hours by remember { mutableStateOf("8") }; var days by remember { mutableStateOf("22") }; var overtime by remember { mutableStateOf("0") }
    val s=salary.toDoubleOrNull()?:0.0; val h=hours.toDoubleOrNull()?:0.0; val d=days.toDoubleOrNull()?:0.0; val ot=overtime.toDoubleOrNull()?:0.0
    val raised=s*(1+(raise.toDoubleOrNull()?:0.0)/100); val hourly=if(h*d>0)s/(h*d) else 0.0
    MoneyInput("Monthly salary (₹)",salary){salary=it.filter{c->c.isDigit()||c=='.'}}
    MoneyInput("Pay raise (%)",raise){raise=it.filter{c->c.isDigit()||c=='.'}}
    MoneyInput("Working hours per day",hours){hours=it.filter{c->c.isDigit()||c=='.'}}
    MoneyInput("Working days per month",days){days=it.filter{c->c.isDigit()||c=='.'}}
    MoneyInput("Overtime hours per month",overtime){overtime=it.filter{c->c.isDigit()||c=='.'}}
    MoneyResult("Salary after raise",raised,"Hourly base ₹%,.2f · Estimated pay with 1.5× overtime ₹%,.2f".format(java.util.Locale("en","IN"),hourly,raised+hourly*1.5*ot))
}

@Composable
private fun PropertyMoneyTool() {
    var price by remember { mutableStateOf("5000000") }; var area by remember { mutableStateOf("1000") }; var rent by remember { mutableStateOf("20000") }; var down by remember { mutableStateOf("20") }
    val p=price.toDoubleOrNull()?:0.0; val a=area.toDoubleOrNull()?:0.0; val r=rent.toDoubleOrNull()?:0.0; val dp=(down.toDoubleOrNull()?:0.0)/100
    MoneyInput("Property price (₹)",price){price=it.filter{c->c.isDigit()||c=='.'}}
    MoneyInput("Area (sq ft)",area){area=it.filter{c->c.isDigit()||c=='.'}}
    MoneyInput("Monthly rent (₹)",rent){rent=it.filter{c->c.isDigit()||c=='.'}}
    MoneyInput("Down payment (%)",down){down=it.filter{c->c.isDigit()||c=='.'}}
    MoneyResult(
        label = "Annual rental yield",
        value = if (p > 0) r * 12 / p * 100 else 0.0,
        note = "Price per sq ft ₹%,.2f · Down payment ₹%,.2f".format(
            java.util.Locale("en", "IN"), if (a > 0) p / a else 0.0, p * dp
        ),
        percentage = true
    )
}

@Composable
private fun BudgetMoneyTool() {
    var income by remember { mutableStateOf("50000") }; var needs by remember { mutableStateOf("25000") }; var wants by remember { mutableStateOf("10000") }; var savings by remember { mutableStateOf("10000") }; var emergencyMonths by remember { mutableStateOf("6") }
    val i=income.toDoubleOrNull()?:0.0; val n=needs.toDoubleOrNull()?:0.0; val w=wants.toDoubleOrNull()?:0.0; val s=savings.toDoubleOrNull()?:0.0
    MoneyInput("Monthly income (₹)",income){income=it.filter{c->c.isDigit()||c=='.'}}
    MoneyInput("Needs / essentials (₹)",needs){needs=it.filter{c->c.isDigit()||c=='.'}}
    MoneyInput("Wants / lifestyle (₹)",wants){wants=it.filter{c->c.isDigit()||c=='.'}}
    MoneyInput("Monthly savings (₹)",savings){savings=it.filter{c->c.isDigit()||c=='.'}}
    MoneyInput("Emergency fund months",emergencyMonths){emergencyMonths=it.filter(Char::isDigit)}
    MoneyResult("Unallocated balance",(i-n-w-s),"Emergency fund target ₹%,.2f".format(java.util.Locale("en","IN"),n*(emergencyMonths.toDoubleOrNull()?:0.0)))
}
