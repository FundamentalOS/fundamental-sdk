# Fundamental SDK

For apps that want to use what FundamentalOS adds to Android. So far that is one thing: widgets on the lock screen.

`./gradlew :widget:assembleRelease` builds the library, `./gradlew :example:installDebug` installs the example.

The system is built from the same source: it is at `vendor/fundamental/sdk` in the tree of FundamentalOS, and `Android.bp` is for that. So whatever changes here changes on both sides. Apps that were built earlier have to keep working.

# Lock screen widgets

Lets an app put widgets on the lock screen. The app sends a short description of what to show, and the lock screen draws it in its own material and font. No code and no views of the app run there.

**Version 1 is a draft and may still change.**

## Declare them

```xml
<service android:name=".MyWidgets" android:exported="true"
    android:permission="org.fundamentalos.permission.BIND_LOCKSCREEN_WIDGETS">
    <intent-filter><action android:name="org.fundamentalos.widget.action.PROVIDE" /></intent-filter>
    <meta-data android:name="org.fundamentalos.widgets" android:resource="@xml/widgets" />
</service>
```

`res/xml/widgets.xml`:

```xml
<widgets apiVersion="1">
    <widget id="water" label="@string/water" columns="1" public="true" preview="@raw/water" />
</widgets>
```

| Attribute | |
|---|---|
| `id` | Letters, digits, `_`, `.` and `-`. The user's lock screen refers to it, so do not change it. |
| `columns` | 1 (58 × 58 dp) or 2 (148 × 58 dp). A row has four columns. |
| `public` | The widget would like to be seen on the locked phone. The user is asked. |
| `preview` | A layout in JSON, shown in the list before the widget is added. The app is not started for it. |

## Supply the content

```kotlin
class MyWidgets : LockscreenWidgetService() {
    override fun onUpdate(id: String) = WidgetTimeline(
        widgetContent(
            StackNode(listOf(RingNode(.6f), TextNode("6", size = 22f))),
            description = "6 of 10 glasses",
            open = pendingIntent,
        ),
    )
}
```

Call `update(id)` when something has changed. Override `onStartWatching` and `onStopWatching` to listen for changes only while the widget is seen.

A round widget is centred. What a wide one shows is aligned to the start if it is the first of the row, to the end if it is the last, and centred in between or alone; a layout narrower than the widget moves there by itself. Give a column `align = WidgetAlign.Auto` and its lines follow as well. When the user moves the widget, the lock screen animates all of it; the app is not asked for anything.

Keep symbols as vector drawables of the app, and turn them into parts with `vectorIcon(context, R.drawable.cup, size = 20f)`. The viewport has to be 24 × 24.

Mark what only accompanies the rest, such as the text of a label or a place, as `secondary`: the lock screen shows it paler, in a colour of the wallpaper. That looks better than `alpha`.

Send several contents with `from` and `until` if you know in advance what comes next. The lock screen changes from one to the next by itself, also on the always-on display, where the app is not connected. `TextNode.until` counts down.

If the next change is known but not yet what it will be, set `updateAt` of the timeline, and `onUpdate` is called again then, as long as the widget is seen. It is also called after the first unlock and when the time, the time zone or the language changes. While the first data is still on its way, return `WidgetTimeline.Unchanged`: the lock screen keeps what it had last.

## Rules

- The user adds a widget in the editor of the lock screen. Until then the app is not started.
- The app is connected while the display is on, and disconnected otherwise.
- Content is hidden while the phone is locked, unless it has `isPublic`, the widget has `public="true"`, and the user has agreed.
- A tap opens an activity of the same app, after unlocking. The `PendingIntent` has to be immutable.
- Up to 32 KB, 40 parts and 8 levels for each content, 24 contents in a timeline, one update a second.
- The first content has to come within ten seconds.

`LockscreenWidgets.isAvailable(context)` says whether the phone has such a lock screen.

## Example

`example` has a glass counter (public, with a preview) and a tea timer (private, with a countdown and a timeline).
