package com.example

import android.content.pm.ActivityInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Protects the portrait-only product requirement across all normal
 * and full-screen game destinations of the single-activity application.
 */
@RunWith(AndroidJUnit4::class)
class PortraitOnlyTest {
    @Test
    fun mainActivityIsLockedToPortrait() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val component = android.content.ComponentName(context, MainActivity::class.java)
        val info = context.packageManager.getActivityInfo(component, 0)
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT, info.screenOrientation)
    }
}
