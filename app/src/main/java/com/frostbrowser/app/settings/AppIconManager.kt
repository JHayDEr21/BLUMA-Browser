package com.frostbrowser.app.settings

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

object AppIconManager {

    fun setStyle(context: Context, style: AppIconStyle) {
        val packageManager = context.packageManager
        val packageName = context.packageName
        val selectedComponent = ComponentName(packageName, "$packageName${style.aliasSuffix}")
        packageManager.setComponentEnabledSetting(
            selectedComponent,
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        )

        AppIconStyle.entries
            .filterNot { it == style }
            .forEach { entry ->
                val component = ComponentName(packageName, "$packageName${entry.aliasSuffix}")
                packageManager.setComponentEnabledSetting(
                    component,
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP
                )
            }
    }
}
