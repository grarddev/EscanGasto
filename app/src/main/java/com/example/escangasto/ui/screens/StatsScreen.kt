package com.example.escangasto.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.escangasto.ui.theme.*
import com.example.escangasto.ui.viewmodel.ExpenseViewModel
import com.example.escangasto.utils.QuincenaUtils
import java.util.Locale

@Composable
fun StatsScreen(
    viewModel: ExpenseViewModel,
    onBackClick: () -> Unit = {}
) {
    val expenses by viewModel.expenses.collectAsState()
    val totalSum by viewModel.totalSum.collectAsState()

    // Selector de quincena: null = todas, 1 = Q1 (1-15), 2 = Q2 (16-fin)
    var quincena by remember { mutableStateOf<Int?>(null) }

    // Filtrar gastos según la quincena seleccionada (filtro en memoria)
    val filteredExpenses = remember(expenses, quincena) {
        QuincenaUtils.filterByQuincena(expenses, quincena) { it.date }
    }

    // Agrupar gastos por categoría y calcular totales reales
    val categories = listOf("Comida", "Transporte", "Ocio", "Otros", "Salud", "Viajes")
    val groupedByCategory = filteredExpenses.groupBy { it.category }
    val catTotals = categories.associateWith { cat ->
        groupedByCategory[cat]?.sumOf { it.amount } ?: 0.0
    }

    val totalIncomes by viewModel.totalIncomesSum.collectAsState()

    // El presupuesto mensual se define dinámicamente como la suma de ingresos registrados.
    // Si no hay ingresos, se asume un fallback de 1000.0.
    val budgetTotal = if (totalIncomes != null && totalIncomes!! > 0.0) totalIncomes!! else 1000.0
    val totalGastado = filteredExpenses.sumOf { it.amount }
    val budgetProgress = if (budgetTotal > 0.0) (totalGastado / budgetTotal).coerceIn(0.0, 1.0).toFloat() else 0f

    // Calcular puntos del gráfico de línea basados en los últimos 6 gastos
    val lastSixExpenses = filteredExpenses.takeLast(6)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        // Cabecera
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Volver",
                    tint = OnBackground
                )
            }
            Text(
                text = "Estadísticas",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = OnBackground
            )
            IconButton(onClick = { /* Compartir */ }) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Compartir",
                    tint = OnBackground
                )
            }
        }

        // Selector de quincena
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                null to "Todas",
                1 to "Q1 (1-15)",
                2 to "Q2 (16-31)"
            ).forEach { (q, label) ->
                val selected = quincena == q
                FilterChip(
                    selected = selected,
                    onClick = { quincena = q },
                    label = { Text(label, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        containerColor = SurfaceContainerLowest,
                        labelColor = OnSurfaceVariant
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // Tarjeta de Presupuesto — datos reales
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(text = "Presupuesto mensual", fontSize = 12.sp, color = OnSurfaceVariant)
                                Text(
                                    text = "$${String.format(Locale.US, "%.2f", budgetTotal)}",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = OnSurface
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = "Total gastado", fontSize = 12.sp, color = OnSurfaceVariant)
                                Text(
                                    text = "$${String.format(Locale.US, "%.2f", totalGastado)}",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Primary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        LinearProgressIndicator(
                            progress = { budgetProgress },
                            color = if (budgetProgress > 0.9f) MaterialTheme.colorScheme.error else Primary,
                            trackColor = SurfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Has consumido el ${(budgetProgress * 100).toInt()}% de tu presupuesto",
                            fontSize = 11.sp,
                            color = OnSurfaceVariant
                        )
                    }
                }
            }

            // Gráfico de tendencia — últimos gastos reales
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Tendencia (últimos ${lastSixExpenses.size} gastos)",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnBackground
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        if (lastSixExpenses.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Sin datos para mostrar",
                                    color = OnSurfaceVariant,
                                    fontSize = 13.sp
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val w = size.width
                                    val h = size.height
                                    val maxAmt = lastSixExpenses.maxOf { it.amount }
                                    val minAmt = lastSixExpenses.minOf { it.amount }
                                    val range = (maxAmt - minAmt).takeIf { it > 0 } ?: 1.0

                                    // Calcular puntos normalizados en el canvas
                                    val pts = lastSixExpenses.mapIndexed { i, exp ->
                                        val x = if (lastSixExpenses.size == 1) w / 2
                                        else (i.toFloat() / (lastSixExpenses.size - 1)) * w
                                        val y = h - ((exp.amount - minAmt) / range * h * 0.8 + h * 0.1).toFloat()
                                        Pair(x, y)
                                    }

                                    val strokePath = Path().apply {
                                        moveTo(pts[0].first, pts[0].second)
                                        for (i in 1 until pts.size) lineTo(pts[i].first, pts[i].second)
                                    }
                                    val fillPath = Path().apply {
                                        moveTo(pts[0].first, pts[0].second)
                                        for (i in 1 until pts.size) lineTo(pts[i].first, pts[i].second)
                                        lineTo(w, h); lineTo(0f, h); close()
                                    }

                                    drawPath(
                                        path = fillPath,
                                        brush = Brush.verticalGradient(
                                            colors = listOf(Primary.copy(alpha = 0.5f), Color.Transparent),
                                            startY = 0f, endY = h
                                        )
                                    )
                                    drawPath(path = strokePath, color = Primary, style = Stroke(width = 3.dp.toPx()))
                                    pts.forEach { pt ->
                                        drawCircle(color = Color.White, radius = 4.dp.toPx(), center = androidx.compose.ui.geometry.Offset(pt.first, pt.second))
                                        drawCircle(color = Primary, radius = 4.dp.toPx(), center = androidx.compose.ui.geometry.Offset(pt.first, pt.second), style = Stroke(width = 2.dp.toPx()))
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            lastSixExpenses.forEach { exp ->
                                Text(text = exp.merchant.take(4), fontSize = 9.sp, color = Outline)
                            }
                        }
                    }
                }
            }

            // Resumen por categorías reales
            item {
                Text(
                    text = "Por Categoría",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnBackground,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(categories.filter { (catTotals[it] ?: 0.0) > 0 }) { cat ->
                val amount = catTotals[cat] ?: 0.0
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceContainerLowest, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(categoryColor(cat), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Receipt,
                            contentDescription = null,
                            tint = Color(0xFF2D3436),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = cat, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = OnSurface)
                        Text(
                            text = "${groupedByCategory[cat]?.size ?: 0} transacciones",
                            fontSize = 11.sp,
                            color = OnSurfaceVariant
                        )
                    }
                    Text(
                        text = "$${String.format(Locale.US, "%.2f", amount)}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnSurface
                    )
                }
            }

            // Estado vacío de categorías
            if (filteredExpenses.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Agrega gastos para ver tus estadísticas.",
                            color = OnSurfaceVariant,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}
