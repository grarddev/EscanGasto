package com.example.escangasto.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.escangasto.data.model.IncomeEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) para interactuar con la tabla de ingresos en SQLite.
 */
@Dao
interface IncomeDao {
    /**
     * Obtiene todos los ingresos ordenados cronológicamente por ID descendente (más nuevos primero).
     */
    @Query("SELECT * FROM incomes ORDER BY id DESC")
    fun getAllIncomes(): Flow<List<IncomeEntity>>

    /**
     * Obtiene la suma total de todos los ingresos. Null si no hay registros.
     */
    @Query("SELECT SUM(amount) FROM incomes")
    fun getTotalIncomesSum(): Flow<Double?>

    /**
     * Inserta un nuevo ingreso o actualiza uno existente si hay conflicto de clave primaria.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIncome(income: IncomeEntity): Long

    /**
     * Elimina un ingreso de la base de datos.
     */
    @Delete
    suspend fun deleteIncome(income: IncomeEntity)
}