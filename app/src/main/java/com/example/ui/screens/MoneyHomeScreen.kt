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
import kotlin.math.pow

private enum class MoneyTool(val label:String) {
 LOAN("Loans & EMI"), SAVINGS("Savings"), INVESTMENT("Investments"), SCHEMES("Indian Schemes"), SALARY("Salary & Income"), PROPERTY("Property"), BUDGET("Personal Budget")
}
private fun inr(v:Double)=NumberFormat.getCurrencyInstance(Locale("en","IN")).format(v.coerceAtLeast(0.0))

@Composable private fun MoneyField(label:String, value:String, change:(String)->Unit) {
 OutlinedTextField(value,change,label={Text(label)},modifier=Modifier.fillMaxWidth(),singleLine=true)
}
@Composable private fun MoneyOutput(label:String,value:String,detail:String) {
 ElevatedCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
  Text(label,style=MaterialTheme.typography.labelLarge)
  Text(value,style=MaterialTheme.typography.headlineSmall,color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold)
  Text(detail,style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
 }}
}
@Composable fun MoneyHomeScreen() {
 var tab by remember { mutableStateOf(MoneyTool.LOAN) }
 Column(Modifier.fillMaxSize().padding(16.dp)) {
  Text("Money",style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Bold)
  Text("Financial planning calculators",color=MaterialTheme.colorScheme.onSurfaceVariant)
  Row(horizontalArrangement=Arrangement.spacedBy(4.dp)) { MoneyTool.values().take(4).forEach { FilterChip(tab==it,{tab=it},{Text(it.label)}) } }
  Row(horizontalArrangement=Arrangement.spacedBy(4.dp)) { MoneyTool.values().drop(4).forEach { FilterChip(tab==it,{tab=it},{Text(it.label)}) } }
  Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)) {
   when(tab) {
    MoneyTool.LOAN -> LoanTool()
    MoneyTool.SAVINGS -> SavingsTool()
    MoneyTool.INVESTMENT -> SipTool()
    MoneyTool.SCHEMES -> SchemeTool()
    MoneyTool.SALARY -> SalaryTool()
    MoneyTool.PROPERTY -> PropertyTool()
    MoneyTool.BUDGET -> BudgetTool()
   }
  }
 }
}
@Composable private fun LoanTool() {
 var p by remember { mutableStateOf("2500000") }; var rate by remember { mutableStateOf("8.5") }; var years by remember { mutableStateOf("20") }
 val principal=p.toDoubleOrNull()?:0.0; val r=(rate.toDoubleOrNull()?:0.0)/1200; val n=(years.toDoubleOrNull()?:0.0)*12
 val emi=if(principal>0&&n>0) if(r==0.0) principal/n else principal*r*(1+r).pow(n)/((1+r).pow(n)-1) else 0.0
 Text("Loans & EMI",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.SemiBold)
 MoneyField("Loan amount (₹)",p){p=it.filter { c->c.isDigit()||c=='.' }}
 MoneyField("Annual interest rate (%)",rate){rate=it.filter { c->c.isDigit()||c=='.' }}
 MoneyField("Duration (years)",years){years=it.filter(Char::isDigit)}
 MoneyOutput("Monthly EMI",inr(emi),"Total repayment "+inr(emi*n)+" • Interest "+inr((emi*n-principal).coerceAtLeast(0.0)))
}
@Composable private fun SavingsTool() {
 var goal by remember { mutableStateOf("500000") }; var saved by remember { mutableStateOf("50000") }; var months by remember { mutableStateOf("24") }
 val g=goal.toDoubleOrNull()?:0.0; val s=saved.toDoubleOrNull()?:0.0; val m=months.toDoubleOrNull()?:0.0
 Text("Savings Goal",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.SemiBold)
 MoneyField("Target amount (₹)",goal){goal=it.filter { c->c.isDigit()||c=='.' }}
 MoneyField("Already saved (₹)",saved){saved=it.filter { c->c.isDigit()||c=='.' }}
 MoneyField("Months to reach goal",months){months=it.filter(Char::isDigit)}
 MoneyOutput("Save each month",inr(if(m>0)(g-s).coerceAtLeast(0.0)/m else 0.0),"Remaining "+inr((g-s).coerceAtLeast(0.0)))
}
@Composable private fun SipTool() {
 var monthly by remember { mutableStateOf("5000") }; var rate by remember { mutableStateOf("12") }; var years by remember { mutableStateOf("15") }
 val pay=monthly.toDoubleOrNull()?:0.0; val r=(rate.toDoubleOrNull()?:0.0)/1200; val n=(years.toIntOrNull()?:0)*12
 val fv=if(n<=0)0.0 else if(r==0.0)pay*n else pay*((1+r).pow(n)-1)/r*(1+r)
 Text("SIP Investment Projection",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.SemiBold)
 MoneyField("Monthly investment (₹)",monthly){monthly=it.filter { c->c.isDigit()||c=='.' }}
 MoneyField("Expected annual return (%)",rate){rate=it.filter { c->c.isDigit()||c=='.' }}
 MoneyField("Duration (years)",years){years=it.filter(Char::isDigit)}
 MoneyOutput("Projected value",inr(fv),"Invested "+inr(pay*n)+" • Estimated gain "+inr(fv-pay*n)+". Returns are not guaranteed.")
}
@Composable private fun SchemeTool() {
 var deposit by remember { mutableStateOf("100000") }; var rate by remember { mutableStateOf("7.1") }; var years by remember { mutableStateOf("5") }
 val p=deposit.toDoubleOrNull()?:0.0; val r=(rate.toDoubleOrNull()?:0.0)/400; val n=(years.toIntOrNull()?:0)*4
 val maturity=p*(1+r).pow(n)
 Text("Indian Financial Schemes",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.SemiBold)
 Text("Illustrative FD-style quarterly compounding. RD and PPF have separate rules and contribution schedules.",style=MaterialTheme.typography.bodySmall)
 MoneyField("Deposit (₹)",deposit){deposit=it.filter { c->c.isDigit()||c=='.' }}
 MoneyField("Assumed annual rate (%)",rate){rate=it.filter { c->c.isDigit()||c=='.' }}
 MoneyField("Duration (years)",years){years=it.filter(Char::isDigit)}
 MoneyOutput("Estimated maturity value",inr(maturity),"Estimated interest "+inr(maturity-p)+". Verify current official scheme rates and rules.")
}
@Composable private fun SalaryTool() {
 var salary by remember { mutableStateOf("40000") }; var raise by remember { mutableStateOf("10") }; var hours by remember { mutableStateOf("8") }; var days by remember { mutableStateOf("22") }
 val p=salary.toDoubleOrNull()?:0.0; val newPay=p*(1+(raise.toDoubleOrNull()?:0.0)/100); val work=(hours.toDoubleOrNull()?:0.0)*(days.toDoubleOrNull()?:0.0)
 Text("Salary & Income",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.SemiBold)
 MoneyField("Current monthly salary (₹)",salary){salary=it.filter { c->c.isDigit()||c=='.' }}
 MoneyField("Pay raise (%)",raise){raise=it.filter { c->c.isDigit()||c=='.' }}
 MoneyField("Working hours per day",hours){hours=it.filter { c->c.isDigit()||c=='.' }}
 MoneyField("Working days per month",days){days=it.filter(Char::isDigit)}
 MoneyOutput("New monthly salary",inr(newPay),"Annual income "+inr(newPay*12)+" • Approx hourly pay "+inr(if(work>0)newPay/work else 0.0))
}
@Composable private fun PropertyTool() {
 var price by remember { mutableStateOf("5000000") }; var rent by remember { mutableStateOf("25000") }; var area by remember { mutableStateOf("1200") }; var down by remember { mutableStateOf("20") }
 val p=price.toDoubleOrNull()?:0.0; val r=rent.toDoubleOrNull()?:0.0; val a=area.toDoubleOrNull()?:0.0
 Text("Property Calculator",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.SemiBold)
 MoneyField("Property price (₹)",price){price=it.filter { c->c.isDigit()||c=='.' }}
 MoneyField("Expected monthly rent (₹)",rent){rent=it.filter { c->c.isDigit()||c=='.' }}
 MoneyField("Area (sq ft)",area){area=it.filter { c->c.isDigit()||c=='.' }}
 MoneyField("Down payment (%)",down){down=it.filter { c->c.isDigit()||c=='.' }}
 MoneyOutput("Annual rental yield",String.format(Locale.US,"%.2f%%",if(p>0)r*12/p*100 else 0.0),"Down payment "+inr(p*(down.toDoubleOrNull()?:0.0)/100)+" • Price per sq ft "+inr(if(a>0)p/a else 0.0))
}
@Composable private fun BudgetTool() {
 var income by remember { mutableStateOf("50000") }; var needs by remember { mutableStateOf("50") }; var wants by remember { mutableStateOf("30") }; var savings by remember { mutableStateOf("20") }
 val i=income.toDoubleOrNull()?:0.0; val n=needs.toDoubleOrNull()?:0.0; val w=wants.toDoubleOrNull()?:0.0; val s=savings.toDoubleOrNull()?:0.0
 Text("Personal Budget",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.SemiBold)
 MoneyField("Monthly take-home income (₹)",income){income=it.filter { c->c.isDigit()||c=='.' }}
 MoneyField("Needs allocation (%)",needs){needs=it.filter { c->c.isDigit()||c=='.' }}
 MoneyField("Wants allocation (%)",wants){wants=it.filter { c->c.isDigit()||c=='.' }}
 MoneyField("Savings allocation (%)",savings){savings=it.filter { c->c.isDigit()||c=='.' }}
 MoneyOutput("Needs",inr(i*n/100),"Wants "+inr(i*w/100)+" • Savings "+inr(i*s/100)+" • Allocation total "+(n+w+s)+"%")
}
