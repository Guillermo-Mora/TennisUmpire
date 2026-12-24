package com.guimor.tennisumpire.data.local.surface

import com.guimor.tennisumpire.domain.operationresult.MutationResult
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * In-memory surface repository for previews and tests.
 *
 * The no-argument constructor starts with an empty catalog. Tests can pass their own
 * [surfaces], enqueue results and inject failures without touching production code.
 */
class FakeSurfaceRepository(
    surfaces: List<Surface> = emptyList(),
) : SurfaceRepository {
    private val storedSurfaces = MutableStateFlow(surfaces)
    private val insertResults = ArrayDeque<OperationResult<Int>>()

    val surfaces: List<Surface> get() = storedSurfaces.value

    fun enqueueInsertResult(result: OperationResult<Int>) {
        insertResults.addLast(result)
    }

    fun failNextInsert(error: OperationError = OperationError.Unexpected()) {
        enqueueInsertResult(OperationResult.Failure(error))
    }

    override fun getAllSurfaces(): Flow<List<Surface>> =
        storedSurfaces.map { surfaces -> surfaces.sortedBy { it.name } }

    override suspend fun insertSurface(surface: Surface): OperationResult<Int> {
        val queued = insertResults.removeFirstOrNull()
        if (queued is OperationResult.Failure) return queued

        val current = storedSurfaces.value
        val nextUid = (current.maxOfOrNull { it.uid } ?: 0) + 1
        val inserted = surface.copy(uid = if (surface.uid == 0) nextUid else surface.uid)
        storedSurfaces.value = current + inserted
        return OperationResult.Success(inserted.uid)
    }

    override suspend fun insertSurfaces(surfaces: List<Surface>): MutationResult {
        val queued = insertResults.removeFirstOrNull()
        if (queued is OperationResult.Failure) return queued

        val current = storedSurfaces.value
        val existingNames = current.map { it.name }.toSet()
        val nextUid = (current.maxOfOrNull { it.uid } ?: 0) + 1
        var generatedUid = nextUid
        val inserted = surfaces
            .filterNot { surface -> surface.name in existingNames }
            .map { surface ->
                if (surface.uid == 0) {
                    surface.copy(uid = generatedUid++)
                } else {
                    surface
                }
            }
        storedSurfaces.value = current + inserted
        return OperationResult.Success(Unit)
    }
}
