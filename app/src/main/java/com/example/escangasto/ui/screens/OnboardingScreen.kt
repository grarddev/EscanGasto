package com.example.escangasto.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.WavingHand
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.escangasto.ui.theme.Primary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OnboardingScreen(onComplete: (name: String, paymentConcept: String, amount: Double, date: String) -> Unit) {
    var page by rememberSaveable { mutableIntStateOf(0) }
    var name by rememberSaveable { mutableStateOf("") }
    var concept by rememberSaveable { mutableStateOf("Pago principal") }
    var amount by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf(SimpleDateFormat("dd MMM yyyy", Locale("es", "MX")).format(Date())) }
    val validPayment = concept.isNotBlank() && (amount.toDoubleOrNull() ?: 0.0) > 0.0
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().padding(28.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(2) { index ->
                    Box(Modifier.height(5.dp).weight(1f).background(if (index <= page) Primary else MaterialTheme.colorScheme.surfaceContainerHighest, RoundedCornerShape(20.dp)))
                }
            }
            AnimatedContent(page, transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(160)) }, label = "onboarding") { current ->
                when (current) {
                    0 -> WelcomePage(name, { name = it })
                    else -> FirstPaymentPage(concept, amount, date, { concept = it }, { amount = it.filter { c -> c.isDigit() || c == '.' } }, { date = it })
                }
            }
            Button(
                onClick = {
                    if (page == 0) page = 1 else onComplete(name.trim(), concept.trim(), amount.toDouble(), date.trim())
                },
                enabled = if (page == 0) name.trim().length >= 2 else validPayment,
                modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(18.dp)
            ) {
                Text(if (page == 0) "Continuar" else "Entrar a mi resumen", fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp)); Icon(if (page == 0) Icons.Default.ArrowForward else Icons.Default.AccountBalanceWallet, null)
            }
        }
    }
}

@Composable private fun WelcomePage(name: String, onNameChange: (String) -> Unit) = Column(verticalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
    Icon(Icons.Default.WavingHand, null, tint = Primary, modifier = Modifier.size(48.dp))
    Spacer(Modifier.height(24.dp))
    Text("Hagamos que tu dinero se sienta claro.", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
    Spacer(Modifier.height(12.dp))
    Text("Primero, ¿cómo te gustaría que te llamemos?", color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(24.dp))
    OutlinedTextField(name, onNameChange, label = { Text("Tu nombre") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
}

@Composable private fun FirstPaymentPage(concept: String, amount: String, date: String, onConcept: (String) -> Unit, onAmount: (String) -> Unit, onDate: (String) -> Unit) = Column(verticalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
    Text("Tu primer pago", fontSize = 30.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(10.dp))
    Text("Marca el pago que inicia tu periodo financiero. Después podrás añadir o mover otros pagos.", color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(24.dp))
    OutlinedTextField(concept, onConcept, label = { Text("Concepto") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
    Spacer(Modifier.height(12.dp))
    OutlinedTextField(amount, onAmount, label = { Text("Monto") }, prefix = { Text("$") }, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
    Spacer(Modifier.height(12.dp))
    OutlinedTextField(date, onDate, label = { Text("Fecha (ej. 10 sep 2026)") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
}
