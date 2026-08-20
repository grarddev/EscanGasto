package com.example.escangasto.data.repository

import com.example.escangasto.data.local.ExpenseDao
import com.example.escangasto.data.model.ExpenseEntity
import kotlinx.coroutines.flow.Flow

/**
 * Repositorio que unifica el acceso a datos de los gastos.
 */
class ExpenseRepository(private val expenseDao: ExpenseDao) {

    val allExpenses: Flow<List<ExpenseEntity>> = expenseDao.getAllExpenses()

    val totalExpensesSum: Flow<Double?> = expenseDao.getTotalExpensesSum()

    /**
     * Inserta o actualiza un gasto.
     */
    suspend fun insert(expense: ExpenseEntity) {
        expenseDao.insertExpense(expense)
    }

    /**
     * Elimina un gasto.
     */
    suspend fun delete(expense: ExpenseEntity) {
        expenseDao.deleteExpense(expense)
    }
}
