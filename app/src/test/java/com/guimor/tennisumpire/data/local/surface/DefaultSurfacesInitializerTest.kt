package com.guimor.tennisumpire.data.local.surface

import com.guimor.tennisumpire.domain.operationresult.MutationResult
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DefaultSurfacesInitializerTest {
    @Test
    fun `seeding inserts the defaults into an empty catalog`() = runTest {
        val repository = FakeSurfaceRepository()

        DefaultSurfacesInitializer(repository).ensureDefaults()

        assertEquals(
            DefaultSurfaces.all.map { it.name }.toSet(),
            repository.surfaces.map { it.name }.toSet()
        )
        assertEquals(DefaultSurfaces.all.size, repository.surfaces.size)
    }

    @Test
    fun `a failed insert result is swallowed without storing rows`() = runTest {
        val repository = FakeSurfaceRepository()
        repository.failNextInsert()

        DefaultSurfacesInitializer(repository).ensureDefaults()

        assertTrue(repository.surfaces.isEmpty())
    }

    @Test
    fun `a thrown insert failure is swallowed`() = runTest {
        val repository = ThrowingSurfaceRepository()

        DefaultSurfacesInitializer(repository).ensureDefaults()

        assertEquals(1, repository.insertCalls)
    }

    @Test
    fun `cancellation propagates instead of being swallowed`() = runTest {
        val repository = CancellingSurfaceRepository()
        var thrown: CancellationException? = null

        try {
            DefaultSurfacesInitializer(repository).ensureDefaults()
        } catch (cancellation: CancellationException) {
            thrown = cancellation
        }

        assertNotNull(thrown)
    }

    private class ThrowingSurfaceRepository : SurfaceRepository {
        var insertCalls = 0

        override fun getAllSurfaces(): Flow<List<Surface>> = emptyFlow()
        override suspend fun insertSurface(surface: Surface): OperationResult<Int> =
            throw IllegalStateException("insert failed")

        override suspend fun insertSurfaces(surfaces: List<Surface>): MutationResult {
            insertCalls++
            throw IllegalStateException("batch insert failed")
        }
    }

    private class CancellingSurfaceRepository : SurfaceRepository {
        override fun getAllSurfaces(): Flow<List<Surface>> = emptyFlow()
        override suspend fun insertSurface(surface: Surface): OperationResult<Int> =
            throw CancellationException("cancelled")

        override suspend fun insertSurfaces(surfaces: List<Surface>): MutationResult =
            throw CancellationException("cancelled")
    }
}
