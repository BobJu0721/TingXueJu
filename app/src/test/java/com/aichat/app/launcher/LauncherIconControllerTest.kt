package com.aichat.app.launcher

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeLauncherGateway(
    override val sdkInt: Int,
    override val packageName: String = "com.aichat.app",
    private val catalog: List<LauncherIconSpec> = LauncherIconCatalog.all,
) : LauncherIconGateway {
    val states = mutableMapOf<String, Int>()
    val declared = catalog.map { it.fullClassName(packageName) }.toMutableSet()
    val events = mutableListOf<String>()

    var failQuery = false
    var failEnableFor: String? = null
    var failDisableFor: String? = null
    var failBatch = false
    var mismatchQuery = false

    override fun queryDeclaredAliases(): Set<String> {
        if (failQuery) throw IllegalStateException("query boom")
        return declared.toSet()
    }

    override fun getComponentEnabledSetting(className: String): Int {
        if (failQuery) throw IllegalStateException("setting boom")
        return states[className] ?: LauncherIconGateway.STATE_DEFAULT
    }

    override fun queryEnabledLauncherActivities(): Set<String> {
        if (failQuery) throw IllegalStateException("launcher boom")
        val enabled = catalog.filter { spec ->
            val cls = spec.fullClassName(packageName)
            if (cls !in declared) return@filter false
            when (states[cls] ?: LauncherIconGateway.STATE_DEFAULT) {
                LauncherIconGateway.STATE_ENABLED -> true
                LauncherIconGateway.STATE_DISABLED -> false
                else -> spec.isDefault
            }
        }.map { it.fullClassName(packageName) }.toSet()
        return if (mismatchQuery) emptySet() else enabled
    }

    override fun setComponentEnabled(className: String, enabled: Boolean) {
        events.add(if (enabled) "enable:$className" else "disable:$className")
        if (enabled && className == failEnableFor) throw SecurityException("enable denied")
        if (!enabled && className == failDisableFor) throw SecurityException("disable denied")
        states[className] = if (enabled) LauncherIconGateway.STATE_ENABLED else LauncherIconGateway.STATE_DISABLED
    }

    override fun setComponentsEnabledBatch(changes: Map<String, Boolean>) {
        events.add("batch:${changes.size}")
        if (failBatch) throw SecurityException("batch denied")
        changes.forEach { (cls, en) ->
            states[cls] = if (en) LauncherIconGateway.STATE_ENABLED else LauncherIconGateway.STATE_DISABLED
        }
    }
}

class LauncherIconControllerTest {
    @Test
    fun api33UsesAtomicBatchAndWritesPreference() = runBlocking {
        val gateway = FakeLauncherGateway(sdkInt = 34)
        var stored: String? = null
        val controller = LauncherIconController(
            gateway = gateway,
            readStoredId = { stored },
            writeStoredId = { stored = it },
            ioDispatcher = Dispatchers.Unconfined,
            verifyRetryDelayMs = 0L,
        )

        val state = controller.select("baihu")
        assertEquals("baihu", state.activeId)
        assertEquals("baihu", stored)
        assertNull(state.error)
        assertTrue(gateway.events.any { it.startsWith("batch:") })
        assertEquals(setOf("com.aichat.app.launcher.Baihu"), gateway.queryEnabledLauncherActivities())
    }

    @Test
    fun api31EnablesNewBeforeDisablingOld() = runBlocking {
        val gateway = FakeLauncherGateway(sdkInt = 31)
        var stored: String? = "original"
        val controller = LauncherIconController(
            gateway = gateway,
            readStoredId = { stored },
            writeStoredId = { stored = it },
            ioDispatcher = Dispatchers.Unconfined,
            verifyRetryDelayMs = 0L,
        )

        val state = controller.select("xuejian")
        assertEquals("xuejian", state.activeId)
        assertEquals("xuejian", stored)
        assertEquals(
            listOf(
                "enable:com.aichat.app.launcher.Xuejian",
                "disable:com.aichat.app.launcher.Original",
            ),
            gateway.events,
        )
    }

    @Test
    fun api32RollsBackWhenDisablingOldFails() = runBlocking {
        val gateway = FakeLauncherGateway(sdkInt = 32)
        gateway.failDisableFor = "com.aichat.app.launcher.Original"
        var stored: String? = "original"
        val controller = LauncherIconController(
            gateway = gateway,
            readStoredId = { stored },
            writeStoredId = { stored = it },
            ioDispatcher = Dispatchers.Unconfined,
            verifyRetryDelayMs = 0L,
        )

        val state = controller.select("baihu")
        assertTrue(state.error is LauncherIconError.PartialSwitchRolledBack)
        assertEquals("original", state.activeId)
        assertEquals("original", stored)
        assertEquals(setOf("com.aichat.app.launcher.Original"), gateway.queryEnabledLauncherActivities())
    }

    @Test
    fun enableFailureKeepsOldEntryAndPreference() = runBlocking {
        val gateway = FakeLauncherGateway(sdkInt = 31)
        gateway.failEnableFor = "com.aichat.app.launcher.Yin"
        var stored: String? = "original"
        val controller = LauncherIconController(
            gateway = gateway,
            readStoredId = { stored },
            writeStoredId = { stored = it },
            ioDispatcher = Dispatchers.Unconfined,
            verifyRetryDelayMs = 0L,
        )

        val state = controller.select("yin")
        assertTrue(state.error is LauncherIconError.EnableFailed)
        assertEquals("original", stored)
        assertEquals(setOf("com.aichat.app.launcher.Original"), gateway.queryEnabledLauncherActivities())
    }

    @Test
    fun selectingAlreadyActiveSkipsSystemWriteAndSyncsPreference() = runBlocking {
        val gateway = FakeLauncherGateway(sdkInt = 34)
        var stored: String? = null
        val controller = LauncherIconController(
            gateway = gateway,
            readStoredId = { stored },
            writeStoredId = { stored = it },
            ioDispatcher = Dispatchers.Unconfined,
            verifyRetryDelayMs = 0L,
        )

        val state = controller.select("original")
        assertEquals("original", state.activeId)
        assertEquals("original", stored)
        assertTrue(gateway.events.isEmpty())
    }

    @Test
    fun reconcileRecoversFromMultipleEnabledAfterCrash() = runBlocking {
        val gateway = FakeLauncherGateway(sdkInt = 31)
        gateway.states["com.aichat.app.launcher.Baihu"] = LauncherIconGateway.STATE_ENABLED
        gateway.states["com.aichat.app.launcher.Original"] = LauncherIconGateway.STATE_ENABLED
        var stored: String? = "baihu"
        val controller = LauncherIconController(
            gateway = gateway,
            readStoredId = { stored },
            writeStoredId = { stored = it },
            ioDispatcher = Dispatchers.Unconfined,
            verifyRetryDelayMs = 0L,
        )

        val state = controller.reconcile()
        assertEquals("baihu", state.activeId)
        assertEquals(setOf("com.aichat.app.launcher.Baihu"), gateway.queryEnabledLauncherActivities())
        assertNull(state.error)
    }

    @Test
    fun reconcileRecoversFromZeroEnabledToOriginal() = runBlocking {
        val gateway = FakeLauncherGateway(sdkInt = 34)
        gateway.states["com.aichat.app.launcher.Original"] = LauncherIconGateway.STATE_DISABLED
        var stored: String? = "baihu"
        val controller = LauncherIconController(
            gateway = gateway,
            readStoredId = { stored },
            writeStoredId = { stored = it },
            ioDispatcher = Dispatchers.Unconfined,
            verifyRetryDelayMs = 0L,
        )

        val state = controller.reconcile()
        assertEquals("original", state.activeId)
        assertEquals("original", stored)
        assertEquals(setOf("com.aichat.app.launcher.Original"), gateway.queryEnabledLauncherActivities())
    }

    @Test
    fun queryFailureAndMismatchNeverTriggerZeroRecovery() = runBlocking {
        val gateway = FakeLauncherGateway(sdkInt = 34)
        gateway.mismatchQuery = true
        val controller = LauncherIconController(
            gateway = gateway,
            readStoredId = { "original" },
            writeStoredId = {},
            ioDispatcher = Dispatchers.Unconfined,
            verifyRetryDelayMs = 0L,
        )

        val state = controller.reconcile()
        assertTrue(state.error is LauncherIconError.QueryFailed)
        assertTrue(gateway.events.isEmpty())
    }

    @Test
    fun prefWriteFailureReportsPendingSyncWithoutReSwitching() = runBlocking {
        val gateway = FakeLauncherGateway(sdkInt = 34)
        val controller = LauncherIconController(
            gateway = gateway,
            readStoredId = { "original" },
            writeStoredId = { throw IllegalStateException("disk full") },
            ioDispatcher = Dispatchers.Unconfined,
            verifyRetryDelayMs = 0L,
        )

        val state = controller.select("zhisan")
        assertEquals("zhisan", state.activeId)
        assertTrue(state.pendingPreferenceSync)
        assertTrue(state.error is LauncherIconError.PreferenceSyncFailed)
        assertFalse(state.isSwitching)
    }
}
