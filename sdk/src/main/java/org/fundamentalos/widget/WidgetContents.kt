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

package org.fundamentalos.widget

import android.app.PendingIntent

/**
 * One content of a widget. Fails at once if the lock screen could not draw it.
 *
 * [description] is read out in place of the parts. [open] is opened by a tap, after unlocking: an immutable
 * PendingIntent of this app for an activity. [isPublic] content may be seen on the locked phone, if the widget is
 * declared as public and the user has agreed; otherwise it is hidden there. [from] and [until] are in milliseconds
 * since 1970; 0: at once, and for good.
 */
fun widgetContent(
    layout: WidgetNode,
    description: String,
    open: PendingIntent? = null,
    isPublic: Boolean = false,
    from: Long = 0,
    until: Long = 0,
): WidgetContent {
    val json = WidgetLayout.toJson(layout)
    require(WidgetLayout.fromJson(json) != null) { "too large, too deep, or with a value out of range: $json" }
    return WidgetContent().also {
        it.layout = json
        it.description = description
        it.open = open
        it.isPublic = isPublic
        it.validFrom = from
        it.validUntil = until
    }
}
