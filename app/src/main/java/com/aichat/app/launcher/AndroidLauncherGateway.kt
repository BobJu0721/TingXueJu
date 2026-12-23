package com.aichat.app.launcher

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.RequiresApi

/**
 * Production [LauncherIconGateway] delegating to Android [PackageManager].
 * Always passes `DONT_KILL_APP` so switching icons never force-kills the process.
 */
class AndroidLauncherGateway(context: Context) : LauncherIconGateway {
    private val appContext = context.applicationContext
    private val pm: PackageManager = appContext.packageManager

    override val sdkInt: Int get() = Build.VERSION.SDK_INT
    override val packageName: String get() = appContext.packageName

    override fun queryDeclaredAliases(): Set<String> {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            setPackage(packageName)
        }
        val flags = PackageManager.MATCH_DISABLED_COMPONENTS
        val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(flags.toLong()))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, flags)
        }
        return resolved.mapNotNull { it.activityInfo?.name }.toSet()
    }

    override fun getComponentEnabledSetting(className: String): Int {
        return pm.getComponentEnabledSetting(ComponentName(packageName, className))
    }

    override fun queryEnabledLauncherActivities(): Set<String> {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            setPackage(packageName)
        }
        val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }
        return resolved.mapNotNull { it.activityInfo?.name }.toSet()
    }

    override fun setComponentEnabled(className: String, enabled: Boolean) {
        val newState = if (enabled) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }
        pm.setComponentEnabledSetting(
            ComponentName(packageName, className),
            newState,
            PackageManager.DONT_KILL_APP,
        )
    }

    override fun setComponentsEnabledBatch(changes: Map<String, Boolean>) {
        if (changes.isEmpty()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            applyBatchApi33(changes)
        } else {
            // Defensive fallback; controller itself uses the two-step path below API 33.
            changes.entries.filter { it.value }.forEach { setComponentEnabled(it.key, true) }
            changes.entries.filter { !it.value }.forEach { setComponentEnabled(it.key, false) }
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun applyBatchApi33(changes: Map<String, Boolean>) {
        val settings = changes.map { (className, enabled) ->
            PackageManager.ComponentEnabledSetting(
                ComponentName(packageName, className),
                if (enabled) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP,
            )
        }
        pm.setComponentEnabledSettings(settings)
    }
}
