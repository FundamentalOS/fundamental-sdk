/*
 * Copyright (C) 2026 FundamentalOS
 * SPDX-License-Identifier: Apache-2.0
 */

plugins { id("com.android.application") }
android {
    namespace = "org.fundamentalos.widget.example"
    compileSdk { version = release(37) { minorApiLevel = 1 } }
    defaultConfig { minSdk = 26; targetSdk = 37; versionCode = 1; versionName = "1" }
}
dependencies { implementation(project(":widget")) }
