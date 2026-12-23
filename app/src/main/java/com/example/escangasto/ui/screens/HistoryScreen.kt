package com.example.escangasto.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.escangasto.data.model.ExpenseEntity
import com.example.escangasto.ui.theme.*
import com.example.escangasto.ui.viewmodel.ExpenseViewModel
import java.util.Locale

/** Asigna un icono genérico de Material según la categoría del gasto. */
private fun categoryIcon(category: String): ImageVector = when (category.lowercase()) {
    "transporte" -> Icons.Default.DirectionsCar
    "salud" -> Icons.Default.MedicalServices
    "viajes" -> Icons.Default.Flight
    "ocio" -> Icons.Default.Movie
    else -> Icons.Default.ShoppingCart // Comida / default
}

@Composable
fun HistoryScreen(
    viewModel: ExpenseViewModel,
    onExpenseClick: (ExpenseEntity) -> Unit = {}
) {
    val expenses by viewModel.expenses.collectAsState()
    var quincena by remember { mutableStateOf<Int?>(null) }
    val viewExpenses = remember(expenses, quincena) {
        com.example.escangasto.utils.QuincenaUtils.filterByQuincena(expenses, quincena) { it.date }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        Text(
            text = "Historial de Gastos",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = OnBackground,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
        )

        // Selector de quincena
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp),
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

        if (viewExpenses.isEmpty()) {
            // Estado vacío
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (expenses.isEmpty()) {
                        "No hay gastos registrados.\nPresiona + en la pantalla principal para agregar tu primer ticket."
                    } else {
                        "No hay gastos en esta quincena."
                    },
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
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(viewExpenses, key = { it.id }) { expense ->
                    val icon = categoryIcon(expense.category)
                    val bgColor = categoryColor(expense.category)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SurfaceContainerLowest, RoundedCornerShape(16.dp))
                            .clickable { onExpenseClick(expense) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Icono de categoría circular
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(bgColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = Color(0xFF2D3436),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = expense.merchant,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = OnSurface
                            )
                            Text(
                                text = "${expense.date}, ${expense.time} • ${expense.category}",
                                fontSize = 12.sp,
                                color = OnSurfaceVariant
                            )
                        }
                        Text(
                            text = "-$${String.format(Locale.US, "%.2f", expense.amount)}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FilterChipItem(
    label: String,
    icon: ImageVector,
    showArrow: Boolean = true
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(SurfaceContainerLowest, RoundedCornerShape(20.dp))
            .clickable { /* TODO: implementar filtros */ }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Primary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            color = OnSurface,
            maxLines = 1
        )
        if (showArrow) {
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = null,
                tint = Outline,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
