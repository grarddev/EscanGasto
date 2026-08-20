package com.example.escangasto.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.escangasto.data.model.ExpenseEntity
import com.example.escangasto.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.escangasto.utils.OcrResult

/**
 * ViewModel compartido por todas las pantallas de la app.
 * Expone los datos de Room como StateFlow para que Compose
 * los observe de forma reactiva.
 */
class ExpenseViewModel(private val repository: ExpenseRepository) : ViewModel() {

    /** Almacena temporalmente los datos extraídos de un ticket escaneado para ConfirmationScreen */
    var pendingOcrResult by mutableStateOf<OcrResult?>(null)

    /** Lista de todos los gastos, actualizada automáticamente desde SQLite. */
    val expenses = repository.allExpenses.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    /** Suma total de todos los gastos. Null si no hay registros. */
    val totalSum = repository.totalExpensesSum.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    /**
     * Persiste un nuevo gasto o actualiza uno existente en la base de datos.
     */
    fun saveExpense(
        merchant: String,
        amount: Double,
        category: String,
        date: String,
        time: String
    ) {
        viewModelScope.launch {
            repository.insert(
                ExpenseEntity(
                    merchant = merchant,
                    amount = amount,
                    category = category,
                    date = date,
                    time = time
                )
            )
        }
    }

    /**
     * Elimina un gasto de la base de datos.
     */
    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.delete(expense)
        }
    }

    /** Factory para instanciar el ViewModel con dependencias. */
    companion object {
        fun factory(repository: ExpenseRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    ExpenseViewModel(repository) as T
            }
    }
}
