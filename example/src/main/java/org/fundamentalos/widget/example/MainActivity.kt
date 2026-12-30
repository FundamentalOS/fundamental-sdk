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

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val store = Store(this)
        val water = TextView(this)
        fun show() {
            water.text = getString(R.string.water_drunk, store.glasses, Store.GOAL)
        }
        show()
        fun button(text: Int, onClick: () -> Unit) = Button(this).apply {
            setText(text)
            setOnClickListener { onClick(); show() }
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            addView(water, LinearLayout.LayoutParams(-2, -2))
            addView(button(R.string.drink) { store.glasses = (store.glasses + 1).coerceAtMost(Store.GOAL) }, LinearLayout.LayoutParams(-2, -2))
            addView(button(R.string.empty) { store.glasses = 0 }, LinearLayout.LayoutParams(-2, -2))
            addView(button(R.string.tea_start) { store.tea = System.currentTimeMillis() + 60_000 }, LinearLayout.LayoutParams(-2, -2))
        })
    }
}
