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

import org.fundamentalos.widget.IWidgetCallback;

/**
 * Implemented by an app that supplies widgets, bound by the system while they are on display. The app supplies data
 * and a description of how to lay it out; the system draws.
 *
 * Methods and fields are only ever added, at the end and with the next number. The other side may be older or newer:
 * ask getVersion() before calling anything that was not there in version 1.
 */
interface IWidgetProvider {
    const int VERSION = 1;

    int getVersion() = 0;

    /**
     * The widgets this callback wants to hear about, by the ids the app has declared, in place of those it named
     * before; none ends it. The current content of each follows at once, and then again whenever it changes. The
     * app drops a callback whose process is gone.
     */
    oneway void setObserved(IWidgetCallback callback, in String[] ids) = 1;
}
