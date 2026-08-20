package com.example.escangasto.data.repository

import com.example.escangasto.data.local.CategoryDao
import com.example.escangasto.data.local.ExpenseDao
import com.example.escangasto.data.local.IncomeDao
import com.example.escangasto.data.model.CategoryEntity
import com.example.escangasto.data.model.ExpenseEntity
import com.example.escangasto.data.model.IncomeEntity
import kotlinx.coroutines.flow.Flow

/**
 * Repositorio que unifica el acceso a datos de gastos, ingresos y categorías.
 */
class ExpenseRepository(
    private val expenseDao: ExpenseDao,
    private val incomeDao: IncomeDao,
    private val categoryDao: CategoryDao
) {

    val allExpenses: Flow<List<ExpenseEntity>> = expenseDao.getAllExpenses()

    val totalExpensesSum: Flow<Double?> = expenseDao.getTotalExpensesSum()

    val allIncomes: Flow<List<IncomeEntity>> = incomeDao.getAllIncomes()

    val totalIncomesSum: Flow<Double?> = incomeDao.getTotalIncomesSum()

    val allCategories: Flow<List<CategoryEntity>> = categoryDao.getAllCategories()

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

    /**
     * Inserta o actualiza un ingreso.
     */
    suspend fun insertIncome(income: IncomeEntity) {
        incomeDao.insertIncome(income)
    }

    /**
     * Elimina un ingreso.
     */
    suspend fun deleteIncome(income: IncomeEntity) {
        incomeDao.deleteIncome(income)
    }

    /**
     * Inserta una nueva categoría (ignora si el nombre ya existe).
     */
    suspend fun insertCategory(category: CategoryEntity) {
        categoryDao.insertCategory(category)
    }
}