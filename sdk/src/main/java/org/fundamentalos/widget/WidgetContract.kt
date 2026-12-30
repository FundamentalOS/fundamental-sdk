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

/** How an app declares its widgets. */
object WidgetContract {
    /** The service that hands out an IWidgetProvider. */
    const val ACTION_PROVIDE = "org.fundamentalos.widget.action.PROVIDE"
    /** Meta-data of that service: the XML resource with the widgets. */
    const val META_DATA = "org.fundamentalos.widgets"
    /** Has to guard that service. Only the system holds it. */
    const val PERMISSION_BIND = "org.fundamentalos.permission.BIND_LOCKSCREEN_WIDGETS"
    /** Held by every app that supplies widgets, granted at installation. */
    const val PERMISSION_PROVIDE = "org.fundamentalos.permission.PROVIDE_LOCKSCREEN_WIDGETS"

    const val MAX_TIMELINE = 24
}

/** What a timeline shows at [time], in milliseconds since 1970. */
fun List<WidgetContent>.at(time: Long): WidgetContent? =
    lastOrNull { it.validFrom <= time }?.takeIf { it.validUntil == 0L || it.validUntil > time }

/** When [at] gives something else for the first time after [time]. */
fun List<WidgetContent>.nextChange(time: Long): Long? =
    flatMap { listOf(it.validFrom, it.validUntil) }.filter { it > time }.minOrNull()
