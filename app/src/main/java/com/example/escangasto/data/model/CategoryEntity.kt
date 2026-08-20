package com.example.escangasto.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Representa una categoría de gasto, incluyendo las creadas por el usuario.
 *
 * @property id Identificador único autoincrementable.
 * @property name Nombre de la categoría (único).
 */
@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String
)
