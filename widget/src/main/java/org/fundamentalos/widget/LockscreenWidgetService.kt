/*
 * Copyright (C) 2026-2027 FundamentalOS
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.fundamentalos.widget

import android.app.AlarmManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.RemoteException
import android.util.Log

/**
 * Supplies the widgets of an app for the lock screen. How to declare it is described in the README.
 *
 * It only runs while one of the widgets can be seen, or is about to be. The lock screen keeps the last content for the
 * next time. All methods to override are called on one background thread, so they may read files or a database, but
 * should not wait for the network: send what is known, and [update] once there is more. The first content has to come
 * within ten seconds.
 *
 * [onUpdate] is asked again by itself after the phone has been unlocked for the first time, and when the time, the time
 * zone or the configuration, such as the language, is another one.
 */
abstract class LockscreenWidgetService : Service() {
    private lateinit var thread: HandlerThread
    /** Of the thread on which the methods are called, for observers and receivers. */
    protected lateinit var handler: Handler
        private set
    private lateinit var alarms: AlarmManager
    /** For [WidgetTimeline.updateAt], by the id of the widget. Only touched on [thread], as well as the next one. */
    private val alarmed = HashMap<String, AlarmManager.OnAlarmListener>()
    private val observers = HashMap<IBinder, Observer>()

    private class Observer(val callback: IWidgetCallback, val ids: Set<String>, val death: IBinder.DeathRecipient)

    /**
     * What the widget [id] of the XML file shows now, and later if that is known already. Null: nothing.
     * [WidgetTimeline.Unchanged]: whatever the lock screen has.
     */
    protected abstract fun onUpdate(id: String): WidgetTimeline?

    /** Somebody looks at this widget from now on: the time to listen for changes. [onUpdate] comes right after it. */
    protected open fun onStartWatching(id: String) {}

    protected open fun onStopWatching(id: String) {}

    /**
     * Asks [onUpdate] again, if anybody is watching. From any thread. More than once a second is of no use: the lock
     * screen then only takes the last one.
     */
    protected fun update(id: String) {
        handler.post { sendToAll(id) }
    }

    private fun sendToAll(id: String) = send(id, observers.values.filter { id in it.ids })

    override fun onCreate() {
        super.onCreate()
        thread = HandlerThread("LockscreenWidgets").apply { start() }
        handler = Handler(thread.looper)
        alarms = getSystemService(AlarmManager::class.java)
        val filter = IntentFilter(Intent.ACTION_USER_UNLOCKED)
        filter.addAction(Intent.ACTION_TIME_CHANGED)
        filter.addAction(Intent.ACTION_TIMEZONE_CHANGED)
        registerReceiver(changed, filter, null, handler)
    }

    private val changed = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = watched().forEach(::sendToAll)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        handler.post { watched().forEach(::sendToAll) }
    }

    override fun onDestroy() {
        unregisterReceiver(changed)
        handler.post {
            for ((binder, observer) in observers) binder.unlinkToDeath(observer.death, 0)
            change { observers.clear() }
        }
        thread.quitSafely()
        // What onStopWatching unregisters belongs to this service, and is gone once it is.
        thread.join(PATIENCE)
        super.onDestroy()
    }

    final override fun onBind(intent: Intent): IBinder? =
        if (intent.action == WidgetContract.ACTION_PROVIDE) provider else null

    private val provider = object : IWidgetProvider.Stub() {
        override fun getVersion() = IWidgetProvider.VERSION

        override fun setObserved(callback: IWidgetCallback?, ids: Array<String>?) {
            if (callback != null) handler.post { observe(callback, ids.orEmpty().toSet()) }
        }
    }

    private fun observe(callback: IWidgetCallback, ids: Set<String>) {
        val binder = callback.asBinder()
        change {
            observers.remove(binder)?.let { binder.unlinkToDeath(it.death, 0) }
            if (ids.isNotEmpty()) {
                val death = IBinder.DeathRecipient { handler.post { change { observers.remove(binder) } } }
                try {
                    binder.linkToDeath(death, 0)
                    observers[binder] = Observer(callback, ids, death)
                } catch (_: RemoteException) {
                    // Gone already.
                }
            }
        }
        val observer = observers[binder] ?: return
        for (id in ids) send(id, listOf(observer))
    }

    /** Whatever [block] does to the observers, tell the app about it. */
    private fun change(block: () -> Unit) {
        val before = watched()
        block()
        val after = watched()
        for (id in before - after) {
            alarmed.remove(id)?.let(alarms::cancel)
            onStopWatching(id)
        }
        (after - before).forEach(::onStartWatching)
    }

    private fun watched() = observers.values.flatMap { it.ids }.toSet()

    private fun send(id: String, to: Collection<Observer>) {
        if (to.isEmpty()) return
        val timeline = onUpdate(id)
        alarmed.remove(id)?.let(alarms::cancel)
        if (timeline != null && timeline.updateAt > 0) {
            val alarm = AlarmManager.OnAlarmListener { sendToAll(id) }
            alarmed[id] = alarm
            // It does not wake the phone: nobody looks at the widget while it sleeps.
            alarms.setExact(AlarmManager.RTC, timeline.updateAt, TAG, alarm, handler)
        }
        if (timeline === WidgetTimeline.Unchanged) return
        val contents = timeline?.contents.orEmpty().toTypedArray()
        for (observer in to) try {
            observer.callback.onContent(id, contents)
        } catch (e: RemoteException) {
            Log.w(TAG, "$id was not sent", e)
        }
    }

    private companion object {
        const val TAG = "LockscreenWidgets"
        /** In milliseconds. */
        const val PATIENCE = 2_000L
    }
}

/**
 * What a widget shows, one content after the other. Usually there is only one. At [updateAt], in milliseconds since
 * 1970, the service is asked again if somebody is watching then; 0: only after [LockscreenWidgetService.update].
 * Android may take five seconds for it at least.
 */
class WidgetTimeline(internal val contents: List<WidgetContent>, internal val updateAt: Long = 0) {
    constructor(vararg contents: WidgetContent, updateAt: Long = 0) : this(contents.toList(), updateAt)

    init {
        require(contents.size <= WidgetContract.MAX_TIMELINE) { "at most ${WidgetContract.MAX_TIMELINE} contents" }
    }

    companion object {
        /** Nothing new is known yet: the lock screen keeps what it has. */
        @JvmField
        val Unchanged = WidgetTimeline(emptyList())
    }
}

object LockscreenWidgets {
    /** Whether this phone has a lock screen for them. */
    fun isAvailable(context: Context): Boolean = try {
        context.packageManager.getPermissionInfo(WidgetContract.PERMISSION_BIND, 0)
        true
    } catch (_: PackageManager.NameNotFoundException) {
        false
    }
}
