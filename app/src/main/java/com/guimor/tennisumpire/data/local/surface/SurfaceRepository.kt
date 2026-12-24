package com.guimor.tennisumpire.data.local.surface

import com.guimor.tennisumpire.domain.operationresult.MutationResult
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import kotlinx.coroutines.flow.Flow

/**
 * Surfaces are a bounded catalog, so the whole list is exposed as a flow rather than paging.
 */
interface SurfaceRepository {
    fun getAllSurfaces(): Flow<List<Surface>>
    suspend fun insertSurface(surface: Surface): OperationResult<Int>

    /**
     * Inserts a batch atomically, skipping rows whose name already exists.
     */
    suspend fun insertSurfaces(surfaces: List<Surface>): MutationResult
}
