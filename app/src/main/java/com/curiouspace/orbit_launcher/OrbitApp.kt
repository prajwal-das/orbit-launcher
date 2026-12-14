// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher

import android.app.Application
import com.curiouspace.orbit_launcher.data.AppRepository
import com.curiouspace.orbit_launcher.data.IconPackRepository
import com.curiouspace.orbit_launcher.data.CrashLog
import com.curiouspace.orbit_launcher.data.Prefs
import com.curiouspace.orbit_launcher.widget.ClockWidgetBattery
import com.curiouspace.orbit_launcher.widget.HostedWidgets
import com.curiouspace.orbit_launcher.widget.OrbitAppWidgetHost
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class OrbitApp : Application() {

    lateinit var prefs: Prefs
        private set
    lateinit var appRepository: AppRepository
        private set
    lateinit var iconPackRepository: IconPackRepository
        private set
    lateinit var widgetHost: OrbitAppWidgetHost
        private set

    /** Where the widgets on the home screen are, for the edge strip drawn over them (#185). */
    val hostedWidgets = HostedWidgets()

    /** Outlives any screen, for work that must finish even as the launcher is left behind. */
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        // First, so a crash on the way up is still recorded.
        CrashLog.install(this)
        prefs = Prefs(this)
        appRepository = AppRepository(this, prefs, appScope)
        iconPackRepository = IconPackRepository(this)
        widgetHost = OrbitAppWidgetHost(this, HOST_ID)
        // Nothing else keeps the clock widget's battery line current; see the object.
        ClockWidgetBattery.watch(this)
    }

    companion object {
        const val HOST_ID = 1024
    }
}