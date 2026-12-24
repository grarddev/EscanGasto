package com.example.escangasto.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Representa un ingreso registrado en la base de datos local.
 *
 * @property id Identificador único autoincrementable.
 * @property concept Concepto u origen del ingreso (ej. "Sueldo", "Venta").
 * @property amount Monto monetario del ingreso.
 * @property date Fecha en la que ocurrió el ingreso en formato legible.
 * @property time Hora en la que ocurrió el ingreso.
 */
@Entity(tableName = "incomes")
data class IncomeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val concept: String,
    val amount: Double,
    val date: String,
    val time: String,
    /**
     * Un pago delimitador abre un periodo financiero. Los ingresos ordinarios
     * (ventas, reembolsos, etc.) no cambian los limites del periodo.
     */
    val isPeriodBoundary: Boolean = false
)
