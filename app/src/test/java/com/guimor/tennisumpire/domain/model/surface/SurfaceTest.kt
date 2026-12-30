package com.guimor.tennisumpire.domain.model.surface

import android.content.Context
import android.content.res.Configuration
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
class SurfaceTest {
    @Test
    fun `catalog contains exactly the four fixed surfaces`() {
        assertEquals(
            listOf(
                Surface.HARD_COURT,
                Surface.GRASS,
                Surface.CLAY,
                Surface.CARPET,
            ),
            Surface.entries,
        )
    }

    @Test
    fun `surface labels are localized in English and Spanish`() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        assertEquals(
            listOf("Hard court", "Grass", "Clay", "Carpet"),
            Surface.entries.map { surface ->
                localizedContext(context, Locale.ENGLISH).getString(surface.displayName)
            },
        )
        assertEquals(
            listOf("Cemento", "Hierba", "Tierra batida", "Moqueta"),
            Surface.entries.map { surface ->
                localizedContext(context, Locale.forLanguageTag("es"))
                    .getString(surface.displayName)
            },
        )
    }

    private fun localizedContext(context: Context, locale: Locale): Context {
        val configuration = Configuration(context.resources.configuration).apply {
            setLocale(locale)
        }
        return context.createConfigurationContext(configuration)
    }
}
