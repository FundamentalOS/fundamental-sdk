/*
 * Copyright (C) 2026 FundamentalOS
 * SPDX-License-Identifier: Apache-2.0
 */

plugins { id("com.android.library") }
android {
    namespace = "org.fundamentalos.widget"
    compileSdk { version = release(37) { minorApiLevel = 1 } }
    defaultConfig { minSdk = 26 }
    buildFeatures { aidl = true }
}
