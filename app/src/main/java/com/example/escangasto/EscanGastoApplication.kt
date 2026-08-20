package com.example.escangasto

import android.app.Application
import com.example.escangasto.data.local.AppDatabase
import com.example.escangasto.data.repository.ExpenseRepository

/**
 * Clase Application para inicializar la base de datos y repositorios de forma diferida (lazy).
 */
class EscanGastoApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }
    val repository: ExpenseRepository by lazy {
        ExpenseRepository(database.expenseDao(), database.incomeDao(), database.categoryDao())
    }
}
