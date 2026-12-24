package com.guimor.tennisumpire.data.local.surface

import android.util.Log
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import kotlinx.coroutines.CancellationException

/**
 * Seeds [DefaultSurfaces] at startup. Seeding filters existing names in the repository, so it
 * stays idempotent without a persisted flag. Failures are logged and swallowed: seeding is
 * background maintenance and must not block startup.
 */
class DefaultSurfacesInitializer(
    private val surfaceRepository: SurfaceRepository,
) {
    suspend fun ensureDefaults() {
        try {
            when (val result = surfaceRepository.insertSurfaces(DefaultSurfaces.all)) {
                is OperationResult.Success -> Unit
                is OperationResult.Failure ->
                    Log.e(TAG, "Inserting the default surfaces failed: ${result.error}")
            }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (error: Exception) {
            Log.e(TAG, "Inserting the default surfaces failed", error)
        }
    }

    private companion object {
        const val TAG = "DefaultSurfacesInitializer"
    }
}
