package com.aichat.app.launcher

/**
 * Abstracted PackageManager operations so switching rules, API 31/32 vs API 33+ paths,
 * partial failure recovery, and reconcile logic are deterministically unit-testable.
 */
interface LauncherIconGateway {
    val sdkInt: Int
    val packageName: String

    /**
     * Returns the set of catalog alias full class names currently declared in the package manifest
     * (including disabled ones).
     */
    fun queryDeclaredAliases(): Set<String>

    /**
     * Returns the raw component enabled setting constant for [className]:
     * - `COMPONENT_ENABLED_STATE_DEFAULT` (0)
     * - `COMPONENT_ENABLED_STATE_ENABLED` (1)
     * - `COMPONENT_ENABLED_STATE_DISABLED` (2)
     */
    fun getComponentEnabledSetting(className: String): Int

    /**
     * Returns the set of full class names currently resolved as launchable
     * `MAIN` / `LAUNCHER` activities within this package.
     */
    fun queryEnabledLauncherActivities(): Set<String>

    /**
     * Single-component state update (used on API 31/32 or fallback).
     */
    fun setComponentEnabled(className: String, enabled: Boolean)

    /**
     * Atomic multi-component state update (API 33+).
     */
    fun setComponentsEnabledBatch(changes: Map<String, Boolean>)

    companion object {
        const val STATE_DEFAULT = 0
        const val STATE_ENABLED = 1
        const val STATE_DISABLED = 2
    }
}
