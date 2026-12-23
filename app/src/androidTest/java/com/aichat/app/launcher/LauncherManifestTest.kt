package com.aichat.app.launcher

import android.content.Context
import androidx.core.content.ContextCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LauncherManifestTest {
    @Test
    fun allSixteenAliasesAreDeclaredAndDrawablesLoad() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val gateway = AndroidLauncherGateway(context)
        val declared = gateway.queryDeclaredAliases()

        assertEquals(16, LauncherIconCatalog.all.size)
        for (spec in LauncherIconCatalog.all) {
            val fullName = spec.fullClassName(context.packageName)
            assertTrue("Missing manifest alias: $fullName", fullName in declared)
            val drawable = ContextCompat.getDrawable(context, spec.iconRes)
            assertNotNull("Drawable failed to load for ${spec.id}", drawable)
        }

        // Only catalog aliases should declare MAIN/LAUNCHER
        val expectedSet = LauncherIconCatalog.all.map { it.fullClassName(context.packageName) }.toSet()
        assertEquals(expectedSet, declared)
    }

    @Test
    fun defaultStateHasSingleEnabledLauncherEntry() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val gateway = AndroidLauncherGateway(context)
        val active = gateway.queryEnabledLauncherActivities()
        assertEquals("Expected exactly one active launcher entry, got $active", 1, active.size)
    }
}
