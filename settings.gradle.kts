/*
 * Copyright (C) 2026 FundamentalOS
 * SPDX-License-Identifier: Apache-2.0
 */

pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement { repositories { google(); mavenCentral() } }
rootProject.name = "fundamental-sdk"
include(":widget", ":example")
