package com.example.escangasto.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.escangasto.utils.FinancialPeriod

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeriodSelector(
    periods: List<FinancialPeriod>,
    selectedStartId: Long?,
    onSelected: (Long?) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val selected = periods.firstOrNull { it.startIncomeId == selectedStartId }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }, modifier = modifier) {
        OutlinedTextField(
            value = selected?.label ?: "Todos los movimientos",
            onValueChange = {}, readOnly = true, singleLine = true,
            label = { androidx.compose.material3.Text("Periodo financiero") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth().padding(horizontal = 20.dp)
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(text = { androidx.compose.material3.Text("Todos los movimientos") }, onClick = {
                onSelected(null); expanded = false
            })
            periods.forEach { period ->
                DropdownMenuItem(text = { androidx.compose.material3.Text(period.label) }, onClick = {
                    onSelected(period.startIncomeId); expanded = false
                })
            }
        }
    }
}
