package com.guimor.tennisumpire.data.local.surface

import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import com.guimor.tennisumpire.testing.builders.SurfaceBuilder
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeSurfaceRepositoryTest {
    @Test
    fun `catalog is emitted ordered by name`() = runTest {
        val repository = FakeSurfaceRepository(
            surfaces = listOf(
                SurfaceBuilder().withUid(1).withName("Zeta").build(),
                SurfaceBuilder().withUid(2).withName("Alfa").build(),
            )
        )

        val names = repository.getAllSurfaces().first().map { it.name }

        assertEquals(listOf("Alfa", "Zeta"), names)
    }

    @Test
    fun `inserting a surface returns a generated id and stores it`() = runTest {
        val repository = FakeSurfaceRepository()

        val result = repository.insertSurface(
            SurfaceBuilder().withUid(0).withName("Synthetic").build()
        )

        assertTrue(result is OperationResult.Success)
        val uid = (result as OperationResult.Success).value
        assertTrue(uid > 0)
        assertEquals(uid, repository.surfaces.single().uid)
        assertEquals("Synthetic", repository.surfaces.single().name)
    }

    @Test
    fun `batch insert skips existing names and repeated calls add nothing`() = runTest {
        val repository = FakeSurfaceRepository(
            surfaces = listOf(SurfaceBuilder().withUid(1).withName("Cemento").build())
        )

        repository.insertSurfaces(DefaultSurfaces.all)
        repository.insertSurfaces(DefaultSurfaces.all)

        assertEquals(4, repository.surfaces.size)
        assertEquals(
            DefaultSurfaces.all.map { it.name }.toSet(),
            repository.surfaces.map { it.name }.toSet()
        )
    }

    @Test
    fun `failure injection returns failure without storing rows`() = runTest {
        val repository = FakeSurfaceRepository()
        repository.failNextInsert(OperationError.Unexpected())

        val result = repository.insertSurface(
            SurfaceBuilder().withUid(0).withName("Synthetic").build()
        )

        assertEquals(OperationResult.Failure(OperationError.Unexpected()), result)
        assertTrue(repository.surfaces.isEmpty())
    }
}
