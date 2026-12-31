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

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * A widget made of a few fixed parts. There is no colour: everything takes the material of the lock screen, and
 * [WidgetNode.alpha] sets something back. Lengths are in dp, text sizes in sp.
 *
 * A text is exactly as high as its capitals and figures, from their top to the baseline. So texts of different
 * sizes, symbols and edges line up without knowing anything about the font.
 *
 * A layout that is narrower than its widget is aligned in it like [WidgetAlign.Auto].
 */
sealed interface WidgetNode {
    val frame: Frame
    val alpha: Float
    /** Only accompanies the rest, such as a place or a label. The lock screen shows it paler, in a colour of the wallpaper. */
    val secondary: Boolean get() = false
}

/** Size of a part, margins included, and the margins. An icon that is larger stands out on all sides alike and is not cut off. */
data class Frame(
    val width: Float? = null, val height: Float? = null,
    val left: Float = 0f, val top: Float = 0f, val right: Float = 0f, val bottom: Float = 0f,
)

enum class WidgetAlign {
    Start, Center, End,
    /**
     * For the parts of a column: as the lock screen aligns the widget. That is [Start] for the first widget of the row,
     * [End] for the last one, and [Center] in between and for one that is alone. The lock screen moves the parts when
     * the widget gets another place; the app has nothing to do. In a row, which aligns up and down, the same as [Center].
     */
    Auto,
}

data class TextNode(
    val text: String,
    val size: Float,
    val weight: Int = 500,
    val lines: Int = 1,
    /** Shows the time left until then in place of [text], in milliseconds since 1970. The lock screen keeps it current. */
    val until: Long? = null,
    override val frame: Frame = Frame(), override val alpha: Float = 1f,
    override val secondary: Boolean = false,
) : WidgetNode

/** SVG paths on a grid of 24 x 24. One that starts with "!" is filled, the others are lines [stroke] wide. */
data class IconNode(
    val paths: List<String>,
    val size: Float,
    val stroke: Float = 1.5f,
    override val frame: Frame = Frame(), override val alpha: Float = 1f,
    override val secondary: Boolean = false,
) : WidgetNode

/** A line with round ends that fills its [frame], for example beside several texts that belong together. */
data class LineNode(
    override val frame: Frame, override val alpha: Float = 1f,
    override val secondary: Boolean = false,
) : WidgetNode

/** Clockwise from the top; [value] is from 0 to 1. The rest of the ring is drawn paler. */
data class RingNode(
    val value: Float, val stroke: Float = 5f,
    override val frame: Frame = Frame(58f, 58f), override val alpha: Float = 1f,
    /** Leaves the ring open at the top, in degrees, for something that is put there. */
    val gap: Float = 0f,
) : WidgetNode

data class BarNode(
    val value: Float,
    override val frame: Frame = Frame(height = 6f), override val alpha: Float = 1f,
) : WidgetNode

data class RowNode(
    val children: List<WidgetNode>,
    val gap: Float = 0f,
    val align: WidgetAlign = WidgetAlign.Center,
    /** Shares out the room that is left between the parts, in place of [gap]. */
    val spread: Boolean = false,
    override val frame: Frame = Frame(), override val alpha: Float = 1f,
) : WidgetNode

data class ColumnNode(
    val children: List<WidgetNode>,
    val gap: Float = 0f,
    val align: WidgetAlign = WidgetAlign.Start,
    val spread: Boolean = false,
    override val frame: Frame = Frame(), override val alpha: Float = 1f,
) : WidgetNode

/** On top of each other, all in the middle. */
data class StackNode(
    val children: List<WidgetNode>,
    override val frame: Frame = Frame(), override val alpha: Float = 1f,
) : WidgetNode

object WidgetLayout {
    private const val VERSION = 1
    private const val MAX_NODES = 40
    private const val MAX_DEPTH = 8
    /** Two for each level of parts, and some to spare. */
    private const val MAX_BRACKETS = 40
    const val MAX_LENGTH = 32_768

    fun toJson(root: WidgetNode): String = JSONObject().put("version", VERSION).put("root", write(root)).toString()

    /** Null if there is anything in it that this version does not know: half a widget would only mislead. */
    fun fromJson(s: String): WidgetNode? = try {
        require(s.length <= MAX_LENGTH && isFlat(s))
        Reader().read(JSONObject(s).getJSONObject("root"), 0)
    } catch (_: JSONException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    }

    /** JSONObject calls itself for each level, and would run out of stack on thousands of them. */
    private fun isFlat(s: String): Boolean {
        var depth = 0
        // Brackets within a text count as well. They only matter if there are many that are not closed.
        for (c in s) when (c) {
            '{', '[' -> if (++depth > MAX_BRACKETS) return false
            '}', ']' -> depth--
        }
        return true
    }

    private fun write(n: WidgetNode): JSONObject {
        val o = JSONObject()
        when (n) {
            is TextNode -> o.put("type", "text").put("text", n.text).put("size", n.size.toDouble()).put("weight", n.weight)
                .put("lines", n.lines).putOpt("until", n.until)
            is IconNode -> o.put("type", "icon").put("paths", JSONArray(n.paths)).put("size", n.size.toDouble())
                .put("stroke", n.stroke.toDouble())
            is LineNode -> o.put("type", "line")
            is RingNode -> o.put("type", "ring").put("value", n.value.toDouble()).put("stroke", n.stroke.toDouble())
                .apply { if (n.gap != 0f) put("gap", n.gap.toDouble()) }
            is BarNode -> o.put("type", "bar").put("value", n.value.toDouble())
            is RowNode -> o.put("type", "row").children(n.children).put("gap", n.gap.toDouble()).put("align", n.align.name)
                .put("spread", n.spread)
            is ColumnNode -> o.put("type", "column").children(n.children).put("gap", n.gap.toDouble()).put("align", n.align.name)
                .put("spread", n.spread)
            is StackNode -> o.put("type", "stack").children(n.children)
        }
        val f = n.frame
        f.width?.let { o.put("width", it.toDouble()) }
        f.height?.let { o.put("height", it.toDouble()) }
        for ((k, v) in listOf("left" to f.left, "top" to f.top, "right" to f.right, "bottom" to f.bottom))
            if (v != 0f) o.put(k, v.toDouble())
        if (n.alpha != 1f) o.put("alpha", n.alpha.toDouble())
        if (n.secondary) o.put("secondary", true)
        return o
    }

    private fun JSONObject.children(c: List<WidgetNode>) = put("children", JSONArray(c.map(::write)))

    private class Reader {
        private var nodes = 0

        fun read(o: JSONObject, depth: Int): WidgetNode {
            require(++nodes <= MAX_NODES && depth <= MAX_DEPTH)
            val frame = Frame(o.length("width"), o.length("height"), o.length("left") ?: 0f, o.length("top") ?: 0f,
                o.length("right") ?: 0f, o.length("bottom") ?: 0f)
            val alpha = o.number("alpha", 1f).coerceIn(0f, 1f)
            val secondary = o.optBoolean("secondary")
            val type = o.getString("type")
            val known = COMMON + (KEYS[type] ?: throw IllegalArgumentException(type))
            for (k in o.keys()) require(k in known) { k }
            return when (type) {
                "text" -> TextNode(o.getString("text"), o.number("size", 15f).also { require(it in 1f..100f) },
                    o.optInt("weight", 500).coerceIn(100, 900), o.optInt("lines", 1).coerceIn(1, 4),
                    if (o.has("until")) o.getLong("until") else null, frame, alpha, secondary)
                "icon" -> IconNode(o.getJSONArray("paths").let { a -> List(a.length(), a::getString) },
                    o.number("size", 24f).also { require(it in 1f..200f) }, o.stroke(1.5f), frame, alpha, secondary)
                "line" -> LineNode(frame.also { require(it.width != null && it.height != null) }, alpha, secondary)
                "ring" -> RingNode(o.number("value", 0f).coerceIn(0f, 1f), o.stroke(5f), frame, alpha,
                    o.gap().also { require(it <= 180) })
                "bar" -> BarNode(o.number("value", 0f).coerceIn(0f, 1f), frame, alpha)
                "row" -> RowNode(children(o, depth), o.gap(), align(o, WidgetAlign.Center), o.optBoolean("spread"), frame, alpha)
                "column" -> ColumnNode(children(o, depth), o.gap(), align(o, WidgetAlign.Start), o.optBoolean("spread"), frame, alpha)
                else -> StackNode(children(o, depth), frame, alpha)
            }
        }

        private fun children(o: JSONObject, depth: Int) =
            o.getJSONArray("children").let { a -> List(a.length()) { read(a.getJSONObject(it), depth + 1) } }

        private fun align(o: JSONObject, default: WidgetAlign) =
            if (o.has("align")) WidgetAlign.valueOf(o.getString("align")) else default

        private fun JSONObject.number(k: String, default: Float) =
            if (has(k)) getDouble(k).toFloat().also { require(it.isFinite()) } else default

        private fun JSONObject.gap() = number("gap", 0f).also { require(it in 0f..400f) }

        private fun JSONObject.stroke(default: Float) = number("stroke", default).also { require(it in 0f..50f) }

        private fun JSONObject.length(k: String) =
            if (has(k)) getDouble(k).toFloat().also { require(it in -100f..400f) } else null
    }

    private val COMMON = setOf("type", "width", "height", "left", "top", "right", "bottom", "alpha")
    private val KEYS = mapOf(
        "text" to setOf("text", "size", "weight", "lines", "until", "secondary"),
        "icon" to setOf("paths", "size", "stroke", "secondary"),
        "line" to setOf("secondary"),
        "ring" to setOf("value", "stroke", "gap"),
        "bar" to setOf("value"),
        "row" to setOf("children", "gap", "align", "spread"),
        "column" to setOf("children", "gap", "align", "spread"),
        "stack" to setOf("children"),
    )
}
