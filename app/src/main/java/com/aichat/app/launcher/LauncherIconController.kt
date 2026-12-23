package com.aichat.app.launcher

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

sealed interface LauncherIconError {
    data object UnknownIcon : LauncherIconError
    data object AliasMissing : LauncherIconError
    data class QueryFailed(val reason: String) : LauncherIconError
    data class EnableFailed(val targetId: String, val reason: String) : LauncherIconError
    data class PartialSwitchRolledBack(val targetId: String, val reason: String) : LauncherIconError
    data class PendingRecovery(val reason: String) : LauncherIconError
    data class PreferenceSyncFailed(val activeId: String, val reason: String) : LauncherIconError
}

data class LauncherIconState(
    val activeId: String = LauncherIconCatalog.ORIGINAL_ID,
    val storedId: String? = null,
    val isLoading: Boolean = true,
    val isSwitching: Boolean = false,
    val pendingPreferenceSync: Boolean = false,
    val error: LauncherIconError? = null,
)

/**
 * Single app-wide controller managing 16 launcher `<activity-alias>` entries safely across
 * API 31/32 (enable-first two-step) and API 33+ (atomic batch).
 *
 * Guarantees:
 * - Never disables the last known working launcher entry.
 * - Uses one [Mutex] so cold-start reconcile, foreground resume, and rapid taps never interleave.
 * - Writes `launcher_icon_id` only after the target is verified as the sole active entry.
 * - Distinguishes query failure from zero-enabled state.
 */
class LauncherIconController(
    private val gateway: LauncherIconGateway,
    private val readStoredId: suspend () -> String?,
    private val writeStoredId: suspend (String) -> Unit,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val verifyRetries: Int = 3,
    private val verifyRetryDelayMs: Long = 60L,
    private val catalog: List<LauncherIconSpec> = LauncherIconCatalog.all,
) {
    private val mutex = Mutex()
    private val _state = MutableStateFlow(LauncherIconState())
    val state: StateFlow<LauncherIconState> = _state.asStateFlow()

    private val byId = catalog.associateBy { it.id }
    private val byClassName = catalog.associateBy { it.fullClassName(gateway.packageName) }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    /**
     * Reads current system state, repairs multi-enabled / zero-enabled anomalies if observed,
     * and synchronizes the stored preference when a single entry is active.
     */
    suspend fun reconcile(): LauncherIconState = mutex.withLock {
        withContext(ioDispatcher) {
            val stored = runCatching { readStoredId() }.getOrNull()
            val snapshot = queryActualSnapshot()
            if (snapshot == null) {
                _state.update {
                    it.copy(
                        storedId = stored,
                        isLoading = false,
                        isSwitching = false,
                        error = LauncherIconError.QueryFailed("Unable to inspect launcher aliases"),
                    )
                }
                return@withContext _state.value
            }

            val activeEntries = snapshot.effectiveActiveIds
            when {
                activeEntries.size == 1 -> {
                    val actual = activeEntries.single()
                    val syncError = syncPreferenceIfNeeded(actual, stored)
                    _state.update {
                        LauncherIconState(
                            activeId = actual,
                            storedId = if (syncError == null) actual else stored,
                            isLoading = false,
                            isSwitching = false,
                            pendingPreferenceSync = syncError != null,
                            error = syncError,
                        )
                    }
                }

                activeEntries.size > 1 -> {
                    // Crash recovery after API 31/32 step 1 before step 2 finished.
                    val preferred = chooseRecoveryTarget(activeEntries, stored)
                    val disableResult = runCatching {
                        val toDisable = activeEntries.filter { it != preferred }
                        applyBatchOrStepwise(targetId = preferred, toDisable = toDisable)
                    }
                    val verified = verifySoleActive(preferred)
                    if (disableResult.isSuccess && verified) {
                        val syncError = syncPreferenceIfNeeded(preferred, stored)
                        _state.update {
                            LauncherIconState(
                                activeId = preferred,
                                storedId = if (syncError == null) preferred else stored,
                                isLoading = false,
                                isSwitching = false,
                                pendingPreferenceSync = syncError != null,
                                error = syncError,
                            )
                        }
                    } else {
                        _state.update {
                            it.copy(
                                activeId = preferred,
                                storedId = stored,
                                isLoading = false,
                                isSwitching = false,
                                error = LauncherIconError.PendingRecovery(
                                    disableResult.exceptionOrNull()?.message ?: "Multiple aliases remain enabled",
                                ),
                            )
                        }
                    }
                }

                else -> {
                    // Confirmed zero-enabled state while process is alive: immediately recover Original.
                    val fallback = LauncherIconCatalog.ORIGINAL_ID
                    val fallbackSpec = byId[fallback]
                    if (fallbackSpec == null || fallbackSpec.fullClassName(gateway.packageName) !in snapshot.declared) {
                        _state.update {
                            it.copy(
                                storedId = stored,
                                isLoading = false,
                                isSwitching = false,
                                error = LauncherIconError.AliasMissing,
                            )
                        }
                        return@withContext _state.value
                    }
                    val enableRes = runCatching {
                        gateway.setComponentEnabled(fallbackSpec.fullClassName(gateway.packageName), true)
                    }
                    if (enableRes.isSuccess && verifySoleActive(fallback)) {
                        val syncError = syncPreferenceIfNeeded(fallback, stored)
                        _state.update {
                            LauncherIconState(
                                activeId = fallback,
                                storedId = if (syncError == null) fallback else stored,
                                isLoading = false,
                                isSwitching = false,
                                pendingPreferenceSync = syncError != null,
                                error = syncError,
                            )
                        }
                    } else {
                        _state.update {
                            it.copy(
                                storedId = stored,
                                isLoading = false,
                                isSwitching = false,
                                error = LauncherIconError.PendingRecovery(
                                    enableRes.exceptionOrNull()?.message ?: "Zero active aliases and recovery failed",
                                ),
                            )
                        }
                    }
                }
            }
            _state.value
        }
    }

    /**
     * Switches the active launcher icon to [targetId] if valid and not already the sole active entry.
     */
    suspend fun select(targetId: String): LauncherIconState = mutex.withLock {
        withContext(ioDispatcher) {
            val normalizedTarget = targetId.trim().lowercase()
            val targetSpec = byId[normalizedTarget]
            if (targetSpec == null) {
                _state.update { it.copy(error = LauncherIconError.UnknownIcon, isSwitching = false) }
                return@withContext _state.value
            }

            _state.update { it.copy(isSwitching = true, error = null) }

            val stored = runCatching { readStoredId() }.getOrNull()
            val snapshot = queryActualSnapshot()
            if (snapshot == null) {
                _state.update {
                    it.copy(
                        storedId = stored,
                        isLoading = false,
                        isSwitching = false,
                        error = LauncherIconError.QueryFailed("Unable to inspect launcher aliases"),
                    )
                }
                return@withContext _state.value
            }

            val targetClass = targetSpec.fullClassName(gateway.packageName)
            if (targetClass !in snapshot.declared) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        isSwitching = false,
                        error = LauncherIconError.AliasMissing,
                    )
                }
                return@withContext _state.value
            }

            val previousActive = snapshot.effectiveActiveIds
            if (previousActive == setOf(normalizedTarget)) {
                val syncError = syncPreferenceIfNeeded(normalizedTarget, stored)
                _state.update {
                    LauncherIconState(
                        activeId = normalizedTarget,
                        storedId = if (syncError == null) normalizedTarget else stored,
                        isLoading = false,
                        isSwitching = false,
                        pendingPreferenceSync = syncError != null,
                        error = syncError,
                    )
                }
                return@withContext _state.value
            }

            val othersToDisable = previousActive.filter { it != normalizedTarget }
            val result = if (gateway.sdkInt >= 33) {
                applyApi33Batch(normalizedTarget, othersToDisable)
            } else {
                applyLegacyTwoStep(normalizedTarget, previousActive, othersToDisable)
            }

            when (result) {
                is SwitchOutcome.Success -> {
                    val syncError = syncPreferenceIfNeeded(normalizedTarget, stored)
                    _state.update {
                        LauncherIconState(
                            activeId = normalizedTarget,
                            storedId = if (syncError == null) normalizedTarget else stored,
                            isLoading = false,
                            isSwitching = false,
                            pendingPreferenceSync = syncError != null,
                            error = syncError,
                        )
                    }
                }

                is SwitchOutcome.Failure -> {
                    val afterSnapshot = queryActualSnapshot()
                    val observedActive = afterSnapshot?.effectiveActiveIds
                    val stableActive = observedActive?.singleOrNull()
                        ?: _state.value.activeId
                    _state.update {
                        it.copy(
                            activeId = stableActive,
                            storedId = stored,
                            isLoading = false,
                            isSwitching = false,
                            error = result.error,
                        )
                    }
                }
            }
            _state.value
        }
    }

    private sealed interface SwitchOutcome {
        data object Success : SwitchOutcome
        data class Failure(val error: LauncherIconError) : SwitchOutcome
    }

    private suspend fun applyApi33Batch(targetId: String, othersToDisable: List<String>): SwitchOutcome {
        val targetSpec = byId.getValue(targetId)
        val changes = LinkedHashMap<String, Boolean>()
        othersToDisable.forEach { otherId ->
            byId[otherId]?.let { changes[it.fullClassName(gateway.packageName)] = false }
        }
        changes[targetSpec.fullClassName(gateway.packageName)] = true

        val batchResult = runCatching { gateway.setComponentsEnabledBatch(changes) }
        if (batchResult.isFailure) {
            return SwitchOutcome.Failure(
                LauncherIconError.EnableFailed(targetId, batchResult.exceptionOrNull()?.message ?: "Batch update failed"),
            )
        }
        return if (verifySoleActive(targetId)) {
            SwitchOutcome.Success
        } else {
            SwitchOutcome.Failure(
                LauncherIconError.PendingRecovery("Batch update did not converge to $targetId"),
            )
        }
    }

    private suspend fun applyLegacyTwoStep(
        targetId: String,
        previousActive: Set<String>,
        othersToDisable: List<String>,
    ): SwitchOutcome {
        val targetClass = byId.getValue(targetId).fullClassName(gateway.packageName)

        // Step 1: Enable new alias BEFORE disabling any existing one.
        val enableRes = runCatching { gateway.setComponentEnabled(targetClass, true) }
        if (enableRes.isFailure) {
            return SwitchOutcome.Failure(
                LauncherIconError.EnableFailed(targetId, enableRes.exceptionOrNull()?.message ?: "Enable failed"),
            )
        }

        // Verify target is actually visible as launchable before disabling old entries.
        val confirmedEnabled = retryUntil {
            val snap = queryActualSnapshot()
            snap != null && targetId in snap.effectiveActiveIds
        }
        if (!confirmedEnabled) {
            return SwitchOutcome.Failure(
                LauncherIconError.EnableFailed(targetId, "New alias not active after enable"),
            )
        }

        // Step 2: Disable previously active entries one by one.
        for (otherId in othersToDisable) {
            val otherClass = byId[otherId]?.fullClassName(gateway.packageName) ?: continue
            val disableRes = runCatching { gateway.setComponentEnabled(otherClass, false) }
            if (disableRes.isFailure) {
                val reason = disableRes.exceptionOrNull()?.message ?: "Disable failed for $otherId"
                // Attempt rollback to previous sole entry if there was one and it is still valid.
                val previousSole = previousActive.singleOrNull()
                if (previousSole != null && previousSole != targetId) {
                    val rollbackClass = byId[previousSole]?.fullClassName(gateway.packageName)
                    val stillValid = queryActualSnapshot()?.effectiveActiveIds?.contains(previousSole) == true
                    if (rollbackClass != null && stillValid) {
                        val rollbackOk = runCatching { gateway.setComponentEnabled(targetClass, false) }.isSuccess &&
                            verifySoleActive(previousSole)
                        if (rollbackOk) {
                            return SwitchOutcome.Failure(
                                LauncherIconError.PartialSwitchRolledBack(targetId, reason),
                            )
                        }
                    }
                }
                return SwitchOutcome.Failure(LauncherIconError.PendingRecovery(reason))
            }
        }

        return if (verifySoleActive(targetId)) {
            SwitchOutcome.Success
        } else {
            SwitchOutcome.Failure(
                LauncherIconError.PendingRecovery("Verification failed after switching to $targetId"),
            )
        }
    }

    private fun applyBatchOrStepwise(targetId: String, toDisable: List<String>) {
        if (gateway.sdkInt >= 33) {
            val changes = LinkedHashMap<String, Boolean>()
            toDisable.forEach { otherId ->
                byId[otherId]?.let { changes[it.fullClassName(gateway.packageName)] = false }
            }
            byId[targetId]?.let { changes[it.fullClassName(gateway.packageName)] = true }
            gateway.setComponentsEnabledBatch(changes)
        } else {
            byId[targetId]?.let { gateway.setComponentEnabled(it.fullClassName(gateway.packageName), true) }
            toDisable.forEach { otherId ->
                byId[otherId]?.let { gateway.setComponentEnabled(it.fullClassName(gateway.packageName), false) }
            }
        }
    }

    private suspend fun verifySoleActive(expectedId: String): Boolean = retryUntil {
        val snap = queryActualSnapshot()
        snap != null && snap.effectiveActiveIds == setOf(expectedId)
    }

    private suspend fun retryUntil(predicate: () -> Boolean): Boolean {
        repeat(verifyRetries.coerceAtLeast(1)) { attempt ->
            if (predicate()) return true
            if (attempt < verifyRetries - 1 && verifyRetryDelayMs > 0L) {
                delay(verifyRetryDelayMs)
            }
        }
        return false
    }

    private suspend fun syncPreferenceIfNeeded(actualId: String, storedId: String?): LauncherIconError? {
        if (storedId == actualId) return null
        return runCatching { writeStoredId(actualId) }.exceptionOrNull()?.let { err ->
            LauncherIconError.PreferenceSyncFailed(actualId, err.message ?: err.javaClass.simpleName)
        }
    }

    private fun chooseRecoveryTarget(activeIds: Set<String>, storedId: String?): String {
        if (storedId != null && storedId in activeIds) return storedId
        if (LauncherIconCatalog.ORIGINAL_ID in activeIds) return LauncherIconCatalog.ORIGINAL_ID
        return activeIds.sorted().first()
    }

    private data class AliasSnapshot(
        val declared: Set<String>,
        val effectiveActiveIds: Set<String>,
    )

    private fun queryActualSnapshot(): AliasSnapshot? = runCatching {
        val declared = gateway.queryDeclaredAliases()
        val pmEnabled = gateway.queryEnabledLauncherActivities()
        val fromSettings = LinkedHashSet<String>()
        val fromQuery = LinkedHashSet<String>()

        for (spec in catalog) {
            val cls = spec.fullClassName(gateway.packageName)
            if (cls !in declared) continue
            val enabledBySetting = when (gateway.getComponentEnabledSetting(cls)) {
                LauncherIconGateway.STATE_ENABLED -> true
                LauncherIconGateway.STATE_DISABLED -> false
                else -> spec.isDefault // STATE_DEFAULT inherits manifest android:enabled
            }
            if (enabledBySetting) fromSettings.add(spec.id)
            if (cls in pmEnabled) fromQuery.add(spec.id)
        }

        // Cross-check: if the two queries disagree, treat as inconsistent query failure rather than zero-enabled.
        if (fromSettings != fromQuery) {
            throw IllegalStateException("Alias state mismatch: settings=$fromSettings query=$fromQuery")
        }
        AliasSnapshot(declared = declared, effectiveActiveIds = fromSettings)
    }.getOrNull()
}
