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
package org.fundamentalos.widget;

import android.app.PendingIntent;

@JavaDerive(equals=true)
parcelable WidgetContent {
    /** What to draw, as written by WidgetLayout.toJson(). */
    String layout = "";
    /** Read out by TalkBack in place of the parts. */
    String description = "";
    /** Opened by a tap, after unlocking. An immutable one for an activity, created by the app itself. */
    @nullable PendingIntent open;
    /**
     * May be seen while the phone is locked. Only has an effect if the widget is declared as public, and if the user
     * agrees.
     */
    boolean isPublic = false;
    /** In milliseconds since 1970; 0: at once. */
    long validFrom = 0;
    /** After this it is out of date and no longer shown, in milliseconds since 1970; 0: never. */
    long validUntil = 0;
}
