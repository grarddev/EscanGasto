package com.example.escangasto.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.escangasto.data.model.ExpenseEntity
import com.example.escangasto.ui.components.PeriodSelector
import com.example.escangasto.ui.theme.*
import com.example.escangasto.ui.viewmodel.ExpenseViewModel
import com.example.escangasto.utils.FinancialPeriodUtils
import java.util.Locale

@Composable
fun HistoryScreen(viewModel: ExpenseViewModel, onExpenseClick: (ExpenseEntity) -> Unit = {}) {
    val expenses by viewModel.expenses.collectAsState()
    val periods by viewModel.financialPeriods.collectAsState()
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf<String?>(null) }
    val selected = periods.firstOrNull { it.startIncomeId == viewModel.selectedPeriodStartId }
    val categories = remember(expenses) { expenses.map { it.category }.distinct().sorted() }
    val visible = remember(expenses, selected, query, category) {
        FinancialPeriodUtils.filter(expenses, selected) { it.date }
            .filter { category == null || it.category == category }
            .filter { it.merchant.contains(query, true) || it.category.contains(query, true) }
    }
    Column(Modifier.fillMaxSize().background(Background)) {
        Text("Historial", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = OnBackground,
            modifier = Modifier.padding(20.dp, 16.dp, 20.dp, 8.dp))
        PeriodSelector(periods, viewModel.selectedPeriodStartId, { viewModel.selectedPeriodStartId = it })
        OutlinedTextField(query, { query = it }, label = { Text("Buscar comercio o categoría") },
            leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(20.dp, 10.dp))
        if (categories.isNotEmpty()) androidx.compose.foundation.lazy.LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item { FilterChip(category == null, { category = null }, { Text("Todas") }) }
            items(categories) { item -> FilterChip(category == item, { category = if (category == item) null else item }, { Text(item) }) }
        }
        Text("${visible.size} gastos · $${String.format(Locale.US, "%.2f", visible.sumOf { it.amount })}",
            color = OnSurfaceVariant, fontSize = 13.sp, modifier = Modifier.padding(20.dp, 12.dp))
        if (visible.isEmpty()) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No hay gastos para estos filtros.", color = OnSurfaceVariant)
        } else LazyColumn(Modifier.fillMaxWidth().weight(1f).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 90.dp)) {
            items(visible, key = { it.id }) { expense -> ExpenseRow(expense, { onExpenseClick(expense) }) }
        }
    }
}

@Composable private fun ExpenseRow(expense: ExpenseEntity, onClick: () -> Unit) = Row(
    Modifier.fillMaxWidth().background(SurfaceContainerLowest, RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(12.dp),
    verticalAlignment = Alignment.CenterVertically
) {
    Box(Modifier.size(44.dp).background(categoryColor(expense.category), CircleShape), contentAlignment = Alignment.Center) {
        Icon(Icons.Default.ShoppingCart, null, tint = Color(0xFF2D3436))
    }
    Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) {
        Text(expense.merchant, fontWeight = FontWeight.Bold, color = OnSurface)
        Text("${expense.date} · ${expense.category}", fontSize = 12.sp, color = OnSurfaceVariant)
    }
    Text("-$${String.format(Locale.US, "%.2f", expense.amount)}", fontWeight = FontWeight.Bold, color = OnSurface)
}
