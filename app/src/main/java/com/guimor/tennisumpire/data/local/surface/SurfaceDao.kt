package com.guimor.tennisumpire.data.local.surface

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface SurfaceDao {
    @Query("SELECT * FROM Surface ORDER BY name ASC")
    fun getAllSurfaces(): Flow<List<Surface>>

    @Query("SELECT name FROM Surface")
    suspend fun getSurfaceNames(): List<String>

    @Insert
    suspend fun insertSurface(surface: Surface): Long

    @Insert
    @Transaction
    suspend fun insertSurfaces(surfaces: List<Surface>)
}
