package com.fathan.ironpulse.util

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.fathan.ironpulse.model.AppIconStyle

object LauncherIconManager {

    /**
     * Switches the active Android home-screen launcher icon across the 5 unified-silhouette
     * activity aliases defined in AndroidManifest.xml without killing the running app process.
     */
    fun applyLauncherIcon(context: Context, target: AppIconStyle): Boolean {
        val appContext = context.applicationContext
        val pm = appContext.packageManager
        val pkgName = appContext.packageName
        return runCatching {
            val currentTarget = ComponentName(pkgName, target.aliasClassName)
            val currentState = runCatching { pm.getComponentEnabledSetting(currentTarget) }.getOrNull()
            if (currentState == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                // Ensure none of the other aliases remain enabled
                var anyOtherEnabled = false
                AppIconStyle.entries.forEach { option ->
                    if (option != target) {
                        val other = ComponentName(pkgName, option.aliasClassName)
                        if (pm.getComponentEnabledSetting(other) == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                            anyOtherEnabled = true
                            pm.setComponentEnabledSetting(
                                other,
                                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                                PackageManager.DONT_KILL_APP
                            )
                        }
                    }
                }
                return@runCatching !anyOtherEnabled || true
            }

            // Enable selected alias first so the launcher always resolves at least one active entry
            pm.setComponentEnabledSetting(
                currentTarget,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            )
            AppIconStyle.entries.forEach { option ->
                if (option != target) {
                    pm.setComponentEnabledSetting(
                        ComponentName(pkgName, option.aliasClassName),
                        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        PackageManager.DONT_KILL_APP
                    )
                }
            }
            true
        }.getOrDefault(false)
    }

    fun resolveEnabledStyle(context: Context): AppIconStyle {
        val appContext = context.applicationContext
        val pm = appContext.packageManager
        val pkgName = appContext.packageName
        return AppIconStyle.entries.firstOrNull { option ->
            runCatching {
                pm.getComponentEnabledSetting(ComponentName(pkgName, option.aliasClassName)) ==
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            }.getOrDefault(false)
        } ?: AppIconStyle.STEALTH_OBSIDIAN
    }
}
