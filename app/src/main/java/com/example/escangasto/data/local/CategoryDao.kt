package com.example.escangasto.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.escangasto.data.model.CategoryEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) para interactuar con la tabla de categorías en SQLite.
 */
@Dao
interface CategoryDao {
    /**
     * Obtiene todas las categorías ordenadas por nombre.
     */
    @Query("SELECT * FROM categories ORDER BY name ASC")
    fun getAllCategories(): Flow<List<CategoryEntity>>

    /**
     * Inserta una nueva categoría o la ignora si ya existe el mismo nombre.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategory(category: CategoryEntity): Long
}