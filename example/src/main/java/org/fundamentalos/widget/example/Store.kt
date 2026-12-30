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

import android.content.Context

/** What the example remembers. */
class Store(context: Context) {
    val preferences = context.getSharedPreferences("example", Context.MODE_PRIVATE)!!

    var glasses: Int
        get() = preferences.getInt(WATER, 0)
        set(value) = preferences.edit().putInt(WATER, value).apply()

    /** When the tea is ready, in milliseconds since 1970; 0: there is none. */
    var tea: Long
        get() = preferences.getLong(TEA, 0)
        set(value) = preferences.edit().putLong(TEA, value).apply()

    companion object {
        /** The ids of the widgets as well. */
        const val WATER = "water"
        const val TEA = "tea"
        const val GOAL = 8
    }
}
