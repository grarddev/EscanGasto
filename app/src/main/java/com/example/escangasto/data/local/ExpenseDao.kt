package com.example.escangasto.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.escangasto.data.model.ExpenseEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) para interactuar con la tabla de gastos en SQLite.
 */
@Dao
interface ExpenseDao {
    /**
     * Obtiene todos los gastos ordenados cronológicamente por ID descendente (más nuevos primero).
     */
    @Query("SELECT * FROM expenses ORDER BY id DESC")
    fun getAllExpenses(): Flow<List<ExpenseEntity>>

    /**
     * Obtiene el gasto total del mes actual (o todos los gastos si no se filtra).
     */
    @Query("SELECT SUM(amount) FROM expenses")
    fun getTotalExpensesSum(): Flow<Double?>

    /**
     * Inserta un nuevo gasto o actualiza uno existente si hay conflicto de clave primaria.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity): Long

    /**
     * Elimina un gasto de la base de datos.
     */
    @Delete
    suspend fun deleteExpense(expense: ExpenseEntity)
}
