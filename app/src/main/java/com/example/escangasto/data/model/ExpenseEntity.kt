package com.example.escangasto.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Representa un ticket de gasto guardado en la base de datos local.
 *
 * @property id Identificador único autoincrementable.
 * @property merchant Nombre del comercio o establecimiento.
 * @property amount Monto monetario total del gasto.
 * @property category Categoría del gasto (ej. "Comida", "Transporte", etc.).
 * @property date Fecha en la que ocurrió el gasto en formato legible.
 * @property time Hora en la que ocurrió el gasto.
 */
@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val merchant: String,
    val amount: Double,
    val category: String,
    val date: String,
    val time: String
)
