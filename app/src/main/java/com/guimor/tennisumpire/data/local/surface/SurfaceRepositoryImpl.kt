package com.guimor.tennisumpire.data.local.surface

import com.guimor.tennisumpire.domain.operationresult.MutationResult
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import kotlinx.coroutines.flow.Flow

class SurfaceRepositoryImpl(
    val surfaceDao: SurfaceDao,
) : SurfaceRepository {
    override fun getAllSurfaces(): Flow<List<Surface>> = surfaceDao.getAllSurfaces()

    override suspend fun insertSurface(surface: Surface): OperationResult<Int> {
        val uid = surfaceDao.insertSurface(surface).toInt()
        return OperationResult.Success(uid)
    }

    override suspend fun insertSurfaces(surfaces: List<Surface>): MutationResult {
        val existingNames = surfaceDao.getSurfaceNames().toSet()
        val newSurfaces = surfaces.filterNot { surface -> surface.name in existingNames }
        if (newSurfaces.isNotEmpty()) surfaceDao.insertSurfaces(newSurfaces)
        return OperationResult.Success(Unit)
    }
}
