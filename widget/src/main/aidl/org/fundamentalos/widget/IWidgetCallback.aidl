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

import org.fundamentalos.widget.WidgetContent;

oneway interface IWidgetCallback {
    /**
     * What the widget shows from now on, in place of everything before: usually one content. If more is known in
     * advance, several, ordered by validFrom; the system changes from one to the next by itself. None: there is
     * nothing to show.
     */
    void onContent(String id, in WidgetContent[] timeline) = 0;
}
