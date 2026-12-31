/*
 * Copyright (C) 2026 FundamentalOS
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

package org.fundamentalos.widget.example

import android.app.PendingIntent
import android.content.Intent
import android.content.SharedPreferences.OnSharedPreferenceChangeListener
import org.fundamentalos.widget.ColumnNode
import org.fundamentalos.widget.LockscreenWidgetService
import org.fundamentalos.widget.RingNode
import org.fundamentalos.widget.StackNode
import org.fundamentalos.widget.TextNode
import org.fundamentalos.widget.WidgetAlign
import org.fundamentalos.widget.WidgetContent
import org.fundamentalos.widget.WidgetNode
import org.fundamentalos.widget.WidgetTimeline
import org.fundamentalos.widget.widgetContent

class ExampleWidgets : LockscreenWidgetService() {
    private val store by lazy { Store(this) }
    // The key of a value is the id of the widget that shows it.
    private val changes = OnSharedPreferenceChangeListener { _, key -> if (key != null) update(key) }
    private val watched = HashSet<String>()

    override fun onStartWatching(id: String) {
        if (watched.isEmpty()) store.preferences.registerOnSharedPreferenceChangeListener(changes)
        watched += id
    }

    override fun onStopWatching(id: String) {
        watched -= id
        if (watched.isEmpty()) store.preferences.unregisterOnSharedPreferenceChangeListener(changes)
    }

    override fun onUpdate(id: String): WidgetTimeline? = when (id) {
        Store.WATER -> WidgetTimeline(water())
        Store.TEA -> tea()
        else -> null
    }

    /** Declared as public, so the user may let it be seen on the locked phone. */
    private fun water(): WidgetContent {
        val glasses = store.glasses
        return widgetContent(
            StackNode(listOf(RingNode(glasses / Store.GOAL.toFloat()), TextNode("$glasses", size = 22f, weight = 600))),
            getString(R.string.water_drunk, glasses, Store.GOAL),
            open(), isPublic = true,
        )
    }

    /** Both contents are sent at once. The lock screen counts down and changes to the second one by itself. */
    private fun tea(): WidgetTimeline {
        val ready = store.tea
        if (ready == 0L) return WidgetTimeline(widgetContent(tea(TextNode("--", size = 26f)), getString(R.string.tea_none), open()))
        val drawing = getString(R.string.tea_drawing)
        val done = getString(R.string.tea_ready)
        return WidgetTimeline(
            widgetContent(tea(TextNode(drawing, size = 26f, until = ready)), drawing, open(), until = ready),
            widgetContent(tea(TextNode(done, size = 17f)), done, open(), from = ready),
        )
    }

    private fun tea(state: WidgetNode) =
        ColumnNode(listOf(TextNode(getString(R.string.tea), size = 13f, secondary = true), state), gap = 12f,
            align = WidgetAlign.Auto)

    private fun open() =
        PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
}
