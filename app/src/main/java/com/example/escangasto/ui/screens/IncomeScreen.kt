package com.example.escangasto.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.escangasto.data.model.IncomeEntity
import com.example.escangasto.ui.theme.*
import com.example.escangasto.ui.viewmodel.ExpenseViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Filtra la entrada del monto: solo dígitos y un punto decimal. */
private fun sanitizeAmount(input: String): String {
    val cleaned = input.filter { it.isDigit() || it == '.' }
    val firstDot = cleaned.indexOf('.')
    return if (firstDot >= 0) {
        val before = cleaned.substring(0, firstDot)
        val after = cleaned.substring(firstDot + 1).filter { it.isDigit() }
        (before + "." + after).trimStart('0').let {
            if (it.startsWith(".")) "0$it" else if (it.isEmpty()) "0" else it
        }
    } else {
        cleaned.trimStart('0').ifEmpty { "0" }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncomeScreen(viewModel: ExpenseViewModel) {
    val incomes by viewModel.incomes.collectAsState()
    val totalIncomes by viewModel.totalIncomesSum.collectAsState()
    val periods by viewModel.financialPeriods.collectAsState()
    val currentPeriod = periods.firstOrNull { it.startIncomeId == viewModel.selectedPeriodStartId }
    val boundaryCount = incomes.count { it.isPeriodBoundary }

    var showAddDialog by remember { mutableStateOf(false) }

    val now = remember {
        SimpleDateFormat("dd MMM yyyy", Locale("es", "MX")).format(Date())
    }
    val nowTime = remember {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        // Encabezado
        Text(
            text = "Ingresos",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = OnBackground,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
        )

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Primary),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp)
        ) {
            Column(Modifier.padding(20.dp)) {
                Text("RESUMEN DEL PERIODO", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = OnPrimary.copy(alpha = .75f))
                Spacer(Modifier.height(6.dp))
                Text(currentPeriod?.label ?: "Configura tu primer pago", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = OnPrimary)
                Spacer(Modifier.height(6.dp))
                Text("$boundaryCount pagos que delimitan periodos", fontSize = 13.sp, color = OnPrimary.copy(alpha = .85f))
            }
        }

        // Total de ingresos
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color(0xFFD0F0C0), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = Color(0xFF2D3436)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Total de Ingresos",
                        fontSize = 14.sp,
                        color = OnSurfaceVariant
                    )
                    Text(
                        text = "$${String.format(Locale.US, "%.2f", totalIncomes ?: 0.0)}",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (incomes.isNotEmpty()) {
            IncomeTrendChart(incomes)
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (incomes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No hay ingresos registrados.\nAgrega tu primer ingreso con el botón +.",
                    color = OnSurfaceVariant,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 96.dp)
            ) {
                items(incomes, key = { it.id }) { income ->
                    IncomeRow(income = income, onDelete = {
                        viewModel.deleteIncome(income)
                    })
                }
            }
        }
    }

    // FAB para agregar ingreso
    Box(modifier = Modifier.fillMaxSize()) {
        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = Primary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Agregar ingreso",
                tint = OnPrimary
            )
        }
    }

    if (showAddDialog) {
        AddIncomeDialog(
            initialDate = now,
            initialTime = nowTime,
            onDismiss = { showAddDialog = false },
            onSave = { concept, amount, date, time, isPeriodBoundary ->
                viewModel.saveIncome(
                    concept = concept,
                    amount = amount,
                    date = date,
                    time = time,
                    isPeriodBoundary = isPeriodBoundary
                )
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun IncomeTrendChart(incomes: List<IncomeEntity>) {
    val points = remember(incomes) { incomes.take(6).reversed().map { it.amount } }
    val max = points.maxOrNull()?.takeIf { it > 0 } ?: 1.0
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest), modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text("Actividad reciente", fontWeight = FontWeight.Bold, color = OnSurface)
            Text("Tus últimos ingresos registrados", fontSize = 12.sp, color = OnSurfaceVariant)
            Spacer(Modifier.height(16.dp))
            Canvas(Modifier.fillMaxWidth().height(104.dp)) {
                val gap = size.width / (points.size * 2f + 1f)
                points.forEachIndexed { index, amount ->
                    val height = (amount / max).toFloat() * size.height
                    drawRoundRect(Primary, topLeft = androidx.compose.ui.geometry.Offset(gap + index * gap * 2f, size.height - height), size = androidx.compose.ui.geometry.Size(gap, height), cornerRadius = androidx.compose.ui.geometry.CornerRadius(gap / 2f, gap / 2f))
                }
            }
        }
    }
}

@Composable
private fun IncomeRow(income: IncomeEntity, onDelete: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceContainerLowest, RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(Color(0xFFD0F0C0), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Wallet,
                contentDescription = null,
                tint = Color(0xFF2D3436),
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = income.concept,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = OnSurface
            )
            Text(
                text = "${income.date}, ${income.time}" + if (income.isPeriodBoundary) " · inicia periodo" else "",
                fontSize = 12.sp,
                color = OnSurfaceVariant
            )
        }
        Text(
            text = "+$${String.format(Locale.US, "%.2f", income.amount)}",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF2E7D32)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.Default.Delete,
            contentDescription = "Eliminar ingreso",
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier
                .size(20.dp)
                .clickable { onDelete() }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddIncomeDialog(
    initialDate: String,
    initialTime: String,
    onDismiss: () -> Unit,
    onSave: (concept: String, amount: Double, date: String, time: String, isPeriodBoundary: Boolean) -> Unit
) {
    var concept by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(initialDate) }
    var time by remember { mutableStateOf(initialTime) }
    var isPeriodBoundary by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceContainerLowest,
        title = {
            Text("Nuevo Ingreso", fontWeight = FontWeight.Bold, color = OnBackground)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = concept,
                    onValueChange = { concept = it },
                    label = { Text("Concepto") },
                    placeholder = { Text("Ej. Nómina, Venta, Transferencia") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = sanitizeAmount(it) },
                    label = { Text("Monto") },
                    prefix = { Text("$") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal
                    )
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("Fecha") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.CalendarToday, null, tint = Outline) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    OutlinedTextField(
                        value = time,
                        onValueChange = { time = it },
                        label = { Text("Hora") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Schedule, null, tint = Outline) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isPeriodBoundary, onCheckedChange = { isPeriodBoundary = it })
                    Text("Este pago inicia un nuevo periodo financiero", fontSize = 13.sp, color = OnSurfaceVariant)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val amountDouble = amount.toDoubleOrNull() ?: 0.0
                    if (concept.isNotBlank() && amountDouble > 0) {
                        onSave(concept.trim(), amountDouble, date.trim(), time.trim(), isPeriodBoundary)
                    }
                }
            ) {
                Text("Guardar", color = Primary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = Outline)
            }
        }
    )
}
