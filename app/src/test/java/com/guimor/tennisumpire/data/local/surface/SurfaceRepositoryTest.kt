package com.guimor.tennisumpire.data.local.surface

import androidx.room.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import com.guimor.tennisumpire.data.local.AppDatabase
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import com.guimor.tennisumpire.testing.builders.SurfaceBuilder
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SurfaceRepositoryTest {
    private lateinit var database: AppDatabase
    private lateinit var repository: SurfaceRepositoryImpl

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        )
            .setDriver(AndroidSQLiteDriver())
            .allowMainThreadQueries()
            .build()
        repository = SurfaceRepositoryImpl(database.surfaceDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `observing the catalog emits stored surfaces ordered by name`() = runTest {
        repository.insertSurface(SurfaceBuilder().withUid(0).withName("Synthetic").build())
        repository.insertSurface(SurfaceBuilder().withUid(0).withName("Hierba").build())
        repository.insertSurface(SurfaceBuilder().withUid(0).withName("Cemento").build())

        val catalog = repository.getAllSurfaces().first()

        assertEquals(listOf("Cemento", "Hierba", "Synthetic"), catalog.map { it.name })
    }

    @Test
    fun `inserting a surface returns its generated identifier`() = runTest {
        val result = repository.insertSurface(
            SurfaceBuilder().withUid(0).withName("Synthetic").build()
        )

        assertTrue(result is OperationResult.Success)
        val uid = (result as OperationResult.Success).value
        assertTrue(uid > 0)
        val stored = repository.getAllSurfaces().first().single()
        assertEquals(uid, stored.uid)
        assertEquals("Synthetic", stored.name)
    }

    @Test
    fun `seeding an empty catalog inserts the four literal defaults`() = runTest {
        val result = repository.insertSurfaces(DefaultSurfaces.all)

        assertTrue(result is OperationResult.Success)
        val storedNames = repository.getAllSurfaces().first().map { it.name }
        assertEquals(
            listOf("Cemento", "Hierba", "Moqueta", "Tierra batida"),
            storedNames
        )
    }

    @Test
    fun `seeding a partially populated catalog inserts only missing defaults`() = runTest {
        val existing = repository.insertSurface(
            SurfaceBuilder().withUid(0).withName("Cemento").build()
        ) as OperationResult.Success
        repository.insertSurface(SurfaceBuilder().withUid(0).withName("Synthetic").build())

        val result = repository.insertSurfaces(DefaultSurfaces.all)

        assertTrue(result is OperationResult.Success)
        val catalog = repository.getAllSurfaces().first()
        assertEquals(
            listOf("Cemento", "Hierba", "Moqueta", "Synthetic", "Tierra batida"),
            catalog.map { it.name }
        )
        assertEquals(existing.value, catalog.single { it.name == "Cemento" }.uid)
    }

    @Test
    fun `repeated seeding does not duplicate defaults`() = runTest {
        repository.insertSurfaces(DefaultSurfaces.all)
        repository.insertSurfaces(DefaultSurfaces.all)

        val stored = database.surfaceDao().getAllSurfaces().first()

        assertEquals(4, stored.size)
        assertEquals(DefaultSurfaces.all.map { it.name }.toSet(), stored.map { it.name }.toSet())
    }

    @Test
    fun `default names are stored as literal text values`() = runTest {
        repository.insertSurfaces(DefaultSurfaces.all)

        val stored = repository.getAllSurfaces().first().map { it.name }

        assertEquals(
            setOf("Cemento", "Hierba", "Tierra batida", "Moqueta"),
            stored.toSet()
        )
    }
}
