package com.example.escangasto.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.escangasto.data.model.ExpenseEntity
import com.example.escangasto.ui.theme.*
import com.example.escangasto.ui.viewmodel.ExpenseViewModel
import com.example.escangasto.utils.QuincenaUtils
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

/**
 * Retorna el color de fondo del chip según la categoría del gasto.
 */
fun categoryColor(category: String): Color = when (category.lowercase()) {
    "transporte" -> Color(0xFFCFE6F1)
    "ocio" -> Color(0xFFD0F0C0)
    "salud" -> Color(0xFFFFC0CB)
    "viajes" -> Color(0xFFE8D5B7)
    else -> Color(0xFFEEE0C9) // Comida / default
}

@Composable
fun HomeScreen(
    viewModel: ExpenseViewModel,
    onNavigateToAllTickets: () -> Unit = {},
    onTicketClick: (ExpenseEntity) -> Unit = {}
) {
    // Observar datos reales de Room como State de Compose
    val allExpenses by viewModel.expenses.collectAsState()
    val allIncomes by viewModel.incomes.collectAsState()
    val totalSum by viewModel.totalSum.collectAsState()

    // Selector de quincena: null = todas, 1 = Q1 (1-15), 2 = Q2 (16-fin)
    var quincena by remember { mutableStateOf<Int?>(null) }

    // Filtrar gastos e ingresos según la quincena seleccionada (filtro en memoria)
    val viewExpenses = remember(allExpenses, quincena) {
        QuincenaUtils.filterByQuincena(allExpenses, quincena) { it.date }
    }
    val filteredTotal = viewExpenses.sumOf { it.amount }

    val viewIncomes = remember(allIncomes, quincena) {
        QuincenaUtils.filterByQuincena(allIncomes, quincena) { it.date }
    }
    val filteredIncomesTotal = viewIncomes.sumOf { it.amount }

    // Solo mostrar los 3 más recientes en home
    val recentTickets = viewExpenses.take(3)

    // Calcular porcentajes por categoría a partir de los datos reales
    val groupedByCategory = viewExpenses.groupBy { it.category }
    val categories = listOf("Comida", "Transporte", "Ocio", "Otros")
    val catAmounts = categories.map { cat ->
        groupedByCategory[cat]?.sumOf { it.amount } ?: 0.0
    }
    val grandTotal = catAmounts.sum().takeIf { it > 0 } ?: 1.0
    val catSweeps = catAmounts.map { ((it / grandTotal) * 360f).toFloat() }
    val balance = filteredIncomesTotal - filteredTotal

    // Calcular el mes actual para mostrar en la tarjeta
    val currentMonth = remember {
        val cal = Calendar.getInstance()
        val months = listOf("Ene","Feb","Mar","Abr","May","Jun","Jul","Ago","Sep","Oct","Nov","Dic")
        months[cal.get(Calendar.MONTH)]
    }

    val coroutineScope = rememberCoroutineScope()
    val bellRotation = remember { Animatable(0f) }
    val triggerBellWobble: () -> Unit = {
        coroutineScope.launch {
            bellRotation.animateTo(15f, animationSpec = tween(80, easing = LinearEasing))
            bellRotation.animateTo(-15f, animationSpec = tween(80, easing = LinearEasing))
            bellRotation.animateTo(10f, animationSpec = tween(80, easing = LinearEasing))
            bellRotation.animateTo(-10f, animationSpec = tween(80, easing = LinearEasing))
            bellRotation.animateTo(5f, animationSpec = tween(80, easing = LinearEasing))
            bellRotation.animateTo(0f, animationSpec = tween(80, easing = LinearEasing))
        }
    }

    var selectedCategoryIndex by remember { mutableStateOf(-1) }

    val thickness1 by animateFloatAsState(targetValue = if (selectedCategoryIndex == 0) 28f else if (selectedCategoryIndex == -1) 20f else 14f, label = "t1")
    val thickness2 by animateFloatAsState(targetValue = if (selectedCategoryIndex == 1) 28f else if (selectedCategoryIndex == -1) 20f else 14f, label = "t2")
    val thickness3 by animateFloatAsState(targetValue = if (selectedCategoryIndex == 2) 28f else if (selectedCategoryIndex == -1) 20f else 14f, label = "t3")
    val thickness4 by animateFloatAsState(targetValue = if (selectedCategoryIndex == 3) 28f else if (selectedCategoryIndex == -1) 20f else 14f, label = "t4")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp)
    ) {
        // Encabezado
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "¡Hola, Usuario!",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnBackground
                    )
                    Text(
                        text = "Resumen de tus finanzas este mes.",
                        fontSize = 14.sp,
                        color = OnSurfaceVariant
                    )
                }
                IconButton(
                    onClick = triggerBellWobble,
                    modifier = Modifier
                        .size(40.dp)
                        .background(SurfaceContainerLowest, CircleShape)
                        .graphicsLayer(rotationZ = bellRotation.value)
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Notificaciones",
                        tint = Primary
                    )
                }
            }
        }

        // Tarjeta de Gasto Total — datos reales
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Secondary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp)
                ) {
                    Canvas(modifier = Modifier.align(Alignment.TopEnd)) {
                        drawCircle(
                            color = SecondaryContainer.copy(alpha = 0.2f),
                            radius = 120.dp.toPx()
                        )
                    }
                    Column(modifier = Modifier.align(Alignment.CenterStart)) {
                        Text(
                            text = if (quincena == null) "Gasto total" else "Gasto total $currentMonth",
                            fontSize = 14.sp,
                            color = OnSecondary.copy(alpha = 0.9f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        // Mostrar suma real formateada, o $0.00 si no hay datos
                        Text(
                            text = "$${String.format(Locale.US, "%.2f", filteredTotal)}",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(OnSecondary.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.TrendingUp,
                                contentDescription = null,
                                tint = OnSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
Text(
                                text = "${viewExpenses.size} tickets registrados",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = OnSecondary
                            )
                        }
                    }
                }
            }
        }

        // Selector de quincena
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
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
        }

        // Tarjeta de Balance — ingresos menos gastos
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = PrimaryContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(135.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Canvas(modifier = Modifier.align(Alignment.BottomEnd)) {
                        drawCircle(
                            color = Primary.copy(alpha = 0.15f),
                            radius = 100.dp.toPx()
                        )
                    }
                    Column(modifier = Modifier.align(Alignment.CenterStart)) {
                        Text(
                            text = if (quincena == null) "Balance total" else "Balance de la quincena",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$${String.format(Locale.US, "%.2f", balance)}",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (balance >= 0) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Ingresos: $${String.format(Locale.US, "%.2f", filteredIncomesTotal)}   ·   Gastos: $${String.format(Locale.US, "%.2f", filteredTotal)}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        // Gráfico de Dona — proporciones calculadas desde datos reales
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Gastos por Categoría",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnBackground,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Box(
                        modifier = Modifier.size(160.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (viewExpenses.isEmpty()) {
                            // Estado vacío: dona gris completa
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawArc(
                                    color = SurfaceVariant,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 20.dp.toPx())
                                )
                            }
                        } else {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                var startAngle = -90f
                                val arcColors = listOf(Primary, TertiaryContainer, Secondary, SurfaceVariant)
                                catSweeps.forEachIndexed { i, sweep ->
                                    if (sweep > 0f) {
                                        drawArc(
                                            color = arcColors[i],
                                            startAngle = startAngle,
                                            sweepAngle = sweep,
                                            useCenter = false,
                                            style = Stroke(
                                                width = when (selectedCategoryIndex) {
                                                    i -> 28.dp.toPx()
                                                    -1 -> 20.dp.toPx()
                                                    else -> 14.dp.toPx()
                                                }
                                            )
                                        )
                                        startAngle += sweep
                                    }
                                }
                            }
                        }

                        // Texto central reactivo
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) { selectedCategoryIndex = -1 }
                        ) {
                            val centerTitle = when (selectedCategoryIndex) {
                                0 -> "Comida"
                                1 -> "Transporte"
                                2 -> "Ocio"
                                3 -> "Otros"
                                else -> "Total"
                            }
                            val centerValue = if (viewExpenses.isEmpty()) {
                                "Sin datos"
                            } else when (selectedCategoryIndex) {
                                in 0..3 -> {
                                    val pct = if (grandTotal > 0) (catAmounts[selectedCategoryIndex] / grandTotal * 100).toInt() else 0
                                    "$pct%"
                                }
                                else -> "100%"
                            }
                            Text(text = centerTitle, fontSize = 12.sp, color = OnSurfaceVariant)
                            Text(text = centerValue, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Primary)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        val arcColors = listOf(Primary, TertiaryContainer, Secondary, SurfaceVariant)
                        categories.forEachIndexed { i, cat ->
                            CategoryLegendItem(
                                color = arcColors[i],
                                name = cat,
                                isSelected = selectedCategoryIndex == i,
                                onClick = { selectedCategoryIndex = if (selectedCategoryIndex == i) -1 else i }
                            )
                        }
                    }
                }
            }
        }

        // Encabezado de últimos tickets
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Últimos tickets",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnBackground
                )
                TextButton(onClick = onNavigateToAllTickets) {
                    Text(text = "Ver todos", color = Primary)
                }
            }
        }

        // Estado vacío
        if (recentTickets.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Aún no tienes tickets.\nPresiona + para añadir uno.",
                        color = OnSurfaceVariant,
                        fontSize = 14.sp
                    )
                }
            }
        }

        // Lista de tickets reales
        items(recentTickets, key = { it.id }) { ticket ->
            val interactionSource = remember { MutableInteractionSource() }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceContainerLowest, RoundedCornerShape(12.dp))
                    .clickable(
                        interactionSource = interactionSource,
                        indication = LocalIndication.current
                    ) { onTicketClick(ticket) }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(SurfaceContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = ticket.merchant.take(1).uppercase(),
                        fontWeight = FontWeight.Bold,
                        color = Primary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ticket.merchant,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnBackground
                    )
                    Text(
                        text = "${ticket.date}, ${ticket.time}",
                        fontSize = 12.sp,
                        color = OnSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "-$${String.format(Locale.US, "%.2f", ticket.amount)}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .background(categoryColor(ticket.category), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = ticket.category,
                            fontSize = 10.sp,
                            color = OnBackground
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryLegendItem(
    color: Color,
    name: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(targetValue = if (isSelected) 1.15f else 1.0f, label = "legendScale")

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .graphicsLayer(scaleX = scale, scaleY = scale)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = name,
            fontSize = 11.sp,
            color = if (isSelected) Primary else OnSurface,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}
