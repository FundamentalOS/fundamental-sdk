/*
 * Copyright (C) 2027 FundamentalOS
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

import android.content.Context
import org.xmlpull.v1.XmlPullParser

private const val ANDROID = "http://schemas.android.com/apk/res/android"

/**
 * An icon from the vector drawable [id] of the app. Only its paths are sent, so the lock screen needs nothing else of
 * the app to draw it.
 *
 * The viewport has to be 24 x 24. A path is drawn as lines if it has a strokeColor, filled otherwise; the colours
 * themselves do not matter. All lines are as wide as those of the first path that has any, and have round ends. Groups
 * and clip paths are not supported.
 *
 * @throws IllegalArgumentException if the drawable is not like that
 */
fun vectorIcon(context: Context, id: Int, size: Float, frame: Frame = Frame(), alpha: Float = 1f,
    secondary: Boolean = false): IconNode {
    val name by lazy { context.resources.getResourceName(id) }
    val paths = mutableListOf<String>()
    var stroke = 0f
    context.resources.getXml(id).use { xml ->
        while (xml.next() != XmlPullParser.END_DOCUMENT) {
            if (xml.eventType != XmlPullParser.START_TAG) continue
            when (xml.name) {
                "vector" -> for (side in listOf("viewportWidth", "viewportHeight"))
                    require(xml.getAttributeFloatValue(ANDROID, side, 0f) == 24f) { "$name: the viewport has to be 24 x 24" }
                "path" -> {
                    val data = requireNotNull(xml.getAttributeValue(ANDROID, "pathData")) { "$name: a path without data" }
                    if (xml.getAttributeValue(ANDROID, "strokeColor") == null) {
                        paths += "!$data"
                    } else {
                        paths += data
                        if (stroke == 0f) stroke = xml.getAttributeFloatValue(ANDROID, "strokeWidth", 0f)
                    }
                }
                else -> throw IllegalArgumentException("$name: <${xml.name}> is not supported")
            }
        }
    }
    require(paths.isNotEmpty()) { "$name: no paths" }
    return if (stroke > 0) IconNode(paths, size, stroke, frame, alpha, secondary)
    else IconNode(paths, size, frame = frame, alpha = alpha, secondary = secondary)
}
