package com.guimor.tennisumpire.testing

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.guimor.tennisumpire.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Robolectric spike: proves that Android resources resolve on the project's current SDK.
 *
 * If this test cannot run against the project SDK, Robolectric is removed instead of
 * pinning the test to a different SDK.
 */
@RunWith(RobolectricTestRunner::class)
class RobolectricSmokeTest {
    @Test
    fun `app string and Android resource resolve`() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        assertEquals("Tennis Umpire", context.getString(R.string.app_name))
        assertNotNull(context.getString(android.R.string.ok))
    }
}
